package se.lexicon.eventmanagement.ui.console;

import org.junit.jupiter.api.Test;
import se.lexicon.eventmanagement.exception.DuplicateEventException;
import se.lexicon.eventmanagement.exception.DuplicateInvitationException;
import se.lexicon.eventmanagement.exception.DuplicateOrganizerException;
import se.lexicon.eventmanagement.exception.DuplicateParticipantException;
import se.lexicon.eventmanagement.exception.EventCapacityExceededException;
import se.lexicon.eventmanagement.model.Event;
import se.lexicon.eventmanagement.model.IndividualParticipant;
import se.lexicon.eventmanagement.model.Invitation;
import se.lexicon.eventmanagement.model.InvitationStatus;
import se.lexicon.eventmanagement.model.Organizer;
import se.lexicon.eventmanagement.model.OrganizationParticipant;
import se.lexicon.eventmanagement.model.Participant;
import se.lexicon.eventmanagement.repository.EventRepository;
import se.lexicon.eventmanagement.repository.InvitationRepository;
import se.lexicon.eventmanagement.repository.OrganizerRepository;
import se.lexicon.eventmanagement.repository.ParticipantRepository;
import se.lexicon.eventmanagement.service.EventService;
import se.lexicon.eventmanagement.service.InvitationService;
import se.lexicon.eventmanagement.service.OrganizerService;
import se.lexicon.eventmanagement.service.ParticipantService;
import se.lexicon.eventmanagement.validation.PhoneNumberNormalizer;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ConsoleMenuRunnerTest {

    @Test
    void invalidMainMenuInputShowsErrorAndRecovers() throws Exception {
        String output = runConsole(
                "\nletters\n-1\n13\n2.5\n999999999999999999999\n0\n"
        );

        assertEquals(6, occurrences(output, "Invalid menu choice."));
        assertTrue(output.contains("Goodbye!"));
    }

    @Test
    void endOfInputExitsNormally() throws Exception {
        assertTrue(runConsole("").contains("Goodbye!"));
    }

    @Test
    void pastStartDateShowsErrorBeforeAskingForEndDate() throws Exception {
        FakeEventRepository eventRepository = new FakeEventRepository();
        String output = runConsole(
                "2\nPast Event\nEvent description\n"
                        + "2026-11-30T14:00\n0\n",
                eventRepository
        );

        assertTrue(output.contains(
                "Unable to create event: Event start date and time must be in the future."
        ));
        assertFalse(output.contains("End date and time (format:"));
        assertEquals(0, eventRepository.saveCalls);
        assertTrue(output.contains("Goodbye!"));
    }

    @Test
    void blankDescriptionShowsErrorBeforeAskingForStartDate() throws Exception {
        String output = runConsole("2\nEvent\n   \n0\n");

        assertTrue(output.contains(
                "Unable to create event: Event description is required."
        ));
        assertFalse(output.contains("Start date and time (format:"));
    }

    @Test
    void invalidStartDateShowsErrorBeforeAskingForEndDate() throws Exception {
        for (String invalidStart : List.of(
                "not-a-date",
                "2026-02-30T14:00"
        )) {
            String output = runConsole(
                    "2\nEvent\nDescription\n" + invalidStart + "\n0\n"
            );

            assertTrue(output.contains(
                    "Event start date and time must use the format yyyy-MM-ddTHH:mm."
            ));
            assertFalse(output.contains("End date and time (format:"));
        }
    }

    @Test
    void invalidCapacityShowsErrorBeforeAskingForOrganizer() throws Exception {
        LocalDateTime start = LocalDateTime.now()
                .plusDays(2)
                .withSecond(0)
                .withNano(0);
        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

        for (String invalidCapacity : List.of("0", "-1", "two", "2147483648")) {
            String output = runConsole(
                    "2\nEvent\nDescription\n"
                            + start.format(formatter) + "\n"
                            + start.plusHours(1).format(formatter) + "\n"
                            + "Hall\n" + invalidCapacity + "\n0\n"
            );

            assertTrue(output.contains("Event capacity"));
            assertFalse(output.contains("Enter organizer ID:"));
        }
    }

    @Test
    void validFutureEventIsPersistedBeforeSuccessIsDisplayed() throws Exception {
        LocalDateTime start = LocalDateTime.now()
                .plusDays(2)
                .withSecond(0)
                .withNano(0);
        LocalDateTime end = start.plusHours(2);
        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
        FakeEventRepository eventRepository = new FakeEventRepository();
        String output = runConsole(
                "2\nFuture Event\nEvent description\n"
                        + start.format(formatter) + "\n"
                        + end.format(formatter) + "\n"
                        + "Community Hall\n20\n1\n0\n",
                eventRepository
        );

        assertEquals(1, eventRepository.saveCalls);
        assertTrue(output.contains("Event created successfully!"));
    }

    @Test
    void capacityFailureDuringEventUpdateIsDisplayedWithoutTerminatingMenu()
            throws Exception {
        FakeEventRepository eventRepository = new FakeEventRepository();
        LocalDateTime start = LocalDateTime.now().plusDays(2);
        LocalDateTime timestamp = LocalDateTime.now();
        Event existing = new Event(
                1L,
                "Existing Event",
                "Description",
                start,
                start.plusHours(2),
                "Hall",
                10,
                testOrganizer(),
                timestamp,
                timestamp
        );
        eventRepository.events.add(existing);
        eventRepository.rejectCapacityUpdate = true;
        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
        String output = runConsole(
                "3\n1\nUpdated Event\nDescription\n"
                        + start.format(formatter) + "\n"
                        + start.plusHours(2).format(formatter) + "\n"
                        + "Hall\n1\n1\n0\n",
                eventRepository
        );

        assertTrue(output.contains(
                "Unable to update event: Event capacity cannot be reduced below accepted participants."
        ));
        assertTrue(output.contains("Goodbye!"));
        assertFalse(output.contains("Exception in thread"));
        assertEquals("Existing Event", eventRepository.events.get(0).getTitle());
    }

    @Test
    void attendanceListIncludesOnlyAcceptedParticipants() throws Exception {
        FakeEventRepository eventRepository = new FakeEventRepository();
        FakeInvitationRepository invitationRepository =
                new FakeInvitationRepository();
        LocalDateTime start = LocalDateTime.now().plusDays(2);
        LocalDateTime timestamp = LocalDateTime.now();
        Event event = new Event(
                1L,
                "Attendance Event",
                "Description",
                start,
                start.plusHours(2),
                "Hall",
                3,
                testOrganizer(),
                timestamp,
                timestamp
        );
        eventRepository.events.add(event);
        invitationRepository.invitations.add(new Invitation(
                1L,
                event,
                new IndividualParticipant(
                        1L,
                        "accepted@example.com",
                        "0700000001",
                        "Accepted",
                        "Person"
                ),
                InvitationStatus.ACCEPTED,
                timestamp
        ));
        invitationRepository.invitations.add(new Invitation(
                2L,
                event,
                new IndividualParticipant(
                        2L,
                        "pending@example.com",
                        "0700000002",
                        "Pending",
                        "Person"
                ),
                InvitationStatus.PENDING,
                timestamp
        ));
        invitationRepository.invitations.add(new Invitation(
                3L,
                event,
                new OrganizationParticipant(
                        3L,
                        "declined@example.com",
                        "0700000003",
                        "Declined Org",
                        "Contact Person"
                ),
                InvitationStatus.DECLINED,
                timestamp
        ));

        String output = runConsole(
                "10\n1\n0\n",
                eventRepository,
                invitationRepository
        );

        assertTrue(output.contains("Accepted Person"));
        assertFalse(output.contains("Pending Person"));
        assertFalse(output.contains("Declined Org"));
        assertTrue(output.contains("Total accepted participants: 1"));
    }

    @Test
    void duplicateParticipantFailureShowsSpecificMessage() throws Exception {
        FakeParticipantRepository participantRepository =
                new FakeParticipantRepository();
        participantRepository.participants.add(new IndividualParticipant(
                7L,
                "person@example.com",
                "0700000000",
                "Existing",
                "Participant"
        ));

        String output = runConsole(
                "1\n individual \nFirst\nLast\n  PERSON@EXAMPLE.COM  \n0\n",
                new FakeEventRepository(),
                new FakeInvitationRepository(),
                participantRepository
        );

        assertTrue(output.contains(
                "Participant registration failed: Participant email already exists."
        ));
        assertFalse(output.contains("Enter phone number:"));
        assertFalse(output.contains("Participant registered successfully!"));
    }

    @Test
    void duplicateParticipantPhoneIsReportedBeforeSaving() throws Exception {
        FakeParticipantRepository participantRepository =
                new FakeParticipantRepository();
        participantRepository.participants.add(new IndividualParticipant(
                7L,
                "existing@example.com",
                "+46 070 123 45 67",
                "Existing",
                "Participant"
        ));

        String output = runConsole(
                "1\n2\nExample Organization\nContact\n"
                        + "new@example.com\n+46-070-123-45-67\n0\n",
                new FakeEventRepository(),
                new FakeInvitationRepository(),
                participantRepository
        );

        assertTrue(output.contains(
                "Participant registration failed: Participant phone number already exists."
        ));
        assertEquals(0, participantRepository.saveCalls);
        assertFalse(output.contains("Participant registered successfully!"));
        assertTrue(output.contains("Goodbye!"));
        assertFalse(output.contains("Exception in thread"));
    }

    @Test
    void participantEmailRaceAfterAvailabilityCheckShowsSpecificMessage()
            throws Exception {
        FakeParticipantRepository participantRepository =
                new FakeParticipantRepository();
        participantRepository.rejectDuplicateSave = true;

        String output = runConsole(
                "1\n1\nFirst\nLast\nperson@example.com\n0701234567\n0\n",
                new FakeEventRepository(),
                new FakeInvitationRepository(),
                participantRepository
        );

        assertTrue(output.contains(
                "Participant registration failed: Participant email already exists."
        ));
        assertTrue(output.contains("Enter phone number (10 digits"));
    }

    @Test
    void participantRegistrationTrimsFieldsAndAcceptsInternationalNames()
            throws Exception {
        FakeParticipantRepository participantRepository =
                new FakeParticipantRepository();

        String output = runConsole(
                "1\nINDIVIDUAL\n  Élodie O'Connor  \n"
                        + "  García-Smith  \n  person@example.com  \n"
                        + "  +46 070 123 45 67  \n0\n",
                new FakeEventRepository(),
                new FakeInvitationRepository(),
                participantRepository
        );

        assertTrue(output.contains("Participant registered successfully!"));
        assertTrue(output.contains("Name: Élodie O'Connor García-Smith"));
        assertEquals(1, participantRepository.saveCalls);
        assertEquals(
                "person@example.com",
                participantRepository.savedParticipants.get(0).getEmail()
        );
        assertEquals(
                "+46 070 123 45 67",
                participantRepository.savedParticipants.get(0).getPhoneNumber()
        );
    }

    @Test
    void participantRegistrationRejectsPhoneWithWrongDigitCountImmediately()
            throws Exception {
        FakeParticipantRepository participantRepository =
                new FakeParticipantRepository();

        String output = runConsole(
                "1\n1\nFirst\nLast\nperson@example.com\n070123456\n0\n",
                new FakeEventRepository(),
                new FakeInvitationRepository(),
                participantRepository
        );

        assertTrue(output.contains(
                "Phone number must contain exactly 10 digits, excluding the default +46 country code."
        ));
        assertEquals(0, participantRepository.saveCalls);
        assertFalse(output.contains("Participant registered successfully!"));
        assertFalse(output.contains("Exception in thread"));
    }

    @Test
    void participantRegistrationRejectsInvalidTypeAndEmailBeforeNextField()
            throws Exception {
        String invalidTypeOutput = runConsole(
                "1\n\n0\n"
        );
        assertTrue(invalidTypeOutput.contains("Invalid participant type."));
        assertFalse(invalidTypeOutput.contains("Enter first name:"));

        String invalidEmailOutput = runConsole(
                "1\n1\nFirst\nLast\nnot-an-email\n0\n"
        );
        assertTrue(invalidEmailOutput.contains(
                "Email must be a valid email address."
        ));
        assertFalse(invalidEmailOutput.contains("Enter phone number:"));
    }

    @Test
    void organizerRegistrationRejectsInvalidEmail() throws Exception {
        String output = runConsole(
                "12\nCommunity Center\nnot-an-email\n0\n"
        );

        assertTrue(output.contains(
                "Organizer email must be a valid email address."
        ));
        assertFalse(output.contains("Organizer registered successfully!"));
    }

    @Test
    void duplicateEventFailureShowsSpecificMessage() throws Exception {
        LocalDateTime start = LocalDateTime.now()
                .plusDays(2)
                .withSecond(0)
                .withNano(0);
        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
        FakeEventRepository eventRepository = new FakeEventRepository();
        eventRepository.rejectDuplicate = true;

        String output = runConsole(
                "2\nEvent\nDescription\n"
                        + start.format(formatter) + "\n"
                        + start.plusHours(1).format(formatter) + "\n"
                        + "Hall\n10\n1\n0\n",
                eventRepository
        );

        assertTrue(output.contains("Unable to create event: Event already exists."));
        assertFalse(output.contains("Event created successfully!"));
        assertTrue(output.contains("Goodbye!"));
    }

    @Test
    void duplicateOrganizerFailureShowsSpecificMessage() throws Exception {
        FakeOrganizerRepository organizerRepository =
                new FakeOrganizerRepository(testOrganizer());
        String output = runConsole(
                "12\nTest Organizer\n  ORGANIZER@EXAMPLE.COM  \n0\n",
                new FakeEventRepository(),
                new FakeInvitationRepository(),
                new FakeParticipantRepository(),
                organizerRepository
        );

        assertTrue(output.contains(
                "Organizer registration failed: Organizer email already exists."
        ));
        assertFalse(output.contains("Organizer registered successfully!"));
        assertTrue(output.contains("Goodbye!"));
    }

    @Test
    void organizerEmailRaceAfterAvailabilityCheckShowsSpecificMessage()
            throws Exception {
        FakeOrganizerRepository organizerRepository =
                new FakeOrganizerRepository(testOrganizer());
        organizerRepository.rejectDuplicateSave = true;

        String output = runConsole(
                "12\nNew Organizer\nnew-organizer@example.com\n0\n",
                new FakeEventRepository(),
                new FakeInvitationRepository(),
                new FakeParticipantRepository(),
                organizerRepository
        );

        assertTrue(output.contains(
                "Organizer registration failed: Organizer email already exists."
        ));
        assertFalse(output.contains("Organizer registered successfully!"));
    }

    @Test
    void duplicateInvitationFailureShowsSpecificMessage() throws Exception {
        FakeEventRepository eventRepository = new FakeEventRepository();
        LocalDateTime start = LocalDateTime.now().plusDays(2);
        LocalDateTime timestamp = LocalDateTime.now();
        eventRepository.events.add(new Event(
                1L,
                "Invitation Event",
                "Description",
                start,
                start.plusHours(1),
                "Hall",
                10,
                testOrganizer(),
                timestamp,
                timestamp
        ));
        FakeParticipantRepository participantRepository =
                new FakeParticipantRepository();
        participantRepository.participants.add(new IndividualParticipant(
                1L,
                "person@example.com",
                "0700000000",
                "Test",
                "Participant"
        ));
        FakeInvitationRepository invitationRepository =
                new FakeInvitationRepository();
        invitationRepository.rejectDuplicateSave = true;

        String output = runConsole(
                "5\n1\n1\n0\n",
                eventRepository,
                invitationRepository,
                participantRepository
        );

        assertTrue(output.contains(
                "Invitation creation failed: This participant has already been invited to this event."
        ));
        assertFalse(output.contains("Invitation created successfully!"));
        assertTrue(output.contains("Goodbye!"));
    }

    private String runConsole(String input) throws Exception {
        return runConsole(input, new FakeEventRepository());
    }

    private String runConsole(
            String input,
            FakeEventRepository eventRepository
    ) throws Exception {
        return runConsole(input, eventRepository, new FakeInvitationRepository());
    }

    private String runConsole(
            String input,
            FakeEventRepository eventRepository,
            FakeInvitationRepository invitationRepository
    ) throws Exception {
        return runConsole(
                input,
                eventRepository,
                invitationRepository,
                new FakeParticipantRepository()
        );
    }

    private String runConsole(
            String input,
            FakeEventRepository eventRepository,
            FakeInvitationRepository invitationRepository,
            FakeParticipantRepository participantRepository
    ) throws Exception {
        return runConsole(
                input,
                eventRepository,
                invitationRepository,
                participantRepository,
                new FakeOrganizerRepository(testOrganizer())
        );
    }

    private String runConsole(
            String input,
            FakeEventRepository eventRepository,
            FakeInvitationRepository invitationRepository,
            FakeParticipantRepository participantRepository,
            FakeOrganizerRepository organizerRepository
    ) throws Exception {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try {
            System.setIn(new ByteArrayInputStream(
                    input.getBytes(StandardCharsets.UTF_8)
            ));
            System.setOut(new PrintStream(
                    output,
                    true,
                    StandardCharsets.UTF_8
            ));

            ConsoleMenuRunner runner = new ConsoleMenuRunner(
                    new EventService(eventRepository),
                    new ParticipantService(participantRepository),
                    new InvitationService(invitationRepository),
                    new OrganizerService(organizerRepository)
            );
            runner.run();
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }

        return output.toString(StandardCharsets.UTF_8);
    }

    private Organizer testOrganizer() {
        return new Organizer(
                    1L,
                    "Test Organizer",
                    "organizer@example.com",
                    LocalDateTime.now(),
                    LocalDateTime.now()
        );
    }

    private int occurrences(String text, String value) {
        return (text.length() - text.replace(value, "").length())
                / value.length();
    }

    private static class FakeEventRepository implements EventRepository {
        private final List<Event> events = new ArrayList<>();
        private int saveCalls;
        private boolean rejectCapacityUpdate;
        private boolean rejectDuplicate;

        @Override
        public Event save(Event event) {
            saveCalls++;
            if (rejectDuplicate) {
                throw new DuplicateEventException("Event already exists.", null);
            }
            LocalDateTime now = LocalDateTime.now();
            Event saved = new Event(
                    1L,
                    event.getTitle(),
                    event.getDescription(),
                    event.getStartDateTime(),
                    event.getEndDateTime(),
                    event.getLocation(),
                    event.getCapacity(),
                    event.getOrganizer(),
                    now,
                    now
            );
            events.add(saved);
            return saved;
        }

        @Override
        public Optional<Event> findById(long id) {
            return events.stream()
                    .filter(event -> event.getId() == id)
                    .findFirst();
        }

        @Override
        public List<Event> findAll() {
            return new ArrayList<>(events);
        }

        @Override
        public Event update(Event event) {
            if (rejectCapacityUpdate) {
                throw new EventCapacityExceededException(
                        "Event capacity cannot be reduced below accepted participants."
                );
            }
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean deleteById(long id) {
            return events.removeIf(event -> event.getId() == id);
        }
    }

    private static class FakeParticipantRepository
            implements ParticipantRepository {
        private final List<Participant> participants = new ArrayList<>();
        private final List<Participant> savedParticipants = new ArrayList<>();
        private int saveCalls;
        private boolean rejectDuplicateSave;
        private boolean rejectDuplicatePhoneSave;

        @Override
        public Participant save(Participant participant) {
            saveCalls++;
            if (rejectDuplicatePhoneSave) {
                throw new DuplicateParticipantException(
                        "Participant phone number already exists.",
                        null
                );
            }
            if (rejectDuplicateSave) {
                throw new DuplicateParticipantException(
                        "Participant email already exists.",
                        null
                );
            }
            savedParticipants.add(participant);
            return participant;
        }

        @Override
        public Optional<Participant> findById(long id) {
            return participants.stream()
                    .filter(participant -> participant.getId() == id)
                    .findFirst();
        }

        @Override
        public boolean existsByEmail(String email) {
            return allParticipants().stream().anyMatch(participant ->
                    participant.getEmail().equalsIgnoreCase(email.strip())
            );
        }

        @Override
        public boolean existsByPhoneNumber(String phoneNumber) {
            return allParticipants().stream().anyMatch(participant ->
                    PhoneNumberNormalizer.normalize(
                            participant.getPhoneNumber()
                    ).equals(PhoneNumberNormalizer.normalize(phoneNumber))
            );
        }

        private List<Participant> allParticipants() {
            List<Participant> all = new ArrayList<>(participants);
            all.addAll(savedParticipants);
            return all;
        }

        @Override
        public List<Participant> findAll() {
            return List.of();
        }

        @Override
        public Participant update(Participant participant) {
            return participant;
        }

        @Override
        public boolean deleteById(long id) {
            return false;
        }
    }

    private static class FakeOrganizerRepository
            implements OrganizerRepository {
        private final Organizer organizer;
        private boolean rejectDuplicateSave;

        private FakeOrganizerRepository(Organizer organizer) {
            this.organizer = organizer;
        }

        @Override
        public Organizer save(Organizer value) {
            if (rejectDuplicateSave) {
                throw new DuplicateOrganizerException(
                        "Organizer email already exists.",
                        null
                );
            }
            return value;
        }

        @Override
        public Optional<Organizer> findById(long id) {
            return id == organizer.getId()
                    ? Optional.of(organizer)
                    : Optional.empty();
        }

        @Override
        public boolean existsByEmail(String email) {
            return organizer.getEmail().equalsIgnoreCase(email.strip());
        }

        @Override
        public List<Organizer> findAll() {
            return List.of(organizer);
        }
    }

    private static class FakeInvitationRepository
            implements InvitationRepository {
        private final List<Invitation> invitations = new ArrayList<>();
        private boolean rejectDuplicateSave;

        @Override
        public Invitation save(Invitation invitation) {
            if (rejectDuplicateSave) {
                throw new DuplicateInvitationException(
                        "This participant has already been invited to this event."
                );
            }
            return invitation;
        }

        @Override
        public Optional<Invitation> findById(long id) {
            return invitations.stream()
                    .filter(invitation -> invitation.getId() == id)
                    .findFirst();
        }

        @Override
        public List<Invitation> findAll() {
            return new ArrayList<>(invitations);
        }

        @Override
        public List<Invitation> findByEventId(long eventId) {
            return invitations.stream()
                    .filter(invitation ->
                            invitation.getEvent().getId() == eventId)
                    .toList();
        }

        @Override
        public List<Invitation> findByParticipantId(long participantId) {
            return invitations.stream()
                    .filter(invitation ->
                            invitation.getParticipant().getId() == participantId)
                    .toList();
        }

        @Override
        public Invitation update(Invitation invitation) {
            for (int i = 0; i < invitations.size(); i++) {
                if (invitations.get(i).getId() == invitation.getId()) {
                    invitations.set(i, invitation);
                    return invitation;
                }
            }
            throw new IllegalArgumentException("Invitation does not exist.");
        }

        @Override
        public boolean deleteById(long id) {
            return invitations.removeIf(
                    invitation -> invitation.getId() == id
            );
        }
    }
}
