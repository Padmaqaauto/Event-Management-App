
package se.lexicon.eventmanagement.repository.jdbc;

import se.lexicon.eventmanagement.database.DatabaseConfig;
import se.lexicon.eventmanagement.database.DatabaseConnection;
import se.lexicon.eventmanagement.model.Event;
import se.lexicon.eventmanagement.repository.EventRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcEventRepository implements EventRepository {

    private static final String SELECT_COLUMNS = """
            id,
            title,
            description,
            event_date_time,
            location,
            capacity,
            created_at,
            updated_at
            """;

    private final DatabaseConfig databaseConfig;


    // ==========================================
    // Constructor
    // ==========================================

    public JdbcEventRepository(DatabaseConfig databaseConfig) {
        this.databaseConfig = databaseConfig;
    }


    // ==========================================
    // Database Connection
    // ==========================================

    private Connection getConnection() throws SQLException {

        return DatabaseConnection.getConnection(
                databaseConfig.getJdbcUrl(),
                databaseConfig.getUsername(),
                databaseConfig.getPassword()
        );
    }


    // ==========================================
    // CREATE - Save Event
    // ==========================================

    @Override
    public Event save(Event event) throws SQLException {

        if (event == null) {
            throw new IllegalArgumentException(
                    "Event cannot be null."
            );
        }

        String sql = """
                INSERT INTO public.events (
                    title,
                    description,
                    event_date_time,
                    location,
                    capacity
                )
                VALUES (?, ?, ?, ?, ?)
                RETURNING id, created_at, updated_at
                """;

        try (
                Connection connection = getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setString(1, event.getTitle());
            statement.setString(2, event.getDescription());

            statement.setTimestamp(
                    3,
                    Timestamp.valueOf(event.getEventDateTime())
            );

            statement.setString(4, event.getLocation());
            statement.setInt(5, event.getCapacity());

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    return new Event(
                            resultSet.getLong("id"),
                            event.getTitle(),
                            event.getDescription(),
                            event.getEventDateTime(),
                            event.getLocation(),
                            event.getCapacity(),
                            resultSet.getTimestamp("created_at")
                                    .toLocalDateTime(),
                            resultSet.getTimestamp("updated_at")
                                    .toLocalDateTime()
                    );
                }

                throw new SQLException(
                        "Event creation failed. No generated record returned."
                );
            }
        }
    }


    // ==========================================
    // READ - Retrieve All Events
    // ==========================================

    @Override
    public List<Event> findAll() throws SQLException {

        String sql = """
                SELECT %s
                FROM public.events
                ORDER BY id
                """.formatted(SELECT_COLUMNS);

        List<Event> events = new ArrayList<>();

        try (
                Connection connection = getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql);

                ResultSet resultSet = statement.executeQuery()
        ) {

            while (resultSet.next()) {

                events.add(mapEvent(resultSet));
            }
        }

        return events;
    }


    // ==========================================
    // READ - Retrieve Event By ID
    // ==========================================

    @Override
    public Optional<Event> findById(Long id) throws SQLException {

        validateId(id);

        String sql = """
                SELECT %s
                FROM public.events
                WHERE id = ?
                """.formatted(SELECT_COLUMNS);

        try (
                Connection connection = getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    return Optional.of(mapEvent(resultSet));
                }
            }
        }

        return Optional.empty();
    }


    // ==========================================
    // UPDATE - Update Existing Event
    // ==========================================

    @Override
    public boolean update(Event event) throws SQLException {

        if (event == null) {
            throw new IllegalArgumentException(
                    "Event cannot be null."
            );
        }

        validateId(event.getId());

        String sql = """
                UPDATE public.events
                SET
                    title = ?,
                    description = ?,
                    event_date_time = ?,
                    location = ?,
                    capacity = ?,
                    updated_at = CURRENT_TIMESTAMP
                WHERE id = ?
                """;

        try (
                Connection connection = getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setString(1, event.getTitle());
            statement.setString(2, event.getDescription());

            statement.setTimestamp(
                    3,
                    Timestamp.valueOf(event.getEventDateTime())
            );

            statement.setString(4, event.getLocation());
            statement.setInt(5, event.getCapacity());
            statement.setLong(6, event.getId());

            int rowsAffected = statement.executeUpdate();

            return rowsAffected > 0;
        }
    }


    // ==========================================
    // DELETE - Delete Event By ID
    // ==========================================

    @Override
    public boolean deleteById(Long id) throws SQLException {

        validateId(id);

        String sql = """
                DELETE FROM public.events
                WHERE id = ?
                """;

        try (
                Connection connection = getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setLong(1, id);

            int rowsAffected = statement.executeUpdate();

            return rowsAffected > 0;
        }
    }


    // ==========================================
    // Map ResultSet to Event Object
    // ==========================================

    private Event mapEvent(ResultSet resultSet) throws SQLException {

        return new Event(
                resultSet.getLong("id"),
                resultSet.getString("title"),
                resultSet.getString("description"),
                resultSet.getTimestamp("event_date_time")
                        .toLocalDateTime(),
                resultSet.getString("location"),
                resultSet.getInt("capacity"),
                resultSet.getTimestamp("created_at")
                        .toLocalDateTime(),
                resultSet.getTimestamp("updated_at")
                        .toLocalDateTime()
        );
    }


    // ==========================================
    // Validate Event ID
    // ==========================================

    private void validateId(Long id) {

        if (id == null || id <= 0) {

            throw new IllegalArgumentException(
                    "Event ID must be greater than zero."
            );
        }
    }
}
