
package se.lexicon.eventmanagement.repository.jdbc;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import se.lexicon.eventmanagement.database.DatabaseConnection;
import se.lexicon.eventmanagement.exception.DuplicateOrganizerException;
import se.lexicon.eventmanagement.model.Organizer;
import se.lexicon.eventmanagement.testutil.TestDatabaseSupport;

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
        databaseConnection = TestDatabaseSupport.createDatabaseConnection();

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

    @Test
    void saveShouldInsertOrganizerAndReturnGeneratedValues() {
        Organizer organizer = new Organizer(
                "Saved Test Organizer",
                "saved-organizer-" + UUID.randomUUID() + "@test.com"
        );

        Organizer savedOrganizer = organizerRepository.save(organizer);
        savedOrganizerIds.add(savedOrganizer.getId());

        assertTrue(savedOrganizer.getId() > 0);
        assertEquals(organizer.getName(), savedOrganizer.getName());
        assertEquals(organizer.getEmail(), savedOrganizer.getEmail());
        assertNotNull(savedOrganizer.getCreatedAt());
        assertNotNull(savedOrganizer.getUpdatedAt());

        Organizer foundOrganizer = organizerRepository
                .findById(savedOrganizer.getId())
                .orElseThrow();
        assertEquals(savedOrganizer.getEmail(), foundOrganizer.getEmail());
    }

    @Test
    void saveShouldRejectNullOrganizer() {
        assertThrows(
                IllegalArgumentException.class,
                () -> organizerRepository.save(null)
        );
    }

    @Test
    void saveShouldRejectDuplicateEmail() {
        String email = "duplicate-" + UUID.randomUUID() + "@test.com";
        Organizer organizer = new Organizer("First Organizer", email);
        Organizer saved = organizerRepository.save(organizer);
        savedOrganizerIds.add(saved.getId());

        assertThrows(
                DuplicateOrganizerException.class,
                () -> organizerRepository.save(
                        new Organizer("Second Organizer", email.toUpperCase())
                )
        );
    }

    @Test
    void existsByEmailShouldFindRegisteredOrganizerEmail() throws SQLException {
        Organizer saved = createOrganizer("Email Lookup Organizer");

        assertTrue(organizerRepository.existsByEmail(saved.getEmail()));
        assertTrue(organizerRepository.existsByEmail(
                " " + saved.getEmail().toUpperCase() + " "
        ));
        assertFalse(organizerRepository.existsByEmail(
                "missing-" + UUID.randomUUID() + "@test.com"
        ));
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

        Throwable cleanupFailure = null;
        String sql = "DELETE FROM public.organizer WHERE id = ?";

        for (Long id : savedOrganizerIds) {
            try (Connection connection = databaseConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setLong(1, id);
                statement.executeUpdate();
            } catch (SQLException | RuntimeException | Error failure) {
                if (cleanupFailure == null) {
                    cleanupFailure = failure;
                } else {
                    cleanupFailure.addSuppressed(failure);
                }
            }
        }

        if (cleanupFailure instanceof SQLException exception) {
            throw exception;
        }
        if (cleanupFailure instanceof RuntimeException exception) {
            throw exception;
        }
        if (cleanupFailure instanceof Error error) {
            throw error;
        }
    }
}
