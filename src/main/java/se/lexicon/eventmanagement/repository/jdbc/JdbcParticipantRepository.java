
package se.lexicon.eventmanagement.repository.jdbc;

import se.lexicon.eventmanagement.database.DatabaseConnection;
import se.lexicon.eventmanagement.model.IndividualParticipant;
import se.lexicon.eventmanagement.model.OrganizationParticipant;
import se.lexicon.eventmanagement.model.Participant;
import se.lexicon.eventmanagement.repository.ParticipantRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcParticipantRepository implements ParticipantRepository {

    private final DatabaseConnection databaseConnection;

    public JdbcParticipantRepository(DatabaseConnection databaseConnection) {

        if (databaseConnection == null) {
            throw new IllegalArgumentException(
                    "Database connection cannot be null."
            );
        }

        this.databaseConnection = databaseConnection;
    }

    // Save an individual or organization participant
    @Override
    public Participant save(Participant participant) {

        if (participant == null) {
            throw new IllegalArgumentException(
                    "Participant cannot be null."
            );
        }

        String sql = """
                INSERT INTO public.participants
                (participant_type, email, phone_number,
                 first_name, last_name, organization_name, contact_person)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                RETURNING id
                """;

        try (
                Connection connection = databaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            setParticipantFields(statement, participant, 1);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return createParticipant(
                            resultSet.getLong("id"),
                            participant
                    );
                }
            }

            throw new SQLException("Participant could not be saved.");

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error while saving participant.", e
            );
        }
    }

    // Find a participant using its ID
    @Override
    public Optional<Participant> findById(long id) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Participant ID must be greater than zero."
            );
        }

        String sql = """
                SELECT id, participant_type, email, phone_number,
                       first_name, last_name, organization_name, contact_person
                FROM public.participants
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
                    "Error while retrieving participant.", e
            );
        }
    }

    // Retrieve all participants
    @Override
    public List<Participant> findAll() {

        List<Participant> participants = new ArrayList<>();

        String sql = """
                SELECT id, participant_type, email, phone_number,
                       first_name, last_name, organization_name, contact_person
                FROM public.participants
                ORDER BY id
                """;

        try (
                Connection connection = databaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()
        ) {

            while (resultSet.next()) {
                participants.add(mapRow(resultSet));
            }

            return participants;

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error while retrieving all participants.", e
            );
        }
    }

    // Update an existing participant
    @Override
    public Participant update(Participant participant) {

        if (participant == null) {
            throw new IllegalArgumentException(
                    "Participant cannot be null."
            );
        }

        if (participant.getId() <= 0) {
            throw new IllegalArgumentException(
                    "Participant ID must be greater than zero."
            );
        }

        String sql = """
                UPDATE public.participants
                SET participant_type = ?,
                    email = ?,
                    phone_number = ?,
                    first_name = ?,
                    last_name = ?,
                    organization_name = ?,
                    contact_person = ?
                WHERE id = ?
                RETURNING id
                """;

        try (
                Connection connection = databaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            setParticipantFields(statement, participant, 1);
            statement.setLong(8, participant.getId());

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return createParticipant(
                            resultSet.getLong("id"),
                            participant
                    );
                }
            }

            throw new IllegalArgumentException(
                    "Participant with ID " + participant.getId()
                            + " was not found."
            );

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error while updating participant.", e
            );
        }
    }

    // Delete a participant using its ID
    @Override
    public boolean deleteById(long id) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Participant ID must be greater than zero."
            );
        }

        String sql = """
                DELETE FROM public.participants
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
                    "Error while deleting participant.", e
            );
        }
    }

    // Set the common and type-specific participant fields
    private void setParticipantFields(
            PreparedStatement statement,
            Participant participant,
            int startIndex) throws SQLException {

        if (participant instanceof IndividualParticipant individual) {

            statement.setString(startIndex, "INDIVIDUAL");
            statement.setString(startIndex + 1, individual.getEmail());
            statement.setString(startIndex + 2, individual.getPhoneNumber());
            statement.setString(startIndex + 3, individual.getFirstName());
            statement.setString(startIndex + 4, individual.getLastName());
            statement.setNull(startIndex + 5, Types.VARCHAR);
            statement.setNull(startIndex + 6, Types.VARCHAR);

        } else if (participant instanceof OrganizationParticipant organization) {

            statement.setString(startIndex, "ORGANIZATION");
            statement.setString(startIndex + 1, organization.getEmail());
            statement.setString(startIndex + 2, organization.getPhoneNumber());
            statement.setNull(startIndex + 3, Types.VARCHAR);
            statement.setNull(startIndex + 4, Types.VARCHAR);
            statement.setString(startIndex + 5, organization.getOrganizationName());
            statement.setString(startIndex + 6, organization.getContactPerson());

        } else {

            throw new IllegalArgumentException(
                    "Unsupported participant type."
            );
        }
    }

    // Reconstruct the correct participant subclass after saving
    private Participant createParticipant(long id, Participant participant) {

        if (participant instanceof IndividualParticipant individual) {

            return new IndividualParticipant(
                    id,
                    individual.getEmail(),
                    individual.getPhoneNumber(),
                    individual.getFirstName(),
                    individual.getLastName()
            );

        } else if (participant instanceof OrganizationParticipant organization) {

            return new OrganizationParticipant(
                    id,
                    organization.getEmail(),
                    organization.getPhoneNumber(),
                    organization.getOrganizationName(),
                    organization.getContactPerson()
            );
        }

        throw new IllegalArgumentException(
                "Unsupported participant type."
        );
    }

    // Convert a database row into the correct participant subclass
    private Participant mapRow(ResultSet resultSet) throws SQLException {

        long id = resultSet.getLong("id");
        String participantType = resultSet.getString("participant_type");
        String email = resultSet.getString("email");
        String phoneNumber = resultSet.getString("phone_number");

        if ("INDIVIDUAL".equals(participantType)) {

            return new IndividualParticipant(
                    id,
                    email,
                    phoneNumber,
                    resultSet.getString("first_name"),
                    resultSet.getString("last_name")
            );

        } else if ("ORGANIZATION".equals(participantType)) {

            return new OrganizationParticipant(
                    id,
                    email,
                    phoneNumber,
                    resultSet.getString("organization_name"),
                    resultSet.getString("contact_person")
            );
        }

        throw new SQLException(
                "Unknown participant type: " + participantType
        );
    }
}
