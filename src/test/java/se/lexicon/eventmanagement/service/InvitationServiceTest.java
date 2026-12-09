
package se.lexicon.eventmanagement.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import se.lexicon.eventmanagement.exception.DuplicateInvitationException;
import se.lexicon.eventmanagement.exception.EventCapacityExceededException;
import se.lexicon.eventmanagement.exception.InvitationNotFoundException;
import se.lexicon.eventmanagement.model.Event;
import se.lexicon.eventmanagement.model.IndividualParticipant;
import se.lexicon.eventmanagement.model.Invitation;
import se.lexicon.eventmanagement.model.InvitationStatus;
import se.lexicon.eventmanagement.model.Organizer;
import se.lexicon.eventmanagement.model.Participant;
import se.lexicon.eventmanagement.repository.InvitationRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class InvitationServiceTest {

    private FakeInvitationRepository invitationRepository;
    private InvitationService invitationService;

    @BeforeEach
    void setUp() {
        invitationRepository = new FakeInvitationRepository();
        invitationService = new InvitationService(invitationRepository);
    }

    // --------------------------------------------------
    // CONSTRUCTOR
    // --------------------------------------------------

    @Test
    void constructorShouldThrowExceptionWhenRepositoryIsNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new InvitationService(null)
        );
    }

    // --------------------------------------------------
    // INVITATION CREATION
    // --------------------------------------------------

    @Test
    void createInvitationShouldThrowExceptionWhenEventIsNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> invitationService.createInvitation(
                        null,
                        createParticipant(1L)
                )
        );
    }

    @Test
    void createInvitationShouldThrowExceptionWhenEventIsNotPersisted() {
        Event event = createNewEvent();

        assertThrows(
                IllegalArgumentException.class,
                () -> invitationService.createInvitation(
                        event,
                        createParticipant(1L)
                )
        );
    }

    @Test
    void createInvitationShouldThrowExceptionWhenParticipantIsNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> invitationService.createInvitation(
                        createEvent(1),
                        null
                )
        );
    }

    @Test
    void createInvitationShouldThrowExceptionWhenParticipantIsNotRegistered() {
        Participant participant = createNewParticipant();

        assertThrows(
                IllegalArgumentException.class,
                () -> invitationService.createInvitation(
                        createEvent(1),
                        participant
                )
        );
    }

    @Test
    void createInvitationShouldSaveInvitationSuccessfully() {
        Event event = createEvent(10);
        Participant participant = createParticipant(1L);

        Invitation result =
                invitationService.createInvitation(event, participant);

        assertNotNull(result);
        assertSame(event, result.getEvent());
        assertSame(participant, result.getParticipant());
        assertEquals(InvitationStatus.PENDING, result.getStatus());

        assertEquals(1, invitationRepository.findAll().size());
    }

    @Test
    void createInvitationShouldThrowExceptionWhenDuplicateExists() {
        Event event = createEvent(10);
        Participant participant = createParticipant(1L);

        invitationRepository.save(
                createInvitation(1L, event, participant,
                        InvitationStatus.PENDING)
        );

        assertThrows(
                DuplicateInvitationException.class,
                () -> invitationService.createInvitation(event, participant)
        );

        assertEquals(1, invitationRepository.findAll().size());
    }

    // --------------------------------------------------
    // RETRIEVAL
    // --------------------------------------------------

    @Test
    void getInvitationByIdShouldThrowExceptionWhenIdIsInvalid() {
        assertThrows(
                IllegalArgumentException.class,
                () -> invitationService.getInvitationById(0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> invitationService.getInvitationById(-1)
        );
    }

    @Test
    void getInvitationByIdShouldReturnInvitationWhenFound() {
        Invitation invitation = createInvitation(1L);

        invitationRepository.save(invitation);

        Optional<Invitation> result =
                invitationService.getInvitationById(1L);

        assertTrue(result.isPresent());
        assertSame(invitation, result.get());
    }

    @Test
    void getInvitationByIdShouldReturnEmptyWhenNotFound() {
        Optional<Invitation> result =
                invitationService.getInvitationById(100L);

        assertTrue(result.isEmpty());
    }

    @Test
    void getAllInvitationsShouldReturnAllInvitations() {
        Invitation first = createInvitation(1L);
        Invitation second = createInvitation(2L);

        invitationRepository.save(first);
        invitationRepository.save(second);

        List<Invitation> result =
                invitationService.getAllInvitations();

        assertEquals(2, result.size());
        assertTrue(result.contains(first));
        assertTrue(result.contains(second));
    }

    @Test
    void getInvitationsByEventIdShouldThrowExceptionWhenIdIsInvalid() {
        assertThrows(
                IllegalArgumentException.class,
                () -> invitationService.getInvitationsByEventId(0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> invitationService.getInvitationsByEventId(-1)
        );
    }

    @Test
    void getInvitationsByEventIdShouldReturnMatchingInvitations() {
        Event firstEvent = createEvent(1L, 10);
        Event secondEvent = createEvent(2L, 10);

        Invitation first = createInvitation(
                1L, firstEvent, createParticipant(1L),
                InvitationStatus.PENDING
        );

        Invitation second = createInvitation(
                2L, firstEvent, createParticipant(2L),
                InvitationStatus.ACCEPTED
        );

        Invitation third = createInvitation(
                3L, secondEvent, createParticipant(3L),
                InvitationStatus.PENDING
        );

        invitationRepository.save(first);
        invitationRepository.save(second);
        invitationRepository.save(third);

        List<Invitation> result =
                invitationService.getInvitationsByEventId(1L);

        assertEquals(2, result.size());
        assertTrue(result.contains(first));
        assertTrue(result.contains(second));
        assertFalse(result.contains(third));
    }

    @Test
    void filterInvitationsByStatusShouldReturnPendingInvitations() {
        List<Invitation> invitations = createInvitationsForEachStatus();

        List<Invitation> result = invitationService.filterInvitationsByStatus(
                invitations,
                InvitationStatus.PENDING
        );

        assertEquals(List.of(invitations.get(0)), result);
    }

    @Test
    void filterInvitationsByStatusShouldReturnAcceptedInvitations() {
        List<Invitation> invitations = createInvitationsForEachStatus();

        List<Invitation> result = invitationService.filterInvitationsByStatus(
                invitations,
                InvitationStatus.ACCEPTED
        );

        assertEquals(List.of(invitations.get(1)), result);
    }

    @Test
    void filterInvitationsByStatusShouldReturnDeclinedInvitations() {
        List<Invitation> invitations = createInvitationsForEachStatus();

        List<Invitation> result = invitationService.filterInvitationsByStatus(
                invitations,
                InvitationStatus.DECLINED
        );

        assertEquals(List.of(invitations.get(2)), result);
    }

    @Test
    void filterInvitationsByStatusShouldReturnEmptyWhenThereAreNoMatches() {
        List<Invitation> invitations = List.of(
                createInvitation(
                        1L,
                        createEvent(10),
                        createParticipant(1L),
                        InvitationStatus.PENDING
                )
        );

        List<Invitation> result = invitationService.filterInvitationsByStatus(
                invitations,
                InvitationStatus.DECLINED
        );

        assertTrue(result.isEmpty());
    }

    @Test
    void allStatusFilterShouldPreserveExistingEventInvitationListing() {
        Event event = createEvent(10);
        List<Invitation> invitations = createInvitationsForEachStatus(event);
        invitations.forEach(invitationRepository::save);

        List<Invitation> eventInvitations =
                invitationService.getInvitationsByEventId(event.getId());
        List<Invitation> acceptedInvitations =
                invitationService.filterInvitationsByStatus(
                        eventInvitations,
                        InvitationStatus.ACCEPTED
                );

        assertEquals(3, eventInvitations.size());
        assertEquals(
                List.of(
                        InvitationStatus.PENDING,
                        InvitationStatus.ACCEPTED,
                        InvitationStatus.DECLINED
                ),
                eventInvitations.stream()
                        .map(Invitation::getStatus)
                        .toList()
        );
        assertEquals(List.of(invitations.get(1)), acceptedInvitations);
        assertEquals(3, invitationService.getInvitationsByEventId(event.getId()).size());
    }

    @Test
    void getInvitationsByParticipantIdShouldThrowExceptionWhenIdIsInvalid() {
        assertThrows(
                IllegalArgumentException.class,
                () -> invitationService.getInvitationsByParticipantId(0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> invitationService.getInvitationsByParticipantId(-1)
        );
    }

    @Test
    void getInvitationsByParticipantIdShouldReturnMatchingInvitations() {
        Participant firstParticipant = createParticipant(1L);
        Participant secondParticipant = createParticipant(2L);

        Invitation first = createInvitation(
                1L, createEvent(10), firstParticipant,
                InvitationStatus.PENDING
        );

        Invitation second = createInvitation(
                2L, createEvent(10), firstParticipant,
                InvitationStatus.ACCEPTED
        );

        Invitation third = createInvitation(
                3L, createEvent(10), secondParticipant,
                InvitationStatus.PENDING
        );

        invitationRepository.save(first);
        invitationRepository.save(second);
        invitationRepository.save(third);

        List<Invitation> result =
                invitationService.getInvitationsByParticipantId(1L);

        assertEquals(2, result.size());
        assertTrue(result.contains(first));
        assertTrue(result.contains(second));
        assertFalse(result.contains(third));
    }

    // --------------------------------------------------
    // STATUS UPDATE
    // --------------------------------------------------

    @Test
    void updateInvitationStatusShouldThrowExceptionWhenIdIsInvalid() {
        assertThrows(
                IllegalArgumentException.class,
                () -> invitationService.updateInvitationStatus(
                        0, InvitationStatus.ACCEPTED
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> invitationService.updateInvitationStatus(
                        -1, InvitationStatus.ACCEPTED
                )
        );
    }

    @Test
    void updateInvitationStatusShouldThrowExceptionWhenStatusIsNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> invitationService.updateInvitationStatus(1L, null)
        );
    }

    @Test
    void updateInvitationStatusShouldThrowExceptionWhenInvitationNotFound() {
        assertThrows(
                InvitationNotFoundException.class,
                () -> invitationService.updateInvitationStatus(
                        100L, InvitationStatus.ACCEPTED
                )
        );
    }

    @Test
    void updateInvitationStatusShouldAcceptInvitationWhenCapacityIsAvailable() {
        Event event = createEvent(2);

        Invitation invitation = createInvitation(
                1L, event, createParticipant(1L),
                InvitationStatus.PENDING
        );

        invitationRepository.save(invitation);

        Invitation result = invitationService.updateInvitationStatus(
                1L, InvitationStatus.ACCEPTED
        );

        assertEquals(InvitationStatus.ACCEPTED, result.getStatus());
    }

    @Test
    void updateInvitationStatusShouldThrowExceptionWhenEventIsFull() {
        Event event = createEvent(1);

        Invitation acceptedInvitation = createInvitation(
                1L, event, createParticipant(1L),
                InvitationStatus.ACCEPTED
        );

        Invitation pendingInvitation = createInvitation(
                2L, event, createParticipant(2L),
                InvitationStatus.PENDING
        );

        invitationRepository.save(acceptedInvitation);
        invitationRepository.save(pendingInvitation);

        assertThrows(
                EventCapacityExceededException.class,
                () -> invitationService.updateInvitationStatus(
                        2L, InvitationStatus.ACCEPTED
                )
        );

        assertEquals(
                InvitationStatus.PENDING,
                pendingInvitation.getStatus()
        );
    }

    @Test
    void updateInvitationStatusShouldAllowAlreadyAcceptedInvitation() {
        Event event = createEvent(1);

        Invitation invitation = createInvitation(
                1L, event, createParticipant(1L),
                InvitationStatus.ACCEPTED
        );

        invitationRepository.save(invitation);

        Invitation result = invitationService.updateInvitationStatus(
                1L, InvitationStatus.ACCEPTED
        );

        assertEquals(InvitationStatus.ACCEPTED, result.getStatus());
    }

    @Test
    void updateInvitationStatusShouldAllowDeclinedStatusWhenEventIsFull() {
        Event event = createEvent(1);

        Invitation acceptedInvitation = createInvitation(
                1L, event, createParticipant(1L),
                InvitationStatus.ACCEPTED
        );

        Invitation pendingInvitation = createInvitation(
                2L, event, createParticipant(2L),
                InvitationStatus.PENDING
        );

        invitationRepository.save(acceptedInvitation);
        invitationRepository.save(pendingInvitation);

        Invitation result = invitationService.updateInvitationStatus(
                2L, InvitationStatus.DECLINED
        );

        assertEquals(InvitationStatus.DECLINED, result.getStatus());
    }

    // --------------------------------------------------
    // DELETE
    // --------------------------------------------------

    @Test
    void deleteInvitationShouldThrowExceptionWhenIdIsInvalid() {
        assertThrows(
                IllegalArgumentException.class,
                () -> invitationService.deleteInvitation(0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> invitationService.deleteInvitation(-1)
        );
    }

    @Test
    void deleteInvitationShouldDeleteExistingInvitation() {
        Invitation invitation = createInvitation(1L);

        invitationRepository.save(invitation);

        boolean result = invitationService.deleteInvitation(1L);

        assertTrue(result);
        assertTrue(invitationRepository.findById(1L).isEmpty());
    }

    @Test
    void deleteInvitationShouldReturnFalseWhenInvitationDoesNotExist() {
        boolean result = invitationService.deleteInvitation(100L);

        assertFalse(result);
    }

    @Test
    void updateInvitationStatusShouldAllowEveryDefinedStatusTransition() {

        Event event = createEvent(100);

        long invitationId = 1;

        for (InvitationStatus currentStatus : InvitationStatus.values()) {

            for (InvitationStatus requestedStatus : InvitationStatus.values()) {

                Invitation invitation = createInvitation(
                        invitationId,
                        event,
                        createParticipant(invitationId),
                        currentStatus
                );

                invitationRepository.save(invitation);

                Invitation updatedInvitation =
                        invitationService.updateInvitationStatus(
                                invitationId,
                                requestedStatus
                        );

                assertEquals(
                        requestedStatus,
                        updatedInvitation.getStatus(),
                        "Transition from " + currentStatus
                                + " to " + requestedStatus + " should be allowed."
                );

                invitationId++;
            }
        }
    }

    @Test
    void updateInvitationStatusShouldAcceptDeclinedInvitationWhenCapacityIsAvailable() {

        Event event = createEvent(2);

        Invitation invitation = createInvitation(
                1L,
                event,
                createParticipant(1L),
                InvitationStatus.DECLINED
        );

        invitationRepository.save(invitation);

        Invitation result = invitationService.updateInvitationStatus(
                1L,
                InvitationStatus.ACCEPTED
        );

        assertEquals(InvitationStatus.ACCEPTED, result.getStatus());
    }


    // --------------------------------------------------
    // AVAILABLE SPOTS
    // --------------------------------------------------

    @Test
    void getAvailableSpotsShouldReturnFullCapacityWhenNoInvitationsExist() {

        Event event = createEvent(10);

        int result = invitationService.getAvailableSpots(event);

        assertEquals(10, result);
    }

    @Test
    void getAvailableSpotsShouldCountOnlyAcceptedInvitations() {

        Event event = createEvent(10);

        invitationRepository.save(createInvitation(
                1L, event, createParticipant(1L),
                InvitationStatus.ACCEPTED
        ));

        invitationRepository.save(createInvitation(
                2L, event, createParticipant(2L),
                InvitationStatus.ACCEPTED
        ));

        invitationRepository.save(createInvitation(
                3L, event, createParticipant(3L),
                InvitationStatus.ACCEPTED
        ));

        invitationRepository.save(createInvitation(
                4L, event, createParticipant(4L),
                InvitationStatus.PENDING
        ));

        invitationRepository.save(createInvitation(
                5L, event, createParticipant(5L),
                InvitationStatus.DECLINED
        ));

        int result = invitationService.getAvailableSpots(event);

        assertEquals(7, result);
    }

    @Test
    void getAvailableSpotsShouldReturnZeroWhenEventIsFull() {

        Event event = createEvent(3);

        for (long id = 1; id <= 3; id++) {
            invitationRepository.save(createInvitation(
                    id, event, createParticipant(id),
                    InvitationStatus.ACCEPTED
            ));
        }

        int result = invitationService.getAvailableSpots(event);

        assertEquals(0, result);
    }

    @Test
    void getAvailableSpotsShouldNeverReturnNegativeValue() {

        Event event = createEvent(2);

        for (long id = 1; id <= 3; id++) {
            invitationRepository.save(createInvitation(
                    id, event, createParticipant(id),
                    InvitationStatus.ACCEPTED
            ));
        }

        int result = invitationService.getAvailableSpots(event);

        assertEquals(0, result);
    }

    @Test
    void getAvailableSpotsShouldReflectInvitationStatusChanges() {
        Event event = createEvent(3);
        Invitation invitation = createInvitation(
                1L,
                event,
                createParticipant(1L),
                InvitationStatus.PENDING
        );
        invitationRepository.save(invitation);

        assertEquals(3, invitationService.getAvailableSpots(event));

        invitationService.updateInvitationStatus(
                invitation.getId(),
                InvitationStatus.ACCEPTED
        );

        assertEquals(2, invitationService.getAvailableSpots(event));
    }

    @Test
    void getAvailableSpotsShouldThrowExceptionWhenEventIsNull() {

        assertThrows(
                IllegalArgumentException.class,
                () -> invitationService.getAvailableSpots(null)
        );
    }

    @Test
    void getAvailableSpotsShouldThrowExceptionWhenEventIsNotPersisted() {

        Event event = createNewEvent();

        assertThrows(
                IllegalArgumentException.class,
                () -> invitationService.getAvailableSpots(event)
        );
    }


    // --------------------------------------------------
    // HELPER METHODS
    // --------------------------------------------------

    private Organizer createOrganizer() {
        LocalDateTime now = LocalDateTime.now();

        return new Organizer(
                1L,
                "Test Organizer",
                "organizer@example.com",
                now,
                now
        );
    }

    private Event createEvent(int capacity) {
        return createEvent(1L, capacity);
    }

    private Event
    createEvent(long id, int capacity) {
        LocalDateTime start = LocalDateTime.now().plusDays(1);

        return new Event(
                id,
                "Test Event",
                "Event description",
                start,
                start.plusHours(2),
                "Malmo",
                capacity,
                createOrganizer(),
                LocalDateTime.now(),
                LocalDateTime.now()
        );
    }

    private Event createNewEvent() {
        LocalDateTime start = LocalDateTime.now().plusDays(1);

        return new Event(
                "New Event",
                "Event description",
                start,
                start.plusHours(2),
                "Malmo",
                10,
                createOrganizer()
        );
    }

    private IndividualParticipant createParticipant(long id) {
        return new IndividualParticipant(
                id,
                "participant" + id + "@example.com",
                "+460701234567",
                "John",
                "Doe"
        );
    }

    private IndividualParticipant createNewParticipant() {
        return new IndividualParticipant(
                "newparticipant@example.com",
                "+460701234567",
                "Jane",
                "Doe"
        );
    }

    private Invitation createInvitation(long id) {
        return createInvitation(
                id,
                createEvent(10),
                createParticipant(id),
                InvitationStatus.PENDING
        );
    }

    private Invitation createInvitation(
            long id,
            Event event,
            Participant participant,
            InvitationStatus status) {

        return new Invitation(
                id,
                event,
                participant,
                status,
                LocalDateTime.now()
        );
    }

    private List<Invitation> createInvitationsForEachStatus() {
        return createInvitationsForEachStatus(createEvent(10));
    }

    private List<Invitation> createInvitationsForEachStatus(Event event) {
        return List.of(
                createInvitation(1L, event, createParticipant(1L),
                        InvitationStatus.PENDING),
                createInvitation(2L, event, createParticipant(2L),
                        InvitationStatus.ACCEPTED),
                createInvitation(3L, event, createParticipant(3L),
                        InvitationStatus.DECLINED)
        );
    }

    // --------------------------------------------------
    // FAKE REPOSITORY
    // --------------------------------------------------

    private static class FakeInvitationRepository
            implements InvitationRepository {

        private final List<Invitation> invitations = new ArrayList<>();

        @Override
        public Invitation save(Invitation invitation) {
            invitations.add(invitation);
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

            throw new IllegalArgumentException(
                    "Invitation does not exist."
            );
        }

        @Override
        public boolean deleteById(long id) {
            return invitations.removeIf(
                    invitation -> invitation.getId() == id
            );
        }
    }
}
