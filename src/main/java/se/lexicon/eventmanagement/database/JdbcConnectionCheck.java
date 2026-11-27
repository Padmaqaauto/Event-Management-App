
package se.lexicon.eventmanagement.database;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class JdbcConnectionCheck {

    public static void main(String[] args) {

        // Load database configuration
        DatabaseConfig config = DatabaseConfig.load();

        // Establish connection and execute test query
        try (
                Connection connection = DatabaseConnection.getConnection(
                        config.getJdbcUrl(),
                        config.getUsername(),
                        config.getPassword()
                );

                Statement statement = connection.createStatement();

                ResultSet resultSet = statement.executeQuery("SELECT 1")
        ) {

            System.out.println("Database connection established successfully!");

            if (resultSet.next()) {

                int result = resultSet.getInt(1);

                System.out.println("Test Query: SELECT 1");
                System.out.println("Query Result: " + result);

                if (result == 1) {
                    System.out.println("JDBC connectivity verified successfully!");
                } else {
                    System.out.println("Unexpected query result.");
                }
            }

        } catch (SQLException e) {

            System.err.println("Database connectivity failed!");
            System.err.println("Error: " + e.getMessage());

            e.printStackTrace();
        }
    }
}
