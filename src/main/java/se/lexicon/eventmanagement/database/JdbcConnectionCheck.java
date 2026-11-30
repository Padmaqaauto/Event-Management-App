package se.lexicon.eventmanagement.database;

import java.sql.Connection;
import java.sql.SQLException;

public class JdbcConnectionCheck {

    private JdbcConnectionCheck() {

    }

    public static void main(String[] args){
        try {
            DatabaseConfig config = new DatabaseConfig();

            DatabaseConnection databaseConnection = new DatabaseConnection(config);

            try(Connection connection =
                        databaseConnection.getConnection()){
                            if(connection.isValid(5)){
                                IO.println(
                                        "Successfully connected to PostgreSQL database!"
                                );
                                IO.println(
                                        "Database  " + connection.getCatalog()
                                );
                            } else {
                                IO.println(
                                        "Database connection validation failed!"
                                );
                            }
            }
        } catch (SQLException | IllegalStateException exception) {
            IO.println(
                    "Database connection check failed!" + exception.getMessage()
            );
        }
    }
}
