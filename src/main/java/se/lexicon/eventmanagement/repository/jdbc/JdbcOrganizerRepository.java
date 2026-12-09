package se.lexicon.eventmanagement.repository.jdbc;

import se.lexicon.eventmanagement.database.DatabaseConnection;
import se.lexicon.eventmanagement.exception.DuplicateOrganizerException;
import se.lexicon.eventmanagement.model.Organizer;
import se.lexicon.eventmanagement.repository.OrganizerRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcOrganizerRepository implements OrganizerRepository {

    private final DatabaseConnection databaseConnection;

    public JdbcOrganizerRepository(DatabaseConnection databaseConnection) {

        if (databaseConnection == null) {
            throw new IllegalArgumentException(
                    "Database connection cannot be null."
            );
        }

        this.databaseConnection = databaseConnection;
    }

    // Save a new organizer
    @Override
    public Organizer save(Organizer organizer) {

        if (organizer == null) {
            throw new IllegalArgumentException(
                    "Organizer cannot be null."
            );
        }

        String sql = """
                INSERT INTO public.organizer (name, email)
                VALUES (?, ?)
                RETURNING id, created_at, updated_at
                """;

        try (
                Connection connection = databaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setString(1, organizer.getName());
            statement.setString(2, organizer.getEmail());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return new Organizer(
                            resultSet.getLong("id"),
                            organizer.getName(),
                            organizer.getEmail(),
                            resultSet.getTimestamp("created_at").toLocalDateTime(),
                            resultSet.getTimestamp("updated_at").toLocalDateTime()
                    );
                }
            }

            throw new SQLException("Organizer could not be saved.");
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new DuplicateOrganizerException(
                        "Organizer email already exists.", e
                );
            }
            throw new IllegalStateException(
                    "Error while saving organizer.", e
            );
        }
    }

    // Find an organizer using its ID
    @Override
    public Optional<Organizer> findById(long id) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Organizer ID must be greater than zero."
            );
        }

        String sql = """
                SELECT id, name, email, created_at, updated_at
                FROM public.organizer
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

                return Optional.empty();
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error while retrieving organizer.", e
            );
        }
    }

    @Override
    public boolean existsByEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required.");
        }

        String sql = """
                SELECT EXISTS (
                    SELECT 1
                    FROM public.organizer
                    WHERE LOWER(email) = LOWER(?)
                )
                """;

        try (
                Connection connection = databaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setString(1, email.strip());
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getBoolean(1);
            }
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to check organizer email.", e
            );
        }
    }

    // Retrieve all organizers
    @Override
    public List<Organizer> findAll() {

        List<Organizer> organizers = new ArrayList<>();

        String sql = """
                SELECT id, name, email, created_at, updated_at
                FROM public.organizer
                ORDER BY id
                """;

        try (
                Connection connection = databaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()
        ) {

            while (resultSet.next()) {
                organizers.add(mapRow(resultSet));
            }

            return organizers;

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error while retrieving all organizers.", e
            );
        }
    }

    // Convert a database row into an Organizer object
    private Organizer mapRow(ResultSet resultSet) throws SQLException {

        return new Organizer(
                resultSet.getLong("id"),
                resultSet.getString("name"),
                resultSet.getString("email"),
                resultSet.getTimestamp("created_at").toLocalDateTime(),
                resultSet.getTimestamp("updated_at").toLocalDateTime()
        );
    }
}