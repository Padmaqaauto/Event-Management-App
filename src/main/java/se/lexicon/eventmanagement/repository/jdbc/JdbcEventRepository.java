package se.lexicon.eventmanagement.repository.jdbc;

import se.lexicon.eventmanagement.database.DatabaseConnection;
import se.lexicon.eventmanagement.exception.DuplicateEventException;
import se.lexicon.eventmanagement.exception.EventCapacityExceededException;
import se.lexicon.eventmanagement.model.Event;
import se.lexicon.eventmanagement.model.Organizer;
import se.lexicon.eventmanagement.repository.EventRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;


public class JdbcEventRepository implements EventRepository {

    private final DatabaseConnection databaseConnection;

    //constructor
    public JdbcEventRepository(DatabaseConnection databaseConnection) {
        if(databaseConnection == null) {
            throw new IllegalArgumentException("Database Connection cannot be null");
        }
        this.databaseConnection = databaseConnection;
    }

    @Override
    public Event save(Event event) {

        if(event == null) {
            throw new IllegalArgumentException("Event cannot be null");
        }

        String sql = """
                INSERT INTO public.event
                (title, description, start_time, end_time,
                 location, capacity, organizer_id)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                RETURNING id, created_at, updated_at
                """;

        try (
            Connection connection = databaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)){

            statement.setString(1,event.getTitle());
            statement.setString(2, event.getDescription());
            statement.setTimestamp(3, Timestamp.valueOf(event.getStartDateTime()));
            statement.setTimestamp(4,Timestamp.valueOf(event.getEndDateTime()));
            statement.setString(5,event.getLocation());
            statement.setInt(6,event.getCapacity());
            statement.setLong(7, event.getOrganizer().getId());

            try(ResultSet resultSet = statement.executeQuery()){
                if(resultSet.next()){
                    long generatedId = resultSet.getLong("id");

                    Timestamp createdAt = resultSet.getTimestamp("created_at");
                    Timestamp updatedAt = resultSet.getTimestamp("updated_at");

                    return new Event(
                            generatedId,
                            event.getTitle(),
                            event.getDescription(),
                            event.getStartDateTime(),
                            event.getEndDateTime(),
                            event.getLocation(),
                            event.getCapacity(),
                            event.getOrganizer(),
                            createdAt.toLocalDateTime(),
                            updatedAt.toLocalDateTime()
                    );
                }
            }
            throw new SQLException("Event could not be saved.");

        } catch (SQLException e){
            if ("23505".equals(e.getSQLState())) {
                throw new DuplicateEventException(
                        "Event already exists.", e
                );
            }
            throw new IllegalStateException(
                    "Error while saving event!", e);
        }
    }

    // Temporary placeholders: we will implement these operations next
    @Override
    public Optional<Event> findById(long id) {

        if(id <= 0) {
            throw new IllegalArgumentException("Event id must be greater than 0.");
        }

        String sql = """
                SELECT
                    e.id,
                    e.title,
                    e.description,
                    e.start_time,
                    e.end_time,
                    e.location,
                    e.capacity,
                    e.created_at,
                    e.updated_at,
                    o.id AS organizer_id,
                    o.name AS organizer_name,
                    o.email AS organizer_email,
                    o.created_at AS organizer_created_at,
                    o.updated_at AS organizer_updated_at
                FROM public.event e
                JOIN public.organizer o
                    ON e.organizer_id = o.id
                where e.id = ?
                """;

        try(
                Connection connection = databaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
                ) {
            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    Organizer organizer = new Organizer(
                            resultSet.getLong("organizer_id"),
                            resultSet.getString("organizer_name"),
                            resultSet.getString("organizer_email"),
                            resultSet.getTimestamp("organizer_created_at").toLocalDateTime(),
                            resultSet.getTimestamp("organizer_updated_at").toLocalDateTime()
                    );

                    Event event = new Event(
                            resultSet.getLong("id"),
                            resultSet.getString("title"),
                            resultSet.getString("description"),
                            resultSet.getTimestamp("start_time").toLocalDateTime(),
                            resultSet.getTimestamp("end_time").toLocalDateTime(),
                            resultSet.getString("location"),
                            resultSet.getInt("capacity"),
                            organizer,
                            resultSet.getTimestamp("created_at").toLocalDateTime(),
                            resultSet.getTimestamp("updated_at").toLocalDateTime()
                    );

                    return Optional.of(event);
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Error while retrieving event.", e);
        }
    }


    @Override
    public List<Event> findAll() {

        String sql = """
            SELECT
                e.id,
                e.title,
                e.description,
                e.start_time,
                e.end_time,
                e.location,
                e.capacity,
                e.created_at,
                e.updated_at,
                o.id AS organizer_id,
                o.name AS organizer_name,
                o.email AS organizer_email,
                o.created_at AS organizer_created_at,
                o.updated_at AS organizer_updated_at
            FROM public.event e
            JOIN public.organizer o
                ON e.organizer_id = o.id
            ORDER BY e.id
            """;

        List<Event> events = new java.util.ArrayList<>();

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {

                Organizer organizer = new Organizer(
                        resultSet.getLong("organizer_id"),
                        resultSet.getString("organizer_name"),
                        resultSet.getString("organizer_email"),
                        resultSet.getTimestamp("organizer_created_at").toLocalDateTime(),
                        resultSet.getTimestamp("organizer_updated_at").toLocalDateTime()
                );

                Event event = new Event(
                        resultSet.getLong("id"),
                        resultSet.getString("title"),
                        resultSet.getString("description"),
                        resultSet.getTimestamp("start_time").toLocalDateTime(),
                        resultSet.getTimestamp("end_time").toLocalDateTime(),
                        resultSet.getString("location"),
                        resultSet.getInt("capacity"),
                        organizer,
                        resultSet.getTimestamp("created_at").toLocalDateTime(),
                        resultSet.getTimestamp("updated_at").toLocalDateTime()
                );

                events.add(event);
            }

            return events;

        } catch (SQLException e) {
            throw new IllegalStateException("Error while retrieving all events.", e);
        }
    }


    @Override
    public Event update(Event event) {

        if(event == null) {
            throw new IllegalArgumentException("Event cannot be nulll.");
        }

        if(event.getId() <= 0){
            throw new IllegalArgumentException("EventId must be greater than zero.");
        }

        String lockEventSql = """
                SELECT capacity
                FROM public.event
                WHERE id = ?
                FOR UPDATE
                """;
        String countAcceptedSql = """
                SELECT COUNT(*)
                FROM public.invitations
                WHERE event_id = ?
                AND status = 'ACCEPTED'
                """;
        String sql = """
                UPDATE public.event
                            SET title = ?,
                                description = ?,
                                start_time = ?,
                                end_time = ?,
                                location = ?,
                                capacity = ?,
                                organizer_id = ?,
                                updated_at = CURRENT_TIMESTAMP
                            WHERE id = ?
                            RETURNING id, created_at, updated_at
                """;
        try (Connection connection = databaseConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                try (PreparedStatement statement =
                             connection.prepareStatement(lockEventSql)) {
                    statement.setLong(1, event.getId());
                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (!resultSet.next()) {
                            throw new IllegalArgumentException(
                                    "Event with ID " + event.getId()
                                            + " was not found."
                            );
                        }
                    }
                }

                long acceptedCount;
                try (PreparedStatement statement =
                             connection.prepareStatement(countAcceptedSql)) {
                    statement.setLong(1, event.getId());
                    try (ResultSet resultSet = statement.executeQuery()) {
                        resultSet.next();
                        acceptedCount = resultSet.getLong(1);
                    }
                }

                if (event.getCapacity() < acceptedCount) {
                    throw new EventCapacityExceededException(
                            "Event capacity cannot be reduced below its "
                                    + acceptedCount + " accepted participants."
                    );
                }

                Event updatedEvent;
                try (PreparedStatement statement =
                             connection.prepareStatement(sql)) {
                    statement.setString(1, event.getTitle());
                    statement.setString(2, event.getDescription());
                    statement.setTimestamp(
                            3, Timestamp.valueOf(event.getStartDateTime())
                    );
                    statement.setTimestamp(
                            4, Timestamp.valueOf(event.getEndDateTime())
                    );
                    statement.setString(5, event.getLocation());
                    statement.setInt(6, event.getCapacity());
                    statement.setLong(7, event.getOrganizer().getId());
                    statement.setLong(8, event.getId());

                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (!resultSet.next()) {
                            throw new IllegalArgumentException(
                                    "Event with ID " + event.getId()
                                            + " was not found."
                            );
                        }
                        updatedEvent = new Event(
                                resultSet.getLong("id"),
                                event.getTitle(),
                                event.getDescription(),
                                event.getStartDateTime(),
                                event.getEndDateTime(),
                                event.getLocation(),
                                event.getCapacity(),
                                event.getOrganizer(),
                                resultSet.getTimestamp("created_at")
                                        .toLocalDateTime(),
                                resultSet.getTimestamp("updated_at")
                                        .toLocalDateTime()
                        );
                    }
                }

                connection.commit();
                return updatedEvent;
            } catch (SQLException | RuntimeException exception) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    exception.addSuppressed(rollbackException);
                }
                throw exception;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error while updating event.", e);
        }
    }

    @Override
    public boolean deleteById(long id) {

        // validate event Id
        if(id <= 0) {
            throw new IllegalArgumentException("EventId must be greater than zero.");
        }

        String sql = """
                DELETE FROM public.event
                where id = ?
                """;

        try(Connection connection = databaseConnection.getConnection();
        PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);

            int rowsDeleted = statement.executeUpdate();

            return rowsDeleted > 0;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Error while deleting event.", e
            );
        }
    }
}
