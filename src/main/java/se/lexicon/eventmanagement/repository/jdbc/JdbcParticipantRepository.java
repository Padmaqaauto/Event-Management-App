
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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcParticipantRepository implements ParticipantRepository {

    private final DatabaseConnection databaseConnection;

    // Constructor
    public JdbcParticipantRepository(DatabaseConnection databaseConnection) {

        if (databaseConnection == null) {
            throw new IllegalArgumentException(
                    "Database Connection cannot be null."
            );
        }

        this.databaseConnection = databaseConnection;
    }


    @Override
    public IndividualParticipant save(IndividualParticipant participant) {

        if (participant == null) {
            throw new IllegalArgumentException(
                    "Individual participant cannot be null."
            );
        }

        String sql = """
            INSERT INTO public.individual_participants
            (email, phone_number, first_name, last_name)
            VALUES (?, ?, ?, ?)
            RETURNING id
            """;

        try (
                Connection connection = databaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(1, participant.getEmail());
            statement.setString(2, participant.getPhoneNumber());
            statement.setString(3, participant.getFirstName());
            statement.setString(4, participant.getLastName());

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    long generatedId = resultSet.getLong("id");

                    return new IndividualParticipant(
                            generatedId,
                            participant.getEmail(),
                            participant.getPhoneNumber(),
                            participant.getFirstName(),
                            participant.getLastName()
                    );
                }
            }

            throw new SQLException("Individual participant could not be saved.");

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error while saving individual participant.", e
            );
        }
    }


    @Override
    public OrganizationParticipant save(OrganizationParticipant participant) {

        if (participant == null) {
            throw new IllegalArgumentException(
                    "Organization participant cannot be null."
            );
        }

        String sql = """
            INSERT INTO public.organization_participants
            (email, phone_number, organization_name, contact_person)
            VALUES (?, ?, ?, ?)
            RETURNING id
            """;

        try (
                Connection connection = databaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(1, participant.getEmail());
            statement.setString(2, participant.getPhoneNumber());
            statement.setString(3, participant.getOrganizationName());
            statement.setString(4, participant.getContactPerson());

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    long generatedId = resultSet.getLong("id");

                    return new OrganizationParticipant(
                            generatedId,
                            participant.getEmail(),
                            participant.getPhoneNumber(),
                            participant.getOrganizationName(),
                            participant.getContactPerson()
                    );
                }
            }

            throw new SQLException(
                    "Organization participant could not be saved."
            );

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error while saving organization participant.", e
            );
        }
    }


    @Override
    public Optional<IndividualParticipant> findIndividualById(long id) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Individual participant ID must be greater than zero."
            );
        }

        String sql = """
            SELECT id, email, phone_number, first_name, last_name
            FROM public.individual_participants
            WHERE id = ?
            """;

        try (
                Connection connection = databaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    IndividualParticipant participant =
                            new IndividualParticipant(
                                    resultSet.getLong("id"),
                                    resultSet.getString("email"),
                                    resultSet.getString("phone_number"),
                                    resultSet.getString("first_name"),
                                    resultSet.getString("last_name")
                            );

                    return Optional.of(participant);
                }

                return Optional.empty();
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error while retrieving individual participant.", e
            );
        }
    }

    @Override
    public Optional<OrganizationParticipant> findOrganizationById(long id) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Organization participant ID must be greater than zero."
            );
        }

        String sql = """
            SELECT id, email, phone_number, organization_name, contact_person
            FROM public.organization_participants
            WHERE id = ?
            """;

        try (
                Connection connection = databaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    OrganizationParticipant participant =
                            new OrganizationParticipant(
                                    resultSet.getLong("id"),
                                    resultSet.getString("email"),
                                    resultSet.getString("phone_number"),
                                    resultSet.getString("organization_name"),
                                    resultSet.getString("contact_person")
                            );

                    return Optional.of(participant);
                }

                return Optional.empty();
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error while retrieving organization participant.", e
            );
        }
    }

    @Override
    public List<Participant> findAll() {

        List<Participant> participants = new ArrayList<>();

        String individualSql = """
            SELECT id, email, phone_number, first_name, last_name
            FROM public.individual_participants
            ORDER BY id
            """;

        String organizationSql = """
            SELECT id, email, phone_number, organization_name, contact_person
            FROM public.organization_participants
            ORDER BY id
            """;

        try (Connection connection = databaseConnection.getConnection()) {

            // Retrieve individual participants
            try (
                    PreparedStatement statement =
                            connection.prepareStatement(individualSql);
                    ResultSet resultSet = statement.executeQuery()
            ) {

                while (resultSet.next()) {

                    IndividualParticipant participant =
                            new IndividualParticipant(
                                    resultSet.getLong("id"),
                                    resultSet.getString("email"),
                                    resultSet.getString("phone_number"),
                                    resultSet.getString("first_name"),
                                    resultSet.getString("last_name")
                            );

                    participants.add(participant);
                }
            }

            // Retrieve organization participants
            try (
                    PreparedStatement statement =
                            connection.prepareStatement(organizationSql);
                    ResultSet resultSet = statement.executeQuery()
            ) {

                while (resultSet.next()) {

                    OrganizationParticipant participant =
                            new OrganizationParticipant(
                                    resultSet.getLong("id"),
                                    resultSet.getString("email"),
                                    resultSet.getString("phone_number"),
                                    resultSet.getString("organization_name"),
                                    resultSet.getString("contact_person")
                            );

                    participants.add(participant);
                }
            }

            return participants;

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error while retrieving all participants.", e
            );
        }
    }


    @Override
    public IndividualParticipant update(IndividualParticipant participant) {

        if (participant == null) {
            throw new IllegalArgumentException(
                    "Individual participant cannot be null."
            );
        }

        if (participant.getId() <= 0) {
            throw new IllegalArgumentException(
                    "Individual participant ID must be greater than zero."
            );
        }

        String sql = """
            UPDATE public.individual_participants
            SET email = ?,
                phone_number = ?,
                first_name = ?,
                last_name = ?
            WHERE id = ?
            RETURNING id
            """;

        try (
                Connection connection = databaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(1, participant.getEmail());
            statement.setString(2, participant.getPhoneNumber());
            statement.setString(3, participant.getFirstName());
            statement.setString(4, participant.getLastName());
            statement.setLong(5, participant.getId());

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    return new IndividualParticipant(
                            resultSet.getLong("id"),
                            participant.getEmail(),
                            participant.getPhoneNumber(),
                            participant.getFirstName(),
                            participant.getLastName()
                    );
                }
            }

            throw new IllegalArgumentException(
                    "Individual participant with ID "
                            + participant.getId() + " was not found."
            );

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error while updating individual participant.", e
            );
        }
    }

    @Override
    public OrganizationParticipant update(OrganizationParticipant participant) {

        if (participant == null) {
            throw new IllegalArgumentException(
                    "Organization participant cannot be null."
            );
        }

        if (participant.getId() <= 0) {
            throw new IllegalArgumentException(
                    "Organization participant ID must be greater than zero."
            );
        }

        String sql = """
            UPDATE public.organization_participants
            SET email = ?,
                phone_number = ?,
                organization_name = ?,
                contact_person = ?
            WHERE id = ?
            RETURNING id
            """;

        try (
                Connection connection = databaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(1, participant.getEmail());
            statement.setString(2, participant.getPhoneNumber());
            statement.setString(3, participant.getOrganizationName());
            statement.setString(4, participant.getContactPerson());
            statement.setLong(5, participant.getId());

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    return new OrganizationParticipant(
                            resultSet.getLong("id"),
                            participant.getEmail(),
                            participant.getPhoneNumber(),
                            participant.getOrganizationName(),
                            participant.getContactPerson()
                    );
                }
            }

            throw new IllegalArgumentException(
                    "Organization participant with ID "
                            + participant.getId() + " was not found."
            );

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error while updating organization participant.", e
            );
        }
    }

    @Override
    public boolean deleteIndividualById(long id) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Individual participant ID must be greater than zero."
            );
        }

        String sql = """
            DELETE FROM public.individual_participants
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
                    "Error while deleting individual participant.", e
            );
        }
    }

    @Override
    public boolean deleteOrganizationById(long id) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Organization participant ID must be greater than zero."
            );
        }

        String sql = """
            DELETE FROM public.organization_participants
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
                    "Error while deleting organization participant.", e
            );
        }
    }


}
