package se.lexicon.eventmanagement.repository.jdbc;

import se.lexicon.eventmanagement.database.DatabaseConnection;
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