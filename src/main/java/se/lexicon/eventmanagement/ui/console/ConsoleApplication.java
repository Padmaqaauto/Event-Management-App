package se.lexicon.eventmanagement.ui.console;

import se.lexicon.eventmanagement.database.DatabaseConfig;
import se.lexicon.eventmanagement.database.DatabaseConnection;
import se.lexicon.eventmanagement.repository.jdbc.JdbcEventRepository;
import se.lexicon.eventmanagement.repository.jdbc.JdbcInvitationRepository;
import se.lexicon.eventmanagement.repository.jdbc.JdbcOrganizerRepository;
import se.lexicon.eventmanagement.repository.jdbc.JdbcParticipantRepository;
import se.lexicon.eventmanagement.service.EventService;
import se.lexicon.eventmanagement.service.InvitationService;
import se.lexicon.eventmanagement.service.OrganizerService;
import se.lexicon.eventmanagement.service.ParticipantService;

public class ConsoleApplication {
    private final ConsoleMenuRunner consoleMenuRunner;

    public ConsoleApplication() {

        DatabaseConfig databaseConfig = new DatabaseConfig();

        DatabaseConnection databaseConnection = new DatabaseConnection(databaseConfig);

        // Integrate Event service

        JdbcEventRepository eventRepository = new JdbcEventRepository(databaseConnection);

        EventService eventService = new EventService(eventRepository);

        // Integrate Participant service

        JdbcParticipantRepository participantRepository = new JdbcParticipantRepository(databaseConnection);

        ParticipantService participantService = new ParticipantService(participantRepository);

        // Organizer service
        JdbcOrganizerRepository organizerRepository =
                new JdbcOrganizerRepository(databaseConnection);

        OrganizerService organizerService =
                new OrganizerService(organizerRepository);

        // Invitation service
        JdbcInvitationRepository invitationRepository =
                new JdbcInvitationRepository(
                        databaseConnection,
                        eventRepository,
                        participantRepository
                );

        InvitationService invitationService =
                new InvitationService(invitationRepository);

        // Console menu runner
        consoleMenuRunner = new ConsoleMenuRunner(
                eventService,
                participantService,
                invitationService,
                organizerService
        );
    }

    public void start() {
        consoleMenuRunner.run();
    }
}
