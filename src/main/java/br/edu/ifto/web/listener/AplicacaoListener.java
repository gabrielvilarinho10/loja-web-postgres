package br.edu.ifto.web.listener;

import br.edu.ifto.web.dao.ConnectionFactory;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Listener de ciclo de vida da aplicação:
 * <ul>
 *     <li>registra no {@link ServletContext} a data/hora de inicialização ({@code inicioAplicacao});</li>
 *     <li>inicializa o contador de sessões ativas ({@code sessoesAtivas});</li>
 *     <li>testa a conexão com o PostgreSQL e garante a criação das tabelas ({@code db/schema.sql});</li>
 *     <li>libera o driver JDBC ao encerrar a aplicação.</li>
 * </ul>
 */
@WebListener
public class AplicacaoListener implements ServletContextListener {
    public static final String ATRIBUTO_INICIO_APLICACAO = "inicioAplicacao";

    private static final Logger LOG = Logger.getLogger(AplicacaoListener.class.getName());
    private static final String SCRIPT_SCHEMA = "db/schema.sql";
    private static final ZoneId FUSO_HORARIO = ZoneId.of("America/Sao_Paulo");
    private static final DateTimeFormatter FORMATO_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext context = sce.getServletContext();

        String inicioFormatado = ZonedDateTime.now(FUSO_HORARIO).format(FORMATO_DATA_HORA);
        context.setAttribute(ATRIBUTO_INICIO_APLICACAO, inicioFormatado);
        SessaoListener.inicializarContador(context);

        LOG.log(Level.INFO, "Aplicação iniciada em: {0}", inicioFormatado);

        try {
            if (ConnectionFactory.testarConexao()) {
                LOG.log(Level.INFO, "Conexão com o PostgreSQL testada com sucesso em {0}", ConnectionFactory.getUrl());
                inicializarEsquema();
            } else {
                LOG.log(Level.WARNING, "Teste de conexão com o PostgreSQL retornou inválido em {0}", ConnectionFactory.getUrl());
            }
        } catch (SQLException | IOException e) {
            LOG.log(Level.SEVERE, e, () -> "Falha ao conectar/inicializar o PostgreSQL em " + ConnectionFactory.getUrl()
                    + ". Verifique se o serviço está em execução e se o banco existe.");
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        // Evita vazamento de memória do driver ao reimplantar a aplicação no Tomcat.
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        Enumeration<Driver> drivers = DriverManager.getDrivers();
        while (drivers.hasMoreElements()) {
            Driver driver = drivers.nextElement();
            if (driver.getClass().getClassLoader() == cl) {
                try {
                    DriverManager.deregisterDriver(driver);
                } catch (SQLException e) {
                    LOG.log(Level.WARNING, e, () -> "Não foi possível liberar o driver " + driver);
                }
            }
        }
    }

    private void inicializarEsquema() throws SQLException, IOException {
        try (Connection conexao = ConnectionFactory.getConnection()) {
            conexao.setAutoCommit(false);
            try (Statement st = conexao.createStatement()) {
                for (String comando : lerComandos()) {
                    st.execute(comando);
                }
                conexao.commit();
            } catch (SQLException e) {
                conexao.rollback();
                throw e;
            }
            LOG.log(Level.INFO, "Esquema do banco de dados verificado/inicializado em {0}", ConnectionFactory.getUrl());
        }
    }

    /** Lê o script SQL, remove comentários de linha e separa os comandos por ';'. */
    private List<String> lerComandos() throws IOException {
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(SCRIPT_SCHEMA)) {
            if (in == null) {
                throw new IOException("Script não encontrado no classpath: " + SCRIPT_SCHEMA);
            }
            String conteudo = new String(in.readAllBytes(), StandardCharsets.UTF_8);

            StringBuilder semComentarios = new StringBuilder();
            for (String linha : conteudo.split("\\R")) {
                if (!linha.trim().startsWith("--")) {
                    semComentarios.append(linha).append('\n');
                }
            }

            List<String> comandos = new ArrayList<>();
            for (String comando : semComentarios.toString().split(";")) {
                if (!comando.isBlank()) {
                    comandos.add(comando.trim());
                }
            }
            return comandos;
        }
    }
}
