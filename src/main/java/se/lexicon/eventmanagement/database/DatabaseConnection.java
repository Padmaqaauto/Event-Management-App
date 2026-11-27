package se.lexicon.eventmanagement.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private DatabaseConnection() {
        // Prevent object creation
    }

    public static Connection getConnection(
            String jdbcUrl,
            String userName,
            String password
    ) throws SQLException {

        return DriverManager.getConnection(
                jdbcUrl,
                userName,
                password
        );
    }
}