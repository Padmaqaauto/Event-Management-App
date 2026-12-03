
package se.lexicon.eventmanagement.repository.jdbc;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import se.lexicon.eventmanagement.database.DatabaseConfig;
import se.lexicon.eventmanagement.database.DatabaseConnection;
import se.lexicon.eventmanagement.model.Organizer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JdbcOrganizerRepositoryTest {

    private DatabaseConnection databaseConnection;
    private JdbcOrganizerRepository organizerRepository;

    private final List<Long> savedOrganizerIds = new ArrayList<>();

    @BeforeEach
    void setUp() {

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

        databaseConnection = new DatabaseConnection(databaseConfig);

        organizerRepository =
                new JdbcOrganizerRepository(databaseConnection);
    }

    // --------------------------------------------------
    // CONSTRUCTOR TEST
    // --------------------------------------------------

    @Test
    void constructorShouldThrowExceptionWhenDatabaseConnectionIsNull() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new JdbcOrganizerRepository(null)
        );
    }

    // --------------------------------------------------
    // FIND BY ID TESTS
    // --------------------------------------------------

    @Test
    void findByIdShouldReturnOrganizerWhenIdExists() throws SQLException {

        // Arrange
        Organizer savedOrganizer = createOrganizer("Test Organizer");

        // Act
        var foundOrganizer =
                organizerRepository.findById(savedOrganizer.getId());

        // Assert
        assertTrue(foundOrganizer.isPresent());

        assertEquals(savedOrganizer.getId(), foundOrganizer.get().getId());
        assertEquals(savedOrganizer.getName(), foundOrganizer.get().getName());
        assertEquals(savedOrganizer.getEmail(), foundOrganizer.get().getEmail());

        assertNotNull(foundOrganizer.get().getCreatedAt());
        assertNotNull(foundOrganizer.get().getUpdatedAt());
    }

    @Test
    void findByIdShouldReturnEmptyWhenIdDoesNotExist() {

        // Arrange
        long nonExistingId = Long.MAX_VALUE;

        // Act
        var foundOrganizer =
                organizerRepository.findById(nonExistingId);

        // Assert
        assertTrue(foundOrganizer.isEmpty());
    }

    @Test
    void findByIdShouldThrowExceptionWhenIdIsInvalid() {

        assertAll(
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> organizerRepository.findById(0)
                ),
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> organizerRepository.findById(-1)
                )
        );
    }

    // --------------------------------------------------
    // FIND ALL TEST
    // --------------------------------------------------

    @Test
    void findAllShouldReturnOrganizersInIdOrder() throws SQLException {

        // Arrange
        Organizer firstOrganizer = createOrganizer("First Test Organizer");
        Organizer secondOrganizer = createOrganizer("Second Test Organizer");

        // Act
        List<Organizer> organizers = organizerRepository.findAll();

        // Assert
        assertNotNull(organizers);

        assertTrue(
                organizers.stream()
                        .anyMatch(organizer ->
                                organizer.getId() == firstOrganizer.getId())
        );

        assertTrue(
                organizers.stream()
                        .anyMatch(organizer ->
                                organizer.getId() == secondOrganizer.getId())
        );

        // Verify that the returned list is ordered by ID
        List<Long> organizerIds = organizers.stream()
                .map(Organizer::getId)
                .toList();

        assertEquals(
                organizerIds.stream().sorted().toList(),
                organizerIds
        );
    }

    // --------------------------------------------------
    // TEST DATA HELPER
    // --------------------------------------------------

    private Organizer createOrganizer(String name) throws SQLException {

        String email = "organizer-" + UUID.randomUUID() + "@test.com";

        String sql = """
                INSERT INTO public.organizer (name, email)
                VALUES (?, ?)
                RETURNING id, created_at, updated_at
                """;

        try (
                Connection connection = databaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(1, name);
            statement.setString(2, email);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    long id = resultSet.getLong("id");

                    savedOrganizerIds.add(id);

                    return new Organizer(
                            id,
                            name,
                            email,
                            resultSet.getTimestamp("created_at").toLocalDateTime(),
                            resultSet.getTimestamp("updated_at").toLocalDateTime()
                    );
                }

                throw new SQLException("Organizer could not be created for testing.");
            }
        }
    }

    // --------------------------------------------------
    // CLEANUP
    // --------------------------------------------------

    @AfterEach
    void tearDown() throws SQLException {

        if (databaseConnection == null || savedOrganizerIds.isEmpty()) {
            return;
        }

        String sql = """
                DELETE FROM public.organizer
                WHERE id = ?
                """;

        try (
                Connection connection = databaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            for (Long id : savedOrganizerIds) {
                statement.setLong(1, id);
                statement.executeUpdate();
            }
        }

        savedOrganizerIds.clear();
    }
}
