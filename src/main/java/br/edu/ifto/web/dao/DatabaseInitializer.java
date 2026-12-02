package br.edu.ifto.web.dao;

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
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Cria as tabelas e os dados iniciais no PostgreSQL quando a aplicação sobe
 * (executa {@code db/schema.sql}) e libera o driver JDBC quando ela é encerrada.
 */
@WebListener
public class DatabaseInitializer implements ServletContextListener {
    private static final Logger LOG = Logger.getLogger(DatabaseInitializer.class.getName());
    private static final String SCRIPT = "db/schema.sql";

    @Override
    public void contextInitialized(ServletContextEvent sce) {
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
            LOG.log(Level.INFO, "Banco de dados inicializado em {0}", ConnectionFactory.getUrl());
        } catch (SQLException | IOException e) {
            LOG.log(Level.SEVERE, e, () -> "Falha ao inicializar o banco de dados em " + ConnectionFactory.getUrl()
                    + ". Verifique se o PostgreSQL está em execução e se o banco existe.");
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

    /** Lê o script SQL, remove comentários de linha e separa os comandos por ';'. */
    private List<String> lerComandos() throws IOException {
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(SCRIPT)) {
            if (in == null) {
                throw new IOException("Script não encontrado no classpath: " + SCRIPT);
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
