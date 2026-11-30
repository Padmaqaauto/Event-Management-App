package se.lexicon.eventmanagement.database;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class DatabaseConfig {

    private final String url;
    private final String username;
    private final String password;

    public DatabaseConfig() {
        Properties properties = new Properties();

        try {
            loadProperties(properties, "/application.properties");
            loadProperties(properties, "/application-local.properties");
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not load database Configuration", exception
            );
        }

        url = requiredValue(properties, "db.url", "DB_URL");
        username = requiredValue(properties, "db.username", "DB_USERNAME");
        password = requiredValue(properties, "db.password", "DB_PASSWORD");
    }

    private void loadProperties(Properties properties, String resourceName) throws IOException {
        try (InputStream input = DatabaseConfig.class.getResourceAsStream(resourceName)) {
            if (input != null) {
                properties.load(input);
            }
        }
    }

    private String requiredValue(
            Properties properties,
            String propertyName,
            String envName
    ) {
        String value = System.getenv(envName);

        if(value == null || value.isBlank()) {
            value = properties.getProperty(propertyName);
        }

        if (value == null || value.isBlank()) {

            throw new IllegalStateException(
                    "Set " + envName + " or configure " + propertyName
            );
        }

        return value.trim();
    }

    public String getUrl() {
        return url;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
}
