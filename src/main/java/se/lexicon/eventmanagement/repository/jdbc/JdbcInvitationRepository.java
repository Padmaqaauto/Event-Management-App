
package se.lexicon.eventmanagement.repository.jdbc;

import se.lexicon.eventmanagement.database.DatabaseConnection;
import se.lexicon.eventmanagement.exception.DuplicateInvitationException;
import se.lexicon.eventmanagement.exception.EventCapacityExceededException;
import se.lexicon.eventmanagement.model.Event;
import se.lexicon.eventmanagement.model.Invitation;
import se.lexicon.eventmanagement.model.InvitationStatus;
import se.lexicon.eventmanagement.model.Participant;
import se.lexicon.eventmanagement.repository.EventRepository;
import se.lexicon.eventmanagement.repository.InvitationRepository;
import se.lexicon.eventmanagement.repository.ParticipantRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcInvitationRepository implements InvitationRepository {

    private final DatabaseConnection databaseConnection;
    private final EventRepository eventRepository;
    private final ParticipantRepository participantRepository;

    // Constructor
    public JdbcInvitationRepository(
            DatabaseConnection databaseConnection,
            EventRepository eventRepository,
            ParticipantRepository participantRepository) {

        if (databaseConnection == null) {
            throw new IllegalArgumentException(
                    "Database connection cannot be null."
            );
        }

        if (eventRepository == null) {
            throw new IllegalArgumentException(
                    "Event repository cannot be null."
            );
        }

        if (participantRepository == null) {
            throw new IllegalArgumentException(
                    "Participant repository cannot be null."
            );
        }

        this.databaseConnection = databaseConnection;
        this.eventRepository = eventRepository;
        this.participantRepository = participantRepository;
    }

    // Save a new invitation
    @Override
    public Invitation save(Invitation invitation) {

        if (invitation == null) {
            throw new IllegalArgumentException(
                    "Invitation cannot be null."
            );
        }

        String sql = """
                INSERT INTO public.invitations
                (event_id, participant_id, status)
                VALUES (?, ?, ?)
                RETURNING id, status, created_at
                """;

        try (
                Connection connection = databaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setLong(1, invitation.getEvent().getId());
            statement.setLong(2, invitation.getParticipant().getId());
            statement.setString(3, invitation.getStatus().name());

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    return new Invitation(
                            resultSet.getLong("id"),
                            invitation.getEvent(),
                            invitation.getParticipant(),
                            InvitationStatus.valueOf(
                                    resultSet.getString("status")
                            ),
                            resultSet.getTimestamp("created_at")
                                    .toLocalDateTime()
                    );
                }
            }

            throw new IllegalStateException(
                    "Invitation could not be saved."
            );

        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new DuplicateInvitationException(
                        "This participant has already been invited to this event.",
                        e
                );
            }
            throw new IllegalStateException(
                    "Error while saving invitation.", e
            );
        }
    }

    // Find an invitation by ID
    @Override
    public Optional<Invitation> findById(long id) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Invitation ID must be greater than zero."
            );
        }

        String sql = """
                SELECT id, event_id, participant_id, status, created_at
                FROM public.invitations
                WHERE id = ?
                """;

        try (
                Connection connection = databaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(mapRow(resultSet));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Error while finding invitation.", e
            );
        }
    }

    // Find all invitations
    @Override
    public List<Invitation> findAll() {

        String sql = """
                SELECT id, event_id, participant_id, status, created_at
                FROM public.invitations
                ORDER BY id
                """;

        List<Invitation> invitations = new ArrayList<>();

        try (
                Connection connection = databaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()
        ) {

            while (resultSet.next()) {
                invitations.add(mapRow(resultSet));
            }

            return invitations;

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Error while retrieving invitations.", e
            );
        }
    }

    // Find invitations belonging to an event
    @Override
    public List<Invitation> findByEventId(long eventId) {

        if (eventId <= 0) {
            throw new IllegalArgumentException(
                    "Event ID must be greater than zero."
            );
        }

        String sql = """
                SELECT id, event_id, participant_id, status, created_at
                FROM public.invitations
                WHERE event_id = ?
                ORDER BY id
                """;

        List<Invitation> invitations = new ArrayList<>();

        try (
                Connection connection = databaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setLong(1, eventId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    invitations.add(mapRow(resultSet));
                }
            }

            return invitations;

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Error while finding invitations by event ID.", e
            );
        }
    }

    // Find invitations belonging to a participant
    @Override
    public List<Invitation> findByParticipantId(long participantId) {

        if (participantId <= 0) {
            throw new IllegalArgumentException(
                    "Participant ID must be greater than zero."
            );
        }

        String sql = """
                SELECT id, event_id, participant_id, status, created_at
                FROM public.invitations
                WHERE participant_id = ?
                ORDER BY id
                """;

        List<Invitation> invitations = new ArrayList<>();

        try (
                Connection connection = databaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setLong(1, participantId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    invitations.add(mapRow(resultSet));
                }
            }

            return invitations;

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Error while finding invitations by participant ID.", e
            );
        }
    }

    // Update an invitation's status

    // Update an invitation's status using a database transaction
    @Override
    public Invitation update(Invitation invitation) {

        if (invitation == null) {
            throw new IllegalArgumentException(
                    "Invitation cannot be null."
            );
        }

        if (invitation.getId() <= 0) {
            throw new IllegalArgumentException(
                    "Invitation ID must be greater than zero."
            );
        }

        if (invitation.getStatus() == null) {
            throw new IllegalArgumentException(
                    "Invitation status cannot be null."
            );
        }

        long invitationId = invitation.getId();
        InvitationStatus newStatus = invitation.getStatus();

        String findEventIdSql = """
                SELECT event_id
                FROM public.invitations
                WHERE id = ?
                """;

        String lockEventSql = """
                SELECT capacity
                FROM public.event
                WHERE id = ?
                FOR UPDATE
                """;

        String findCurrentStatusSql = """
                SELECT status
                FROM public.invitations
                WHERE id = ?
                FOR UPDATE
                """;

        String countAcceptedSql = """
                SELECT COUNT(*)
                FROM public.invitations
                WHERE event_id = ?
                AND status = 'ACCEPTED'
                """;

        String updateSql = """
                UPDATE public.invitations
                SET status = ?
                WHERE id = ?
                """;

        try (Connection connection =
                     databaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                long eventId;

                // Step 1: Find the event belonging to this invitation.
                try (PreparedStatement statement =
                             connection.prepareStatement(findEventIdSql)) {

                    statement.setLong(1, invitationId);

                    try (ResultSet resultSet = statement.executeQuery()) {

                        if (!resultSet.next()) {
                            throw new IllegalArgumentException(
                                    "Invitation with ID " + invitationId
                                            + " was not found."
                            );
                        }

                        eventId = resultSet.getLong("event_id");
                    }
                }

                int capacity;

                // Step 2: Lock the event row.
                try (PreparedStatement statement =
                             connection.prepareStatement(lockEventSql)) {

                    statement.setLong(1, eventId);

                    try (ResultSet resultSet = statement.executeQuery()) {

                        if (!resultSet.next()) {
                            throw new IllegalStateException(
                                    "Event with ID " + eventId
                                            + " was not found."
                            );
                        }

                        capacity = resultSet.getInt("capacity");
                    }
                }

                InvitationStatus currentStatus;

                // Step 3: Read and lock the invitation row.
                try (PreparedStatement statement =
                             connection.prepareStatement(findCurrentStatusSql)) {

                    statement.setLong(1, invitationId);

                    try (ResultSet resultSet = statement.executeQuery()) {

                        if (!resultSet.next()) {
                            throw new IllegalArgumentException(
                                    "Invitation with ID " + invitationId
                                            + " was not found."
                            );
                        }

                        currentStatus = InvitationStatus.valueOf(
                                resultSet.getString("status")
                        );
                    }
                }

                // Step 4: Check capacity when accepting an invitation.
                if (newStatus == InvitationStatus.ACCEPTED
                        && currentStatus != InvitationStatus.ACCEPTED) {

                    long acceptedCount;

                    try (PreparedStatement statement =
                                 connection.prepareStatement(countAcceptedSql)) {

                        statement.setLong(1, eventId);

                        try (ResultSet resultSet = statement.executeQuery()) {

                            resultSet.next();
                            acceptedCount = resultSet.getLong(1);
                        }
                    }

                    if (acceptedCount >= capacity) {
                        throw new EventCapacityExceededException(
                                "Event capacity has been reached. "
                                        + "This invitation cannot be accepted."
                        );
                    }
                }

                // Step 5: Update the invitation status.
                try (PreparedStatement statement =
                             connection.prepareStatement(updateSql)) {

                    statement.setString(1, newStatus.name());
                    statement.setLong(2, invitationId);

                    int rowsUpdated = statement.executeUpdate();

                    if (rowsUpdated == 0) {
                        throw new IllegalArgumentException(
                                "Invitation with ID " + invitationId
                                        + " was not found."
                        );
                    }
                }

                // Step 6: Commit the transaction.
                connection.commit();

            } catch (SQLException | RuntimeException exception) {

                // Roll back if any operation fails.
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    exception.addSuppressed(rollbackException);
                }

                throw exception;
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Error while updating invitation.", e
            );
        }

        // Retrieve the updated invitation after committing.
        return findById(invitationId)
                .orElseThrow(() -> new IllegalStateException(
                        "Updated invitation could not be retrieved."
                ));
    }


    // Delete an invitation by ID
    @Override
    public boolean deleteById(long id) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Invitation ID must be greater than zero."
            );
        }

        String sql = """
                DELETE FROM public.invitations
                WHERE id = ?
                """;

        try (
                Connection connection = databaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setLong(1, id);

            int rowsDeleted = statement.executeUpdate();

            return rowsDeleted > 0;

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Error while deleting invitation.", e
            );
        }
    }

    // Convert a database row into an Invitation object
    private Invitation mapRow(ResultSet resultSet) throws SQLException {

        long eventId = resultSet.getLong("event_id");
        long participantId = resultSet.getLong("participant_id");

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalStateException(
                        "Event with ID " + eventId + " was not found."
                ));

        Participant participant = participantRepository
                .findById(participantId)
                .orElseThrow(() -> new IllegalStateException(
                        "Participant with ID " + participantId
                                + " was not found."
                ));

        Timestamp createdAt = resultSet.getTimestamp("created_at");

        return new Invitation(
                resultSet.getLong("id"),
                event,
                participant,
                InvitationStatus.valueOf(
                        resultSet.getString("status")
                ),
                createdAt.toLocalDateTime()
        );
    }
}
