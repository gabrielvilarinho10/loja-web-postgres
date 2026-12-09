package br.edu.ifto.web.dao;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Fábrica de conexões JDBC com o PostgreSQL.
 *
 * As configurações são lidas de {@code db.properties} (classpath) e podem ser
 * sobrescritas por propriedades de sistema (-Ddb.url, ...) ou por variáveis de
 * ambiente (DB_URL, DB_USER, DB_PASSWORD).
 */
public final class ConnectionFactory {
    private static final String DRIVER = "org.postgresql.Driver";

    private static final String URL;
    private static final String USUARIO;
    private static final String SENHA;

    static {
        try {
            // Em containers Servlet o carregamento automático do driver (SPI) nem
            // sempre funciona, por isso o registro é feito explicitamente.
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("Driver do PostgreSQL não encontrado: " + DRIVER);
        }

        Properties props = new Properties();
        try (InputStream in = ConnectionFactory.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                    props.load(reader);
                }
            }
        } catch (IOException e) {
            throw new ExceptionInInitializerError("Não foi possível ler db.properties: " + e.getMessage());
        }

        URL = valor(props, "db.url", "DB_URL", "jdbc:postgresql://localhost:5432/loja_web");
        USUARIO = valor(props, "db.user", "DB_USER", "postgres");
        SENHA = valor(props, "db.password", "DB_PASSWORD", "postgres");
    }

    private ConnectionFactory() {
    }

    private static String valor(Properties props, String chave, String variavelAmbiente, String padrao) {
        String valor = System.getProperty(chave);
        if (valor == null || valor.isBlank()) {
            valor = System.getenv(variavelAmbiente);
        }
        if (valor == null || valor.isBlank()) {
            valor = props.getProperty(chave);
        }
        return (valor == null || valor.isBlank()) ? padrao : valor.trim();
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }

    public static boolean testarConexao() throws SQLException {
        try (Connection conexao = getConnection()) {
            return conexao.isValid(5);
        }
    }

    public static String getUrl() {
        return URL;
    }
}
