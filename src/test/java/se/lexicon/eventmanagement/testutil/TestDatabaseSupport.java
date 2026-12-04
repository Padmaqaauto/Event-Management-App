package se.lexicon.eventmanagement.testutil;

import org.junit.jupiter.api.Assumptions;
import se.lexicon.eventmanagement.database.DatabaseConfig;
import se.lexicon.eventmanagement.database.DatabaseConnection;

import java.net.URI;
import java.net.URISyntaxException;

public final class TestDatabaseSupport {

    private static final String EXPECTED_DATABASE_URL =
            "jdbc:postgresql://localhost:5434/event_management_test";

    private TestDatabaseSupport() {
    }

    public static DatabaseConnection createDatabaseConnection() {
        DatabaseConfig databaseConfig;

        try {
            databaseConfig = new DatabaseConfig();
        } catch (IllegalStateException exception) {
            if ("Set DB_PASSWORD or configure db.password"
                    .equals(exception.getMessage())) {
                Assumptions.abort(
                        "Skipping JDBC integration test: database password is not configured"
                );
            }
            throw exception;
        }

        validateJdbcUrl(databaseConfig.getUrl());
        return new DatabaseConnection(databaseConfig);
    }

    static void validateJdbcUrl(String jdbcUrl) {
        if (jdbcUrl == null || jdbcUrl.isBlank()
                || !jdbcUrl.startsWith("jdbc:postgresql://")) {
            throw unsafeDatabaseUrl();
        }

        URI uri;
        try {
            uri = new URI(jdbcUrl.substring("jdbc:".length()));
        } catch (URISyntaxException exception) {
            throw unsafeDatabaseUrl();
        }

        String host = uri.getHost();
        boolean localHost = "localhost".equalsIgnoreCase(host)
                || "127.0.0.1".equals(host);

        if (!"postgresql".equals(uri.getScheme())
                || !localHost
                || uri.getPort() != 5434
                || !"/event_management_test".equals(uri.getRawPath())
                || uri.getRawUserInfo() != null
                || uri.getRawQuery() != null
                || uri.getFragment() != null) {
            throw unsafeDatabaseUrl();
        }
    }

    private static IllegalStateException unsafeDatabaseUrl() {
        return new IllegalStateException(
                "JDBC integration tests may connect only to "
                        + EXPECTED_DATABASE_URL
                        + " (or 127.0.0.1 on port 5434). Check DB_URL."
        );
    }
}
