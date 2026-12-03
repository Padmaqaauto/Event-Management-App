package se.lexicon.eventmanagement.ui.console;

import se.lexicon.eventmanagement.database.DatabaseConfig;
import se.lexicon.eventmanagement.database.DatabaseConnection;
import se.lexicon.eventmanagement.repository.jdbc.JdbcEventRepository;
import se.lexicon.eventmanagement.service.EventService;

public class ConsoleApplication {
    private final ConsoleMenuRunner consoleMenuRunner;

    public ConsoleApplication() {

        DatabaseConfig databaseConfig = new DatabaseConfig();

        DatabaseConnection databaseConnection = new DatabaseConnection(databaseConfig);

        JdbcEventRepository eventRepository = new JdbcEventRepository(databaseConnection);

        EventService eventService = new EventService(eventRepository);


        consoleMenuRunner = new ConsoleMenuRunner(eventService);
    }

    public void start() {
        consoleMenuRunner.run();
    }
}
