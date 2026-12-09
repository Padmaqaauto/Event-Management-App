
package se.lexicon.eventmanagement.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class InvitationTest {

    private Event event;
    private IndividualParticipant participant;
    private LocalDateTime createdAt;

    @BeforeEach
    void setUp() {

        LocalDateTime now = LocalDateTime.now();

        Organizer organizer = new Organizer(
                1L,
                "Mather",
                "mather@example.com",
                now,
                now
        );

        event = new Event(
                "Java Workshop",
                "Java programming workshop",
                now.plusDays(2),
                now.plusDays(2).plusHours(2),
                "Malmö",
                25,
                organizer
        );

        participant = new IndividualParticipant(
                1L,
                "john@example.com",
                "+460701234567",
                "John",
                "Doe"
        );

        createdAt = LocalDateTime.now();
    }

    // Test 1: New invitation should have ID zero.
    @Test
    void constructorShouldSetIdToZeroForNewInvitation() {

        Invitation invitation = new Invitation(event, participant);

        assertEquals(0, invitation.getId());
    }

    // Test 2: New invitation should have PENDING status.
    @Test
    void constructorShouldSetPendingStatusForNewInvitation() {

        Invitation invitation = new Invitation(event, participant);

        assertEquals(InvitationStatus.PENDING, invitation.getStatus());
    }

    // Test 3: New invitation should automatically set creation timestamp.
    @Test
    void constructorShouldSetCreationTimestampForNewInvitation() {

        LocalDateTime beforeCreation = LocalDateTime.now();

        Invitation invitation = new Invitation(event, participant);

        LocalDateTime afterCreation = LocalDateTime.now();

        assertNotNull(invitation.getCreatedAt());
        assertFalse(invitation.getCreatedAt().isBefore(beforeCreation));
        assertFalse(invitation.getCreatedAt().isAfter(afterCreation));
    }

    // Test 4: New invitation should store the event and participant.
    @Test
    void constructorShouldSetEventAndParticipant() {

        Invitation invitation = new Invitation(event, participant);

        assertSame(event, invitation.getEvent());
        assertSame(participant, invitation.getParticipant());
    }

    // Test 5: Existing invitation constructor should store all values.
    @Test
    void existingInvitationConstructorShouldSetAllFields() {

        Invitation invitation = new Invitation(
                1L,
                event,
                participant,
                InvitationStatus.ACCEPTED,
                createdAt
        );

        assertEquals(1L, invitation.getId());
        assertSame(event, invitation.getEvent());
        assertSame(participant, invitation.getParticipant());
        assertEquals(InvitationStatus.ACCEPTED, invitation.getStatus());
        assertEquals(createdAt, invitation.getCreatedAt());
    }

    // Test 6: Existing invitation constructor should reject invalid ID.
    @Test
    void constructorShouldThrowExceptionWhenIdIsInvalid() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Invitation(
                        0L,
                        event,
                        participant,
                        InvitationStatus.PENDING,
                        createdAt
                )
        );
    }

    // Test 7: Constructor should reject null event.
    @Test
    void constructorShouldThrowExceptionWhenEventIsNull() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Invitation(null, participant)
        );
    }

    // Test 8: Constructor should reject null participant.
    @Test
    void constructorShouldThrowExceptionWhenParticipantIsNull() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Invitation(event, null)
        );
    }

    // Test 9: Existing invitation constructor should reject null event.
    @Test
    void existingInvitationConstructorShouldRejectNullEvent() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Invitation(
                        1L,
                        null,
                        participant,
                        InvitationStatus.PENDING,
                        createdAt
                )
        );
    }

    // Test 10: Existing invitation constructor should reject null participant.
    @Test
    void existingInvitationConstructorShouldRejectNullParticipant() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Invitation(
                        1L,
                        event,
                        null,
                        InvitationStatus.PENDING,
                        createdAt
                )
        );
    }

    // Test 11: Existing invitation constructor should reject null status.
    @Test
    void existingInvitationConstructorShouldRejectNullStatus() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Invitation(
                        1L,
                        event,
                        participant,
                        null,
                        createdAt
                )
        );
    }

    // Test 12: Existing invitation constructor should reject null creation timestamp.
    @Test
    void existingInvitationConstructorShouldRejectNullCreatedAt() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Invitation(
                        1L,
                        event,
                        participant,
                        InvitationStatus.PENDING,
                        null
                )
        );
    }

    // Test 13: Status should be updated to ACCEPTED.
    @Test
    void setStatusShouldUpdateStatusToAccepted() {

        Invitation invitation = new Invitation(event, participant);

        invitation.setStatus(InvitationStatus.ACCEPTED);

        assertEquals(InvitationStatus.ACCEPTED, invitation.getStatus());
    }

    // Test 14: Status should be updated to DECLINED.
    @Test
    void setStatusShouldUpdateStatusToDeclined() {

        Invitation invitation = new Invitation(event, participant);

        invitation.setStatus(InvitationStatus.DECLINED);

        assertEquals(InvitationStatus.DECLINED, invitation.getStatus());
    }

    // Test 15: Status should reject null.
    @Test
    void setStatusShouldThrowExceptionWhenStatusIsNull() {

        Invitation invitation = new Invitation(event, participant);

        assertThrows(
                IllegalArgumentException.class,
                () -> invitation.setStatus(null)
        );
    }
}
