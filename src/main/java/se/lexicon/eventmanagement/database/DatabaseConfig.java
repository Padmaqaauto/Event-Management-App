package se.lexicon.eventmanagement.database;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class DatabaseConfig {
    private static final String CONFIG_FILE = "/application.properties";

    private final String jdbcUrl;
    private final String username;
    private final String password;

    DatabaseConfig(String jdbcUrl, String username, String password) {
        this.jdbcUrl = jdbcUrl;
        this.username = username;
        this.password = password;
    }

    public static DatabaseConfig load() {
        Properties properties = new Properties();
        Properties envFile = new Properties();

        try (InputStream input = DatabaseConfig.class
                .getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                throw new IllegalStateException(
                        "Unable to find application.properties."
                );
            }
            properties.load(input);
        } catch (IOException ex) {
            throw new IllegalStateException(
                    "Unable to load application.properties.", ex
            );
        }

        Path envPath = Path.of(".env");
        if (Files.isRegularFile(envPath)) {
            try (InputStream input = Files.newInputStream(envPath)) {
                envFile.load(input);
            } catch (IOException ex) {
                throw new IllegalStateException("Unable to load .env.", ex);
            }
        }

        String database = getFirstValue(properties, envFile,
                "event_management", "POSTGRES_DB", "db.name");
        String host = getFirstValue(properties, envFile,
                "localhost", "POSTGRES_HOST", "db.host");
        String port = getFirstValue(properties, envFile,
                "5433", "POSTGRES_PORT", "db.port");
        String jdbcUrl = getFirstValue(properties, envFile,
                "jdbc:postgresql://" + host + ":" + port + "/" + database,
                "DB_URL", "DB_url", "db.url");
        String userName = getFirstValue(properties, envFile, null,
                "DB_USERNAME", "POSTGRES_USER", "DB.USERNAME", "db.username");
        String password = getFirstValue(properties, envFile, null,
                "DB_PASSWORD", "POSTGRES_PASSWORD", "db.password");

        return new DatabaseConfig(
                jdbcUrl, userName, password
        );
    }

    private static String getFirstValue(Properties properties, Properties envFile,
                                        String defaultValue, String... keys) {
        for (String key : keys) {
            String value = System.getenv(key);
            if (value == null || value.isBlank()) {
                value = envFile.getProperty(key);
            }
            if (value == null || value.isBlank()) {
                value = properties.getProperty(key);
            }
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }

        if (defaultValue == null) {
            String setting = keys.length == 0 ? "database setting" : String.join(" or ", keys);
            throw new IllegalStateException("Missing configuration: " + setting);
        }
        return defaultValue;
    }
    public String getJdbcUrl() {
        return jdbcUrl;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
}
