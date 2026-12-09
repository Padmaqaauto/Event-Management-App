
package se.lexicon.eventmanagement.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import se.lexicon.eventmanagement.exception.DuplicateOrganizerException;
import se.lexicon.eventmanagement.model.Organizer;
import se.lexicon.eventmanagement.repository.OrganizerRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class OrganizerServiceTest {

    private FakeOrganizerRepository fakeOrganizerRepository;
    private OrganizerService organizerService;

    @BeforeEach
    void setUp() {

        fakeOrganizerRepository = new FakeOrganizerRepository();
        organizerService = new OrganizerService(fakeOrganizerRepository);
    }

    // --------------------------------------------------
    // CONSTRUCTOR TEST
    // --------------------------------------------------

    @Test
    void constructorShouldThrowExceptionWhenRepositoryIsNull() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new OrganizerService(null)
        );
    }

    @Test
    void registerOrganizerShouldSaveOrganizer() {
        Organizer organizer = new Organizer("Community Center", "center@example.com");

        Organizer result = organizerService.registerOrganizer(organizer);

        assertNotNull(result);
        assertEquals("Community Center", result.getName());
        assertEquals("center@example.com", result.getEmail());
        assertTrue(result.getId() > 0);
        assertTrue(fakeOrganizerRepository.findById(result.getId()).isPresent());
    }

    @Test
    void registerOrganizerShouldThrowExceptionWhenOrganizerIsNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> organizerService.registerOrganizer(null)
        );
    }

    @Test
    void registerOrganizerShouldRejectMissingNameBeforeSaving() {
        Organizer organizer = new Organizer();
        organizer.setEmail("valid@example.com");

        assertThrows(
                IllegalArgumentException.class,
                () -> organizerService.registerOrganizer(organizer)
        );
        assertTrue(fakeOrganizerRepository.findAll().isEmpty());
    }

    @Test
    void registerOrganizerShouldRejectExistingEmailWithoutSaving() {
        Organizer existing = createOrganizer(
                1L, "Existing Organizer", "existing@example.com"
        );
        fakeOrganizerRepository.organizers.add(existing);
        Organizer duplicate = new Organizer(
                "Another Organizer",
                "  EXISTING@EXAMPLE.COM  "
        );

        DuplicateOrganizerException exception = assertThrows(
                DuplicateOrganizerException.class,
                () -> organizerService.registerOrganizer(duplicate)
        );

        assertEquals("Organizer email already exists.", exception.getMessage());
        assertEquals(1, fakeOrganizerRepository.findAll().size());
    }

    // --------------------------------------------------
    // GET ORGANIZER BY ID TESTS
    // --------------------------------------------------

    @Test
    void getOrganizerByIdShouldReturnOrganizerWhenIdExists() {

        // Arrange
        Organizer organizer = createOrganizer(1L, "John", "john@test.com");
        fakeOrganizerRepository.organizers.add(organizer);

        // Act
        Optional<Organizer> result =
                organizerService.getOrganizerById(1L);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(organizer, result.get());
        assertEquals("John", result.get().getName());
    }

    @Test
    void getOrganizerByIdShouldReturnEmptyWhenIdDoesNotExist() {

        // Act
        Optional<Organizer> result =
                organizerService.getOrganizerById(100L);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void getOrganizerByIdShouldThrowExceptionWhenIdIsInvalid() {

        assertAll(
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> organizerService.getOrganizerById(0)
                ),
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> organizerService.getOrganizerById(-1)
                )
        );
    }

    // --------------------------------------------------
    // GET ALL ORGANIZERS TESTS
    // --------------------------------------------------

    @Test
    void getAllOrganizersShouldReturnAllOrganizers() {

        // Arrange
        Organizer firstOrganizer =
                createOrganizer(1L, "John", "john@test.com");

        Organizer secondOrganizer =
                createOrganizer(2L, "Mary", "mary@test.com");

        fakeOrganizerRepository.organizers.add(firstOrganizer);
        fakeOrganizerRepository.organizers.add(secondOrganizer);

        // Act
        List<Organizer> result =
                organizerService.getAllOrganizers();

        // Assert
        assertEquals(2, result.size());
        assertEquals(firstOrganizer, result.get(0));
        assertEquals(secondOrganizer, result.get(1));
    }

    @Test
    void getAllOrganizersShouldReturnEmptyListWhenNoOrganizersExist() {

        // Act
        List<Organizer> result =
                organizerService.getAllOrganizers();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // --------------------------------------------------
    // TEST DATA HELPER
    // --------------------------------------------------

    private Organizer createOrganizer(
            long id,
            String name,
            String email) {

        LocalDateTime now = LocalDateTime.now();

        return new Organizer(
                id,
                name,
                email,
                now,
                now
        );
    }

    // --------------------------------------------------
    // FAKE REPOSITORY
    // --------------------------------------------------

    private static class FakeOrganizerRepository
            implements OrganizerRepository {

        private final List<Organizer> organizers = new ArrayList<>();

        private long nextId = 1;

        @Override
        public Organizer save(Organizer organizer) {
            LocalDateTime now = LocalDateTime.now();
            Organizer saved = new Organizer(
                    nextId++,
                    organizer.getName(),
                    organizer.getEmail(),
                    now,
                    now
            );
            organizers.add(saved);
            return saved;
        }

        @Override
        public Optional<Organizer> findById(long id) {

            return organizers.stream()
                    .filter(organizer -> organizer.getId() == id)
                    .findFirst();
        }

        @Override
        public boolean existsByEmail(String email) {
            return organizers.stream()
                    .anyMatch(organizer ->
                            organizer.getEmail().equalsIgnoreCase(email.strip())
                    );
        }

        @Override
        public List<Organizer> findAll() {

            return new ArrayList<>(organizers);
        }
    }
}
