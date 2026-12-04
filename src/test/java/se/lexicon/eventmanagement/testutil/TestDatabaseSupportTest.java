package se.lexicon.eventmanagement.testutil;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TestDatabaseSupportTest {

    @Test
    void acceptsOnlyTheConfiguredLocalTestDatabase() {
        assertDoesNotThrow(() ->
                TestDatabaseSupport.validateJdbcUrl(
                        "jdbc:postgresql://localhost:5434/event_management_test"
                )
        );
        assertDoesNotThrow(() ->
                TestDatabaseSupport.validateJdbcUrl(
                        "jdbc:postgresql://127.0.0.1:5434/event_management_test"
                )
        );
    }

    @Test
    void rejectsMissingMalformedAndUnexpectedDatabaseUrls() {
        assertRejected(null);
        assertRejected("");
        assertRejected("not-a-jdbc-url");
        assertRejected("jdbc:postgresql://localhost:5434/event_management");
        assertRejected("jdbc:postgresql://localhost:5434/postgres");
        assertRejected("jdbc:postgresql://db.example.com:5434/event_management_test");
        assertRejected("jdbc:postgresql://localhost:5432/event_management_test");
        assertRejected("jdbc:postgresql://user@localhost:5434/event_management_test");
        assertRejected("jdbc:postgresql://localhost:5434/event_management_test?socketFactory=example");
    }

    private void assertRejected(String jdbcUrl) {
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> TestDatabaseSupport.validateJdbcUrl(jdbcUrl)
        );
        assertTrue(exception.getMessage().contains("event_management_test"));
    }
}
