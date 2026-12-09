package se.lexicon.eventmanagement.ui.console;

import se.lexicon.eventmanagement.exception.DuplicateEventException;
import se.lexicon.eventmanagement.exception.DuplicateInvitationException;
import se.lexicon.eventmanagement.exception.DuplicateOrganizerException;
import se.lexicon.eventmanagement.exception.DuplicateParticipantException;
import se.lexicon.eventmanagement.exception.EventCapacityExceededException;
import se.lexicon.eventmanagement.model.*;
import se.lexicon.eventmanagement.service.EventService;
import se.lexicon.eventmanagement.service.InvitationService;
import se.lexicon.eventmanagement.service.OrganizerService;
import se.lexicon.eventmanagement.service.ParticipantService;
import se.lexicon.eventmanagement.validation.EmailAddressValidator;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.List;
import java.util.Optional;

public class ConsoleMenuRunner {
    private static final System.Logger LOGGER =
            System.getLogger(ConsoleMenuRunner.class.getName());

    private final ConsoleMenu menu;
    private final EventService eventService;
    private final ParticipantService participantService;
    private final InvitationService invitationService;
    private final OrganizerService organizerService;

    public ConsoleMenuRunner(EventService eventService,  ParticipantService participantService,  InvitationService invitationService, OrganizerService organizerService) {
        if (eventService == null) {
            throw new IllegalArgumentException(
                    "Event service cannot be null."
            );
        }

        if (participantService == null) {
            throw new IllegalArgumentException(
                    "Participant service cannot be null."
            );
        }

        if (invitationService == null) {
            throw new IllegalArgumentException(
                    "InvitationService cannot be null."
            );
        }

        if(organizerService == null) {
            throw new IllegalArgumentException(
                    "OrganizerService cannot be null."
            );
        }

        this.menu = new ConsoleMenu();
        this.eventService = eventService;
        this.participantService = participantService;
        this.invitationService = invitationService;
        this.organizerService = organizerService;
    }

    public void run(){

        boolean running = true;

        while(running){
            menu.display();
            String choice = menu.readChoice();

            try {
                switch (choice) {
                    case "1" -> registerParticipant();

                    case "2" -> createEvent();

                    case "3" -> updateEvent();

                    case "4" -> deleteEvent();

                    case "5" -> createInvitation();

                    case "6" -> updateInvitationStatus();

                    case "7" -> displayUpcomingEvents();

                    case "8" -> displayParticipantsForEvent();

                    case "9" -> displayEventsForParticipant();

                    case "10" -> displayAttendanceList();

                    case "11" -> displayAllParticipants();

                    case "12" -> registerOrganizer();

                    case "0" -> {
                        IO.println("Thank you for using Event Management System.");
                        IO.println("Goodbye!");
                        running = false;
                    }

                    default -> IO.println(
                            "Invalid menu choice. Please select an option from 0 to 12."
                    );
                }

            } catch (IllegalArgumentException | IllegalStateException e) {
                reportFailure("Operation failed: ", e);
                IO.println("Please try again.");
            }
        }
    }

    private void reportFailure(String message, RuntimeException exception) {
        IO.println(message + exception.getMessage());
        if (exception.getCause() != null) {
            LOGGER.log(System.Logger.Level.ERROR, message, exception);
        }
    }


    private void registerOrganizer() {

        IO.println();
        IO.println("========== Register Organizer ==========");

        try {
            String name = readRequiredInput(
                    "Enter organizer name:",
                    "Organizer name",
                    150
            );
            String email = readValidEmail(
                    "Enter organizer email:",
                    "Organizer email"
            );
            organizerService.ensureEmailIsAvailable(email);

            Organizer organizer = organizerService.registerOrganizer(
                    new Organizer(name, email)
            );

            IO.println("Organizer registered successfully!");
            IO.println("Organizer ID: " + organizer.getId());
            IO.println("Name: " + organizer.getName());
            IO.println("Email: " + organizer.getEmail());
        } catch (DuplicateOrganizerException e) {
            reportFailure("Organizer registration failed: ", e);
        } catch (IllegalArgumentException | IllegalStateException e) {
            reportFailure("Organizer registration failed: ", e);
        }
    }


    // --------------------------------------------------
    // PARTICIPANT REGISTRATION
    // --------------------------------------------------

    private void registerParticipant() {

        IO.println();
        IO.println("========== Register Participant ==========");
        IO.println("1. Individual Participant");
        IO.println("2. Organization Participant");

        try {
            String type = menu.readInput("Select participant type:")
                    .strip()
                    .toUpperCase(Locale.ROOT);

            Participant participant;

            if ("1".equals(type) || "INDIVIDUAL".equals(type)) {

                String firstName = readRequiredInput(
                        "Enter first name:",
                        "First name",
                        100
                );
                String lastName = readRequiredInput(
                        "Enter last name:",
                        "Last name",
                        100
                );
                String email = readValidEmail("Enter email:", "Email");
                participantService.ensureEmailIsAvailable(email);
                String phoneNumber = readRequiredInput(
                        "Enter phone number (10 digits, excluding default country code +46):",
                        "Phone number",
                        40
                );
                participantService.ensurePhoneNumberIsAvailable(phoneNumber);

                participant = new IndividualParticipant(
                        email,
                        phoneNumber,
                        firstName,
                        lastName
                );

            } else if ("2".equals(type) || "ORGANIZATION".equals(type)) {

                String organizationName = readRequiredInput(
                        "Enter organization name:",
                        "Organization name",
                        150
                );
                String contactPerson = readRequiredInput(
                        "Enter contact person:",
                        "Contact person",
                        150
                );
                String email = readValidEmail("Enter email:", "Email");
                participantService.ensureEmailIsAvailable(email);
                String phoneNumber = readRequiredInput(
                        "Enter phone number (10 digits, excluding default country code +46):",
                        "Phone number",
                        40
                );
                participantService.ensurePhoneNumberIsAvailable(phoneNumber);

                participant = new OrganizationParticipant(
                        email,
                        phoneNumber,
                        organizationName,
                        contactPerson
                );

            } else {

                IO.println(
                        "Invalid participant type. Enter 1 or INDIVIDUAL, or 2 or ORGANIZATION."
                );
                return;
            }

            Participant savedParticipant =
                    participantService.registerParticipant(participant);

            IO.println();
            IO.println("Participant registered successfully!");
            IO.println("Participant ID: " + savedParticipant.getId());
            IO.println("Name: " + savedParticipant.getParticipantName());
            IO.println("Email: " + savedParticipant.getEmail());

        } catch (DuplicateParticipantException e) {
            reportFailure("Participant registration failed: ", e);
        } catch (IllegalArgumentException | IllegalStateException e) {

            reportFailure("Participant registration failed: ", e);
        }
    }

    private void createEvent() {

        IO.println("\n=== Create New Event ===");

        try {
            String title = readRequiredInput(
                    "Enter event title: ",
                    "Event title",
                    150
            );

            String description = readRequiredInput(
                    "Enter event description: ",
                    "Event description"
            );

            IO.println("Enter start date and time (format: yyyy-MM-ddTHH:mm):");
            LocalDateTime startDateTime = readFutureEventStartDateTime(
                    "Start date and time: ",
                    "Event start date and time"
            );

            IO.println("Enter end date and time (format: yyyy-MM-ddTHH:mm):");
            LocalDateTime endDateTime = readEventEndDateTime(startDateTime);

            String location = readRequiredInput(
                    "Enter event location: ",
                    "Event location",
                    200
            );

            int capacity = readPositiveCapacity(
                    "Enter event capacity: "
            );

            long organizerId = readPositiveId(
                    "Enter organizer ID: ",
                    "Organizer ID"
            );

            Optional<Organizer> organizerOptional =
                    organizerService.getOrganizerById(organizerId);

            if (organizerOptional.isEmpty()) {
                IO.println("Organizer not found with ID: " + organizerId);
                return;
            }

            Organizer organizer = organizerOptional.get();

            Event event = new Event(
                    title,
                    description,
                    startDateTime,
                    endDateTime,
                    location,
                    capacity,
                    organizer
            );

            Event createdEvent = eventService.createEvent(event);

            IO.println("\nEvent created successfully!");
            IO.println("Event ID: " + createdEvent.getId());
            IO.println("Title: " + createdEvent.getTitle());
            IO.println("Location: " + createdEvent.getLocation());
            IO.println("Organizer: " + createdEvent.getOrganizer().getName());

        } catch (DuplicateEventException e) {
            reportFailure("Unable to create event: ", e);
        } catch (IllegalArgumentException | IllegalStateException e) {
            reportFailure("Unable to create event: ", e);
        }
    }

    private void updateEvent() {

        IO.println("\n=== Update Event ===");

        try {
            long eventId = readPositiveId(
                    "Enter event ID: ",
                    "Event ID"
            );

            Optional<Event> eventOptional = eventService.getEventById(eventId);

            if (eventOptional.isEmpty()) {
                IO.println("Event not found with ID: " + eventId);
                return;
            }

            Event existingEvent = eventOptional.get();

            IO.println("\nCurrent Event Details:");
            IO.println("Title: " + existingEvent.getTitle());
            IO.println("Description: " + existingEvent.getDescription());
            IO.println("Start: " + existingEvent.getStartDateTime());
            IO.println("End: " + existingEvent.getEndDateTime());
            IO.println("Location: " + existingEvent.getLocation());
            IO.println("Capacity: " + existingEvent.getCapacity());
            IO.println("Organizer: " + existingEvent.getOrganizer().getName());

            IO.println("\nEnter Updated Event Details:");

            String title = readRequiredInput(
                    "Enter new event title: ",
                    "Event title",
                    150
            );

            String description = readRequiredInput(
                    "Enter new event description: ",
                    "Event description"
            );

            IO.println("Enter start date and time (format: yyyy-MM-ddTHH:mm):");
            LocalDateTime startDateTime =
                    readEventStartDateTimeForUpdate(existingEvent);

            IO.println("Enter end date and time (format: yyyy-MM-ddTHH:mm):");
            LocalDateTime endDateTime = readEventEndDateTimeForUpdate(
                    startDateTime,
                    existingEvent
            );

            String location = readRequiredInput(
                    "Enter new event location: ",
                    "Event location",
                    200
            );

            int capacity = readPositiveCapacity(
                    "Enter new event capacity: "
            );

            long organizerId = readPositiveId(
                    "Enter new organizer ID: ",
                    "Organizer ID"
            );

            Optional<Organizer> organizerOptional =
                    organizerService.getOrganizerById(organizerId);

            if (organizerOptional.isEmpty()) {
                IO.println("Organizer not found with ID: " + organizerId);
                return;
            }

            Organizer organizer = organizerOptional.get();

            Event updatedEvent = new Event(
                    existingEvent.getId(),
                    title,
                    description,
                    startDateTime,
                    endDateTime,
                    location,
                    capacity,
                    organizer,
                    existingEvent.getCreatedAt(),
                    existingEvent.getUpdatedAt()
            );

            Event savedEvent = eventService.updateEvent(updatedEvent);

            IO.println("\nEvent updated successfully!");
            IO.println("Event ID: " + savedEvent.getId());
            IO.println("Title: " + savedEvent.getTitle());
            IO.println("Location: " + savedEvent.getLocation());
            IO.println("Capacity: " + savedEvent.getCapacity());
            IO.println("Organizer: " + savedEvent.getOrganizer().getName());

        } catch (EventCapacityExceededException e) {
            reportFailure("Unable to update event: ", e);
        } catch (IllegalArgumentException | IllegalStateException e) {
            reportFailure("Unable to update event: ", e);
        }
    }

    private String readRequiredInput(String prompt, String fieldName) {
        return readRequiredInput(prompt, fieldName, Integer.MAX_VALUE);
    }

    private String readRequiredInput(
            String prompt,
            String fieldName,
            int maximumLength
    ) {
        String value = menu.readInput(prompt);
        String normalizedValue = value.strip();
        if (normalizedValue.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        if (normalizedValue.length() > maximumLength) {
            throw new IllegalArgumentException(
                    fieldName + " cannot exceed " + maximumLength + " characters."
            );
        }
        return normalizedValue;
    }

    private String readValidEmail(String prompt, String fieldName) {
        String email = readRequiredInput(prompt, fieldName, 254);
        return EmailAddressValidator.normalize(email, fieldName);
    }

    private LocalDateTime readEventDateTime(String prompt, String fieldName) {
        String value = menu.readInput(prompt);
        try {
            return LocalDateTime.parse(value);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    fieldName + " must use the format yyyy-MM-ddTHH:mm."
            );
        }
    }

    private LocalDateTime readFutureEventStartDateTime(
            String prompt,
            String fieldName
    ) {
        LocalDateTime startDateTime = readEventDateTime(prompt, fieldName);
        if (!startDateTime.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Event start date and time must be in the future."
            );
        }
        return startDateTime;
    }

    private LocalDateTime readEventEndDateTime(LocalDateTime startDateTime) {
        LocalDateTime endDateTime = readEventDateTime(
                "End date and time: ",
                "Event end date and time"
        );
        if (!endDateTime.isAfter(startDateTime)) {
            throw new IllegalArgumentException(
                    "Event end date and time must be after the start date and time."
            );
        }
        return endDateTime;
    }

    private LocalDateTime readEventStartDateTimeForUpdate(Event existingEvent) {
        LocalDateTime startDateTime = readEventDateTime(
                "Start date and time: ",
                "Event start date and time"
        );
        if (!startDateTime.isAfter(LocalDateTime.now())
                && !startDateTime.equals(existingEvent.getStartDateTime())) {
            throw new IllegalArgumentException(
                    "A changed event schedule must start in the future."
            );
        }
        return startDateTime;
    }

    private LocalDateTime readEventEndDateTimeForUpdate(
            LocalDateTime startDateTime,
            Event existingEvent
    ) {
        LocalDateTime endDateTime = readEventEndDateTime(startDateTime);
        boolean scheduleChanged =
                !startDateTime.equals(existingEvent.getStartDateTime())
                        || !endDateTime.equals(existingEvent.getEndDateTime());
        if (scheduleChanged && !startDateTime.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "A changed event schedule must start in the future."
            );
        }
        return endDateTime;
    }

    private int readPositiveCapacity(String prompt) {
        String value = menu.readInput(prompt);
        int capacity;
        try {
            capacity = Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Event capacity must be a whole number."
            );
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException(
                    "Event capacity must be greater than zero."
            );
        }
        return capacity;
    }

    private long readPositiveId(String prompt, String fieldName) {
        String value = menu.readInput(prompt);
        long id;
        try {
            id = Long.parseLong(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    fieldName + " must be a whole number greater than zero."
            );
        }
        if (id <= 0) {
            throw new IllegalArgumentException(
                    fieldName + " must be greater than zero."
            );
        }
        return id;
    }

    private void deleteEvent() {

        IO.println("\n=== Delete Event ===");

        try {
            long eventId = readPositiveId(
                    "Enter event ID: ",
                    "Event ID"
            );

            Optional<Event> eventOptional = eventService.getEventById(eventId);

            if (eventOptional.isEmpty()) {
                IO.println("Event not found with ID: " + eventId);
                return;
            }

            Event event = eventOptional.get();

            IO.println("\nEvent Details:");
            IO.println("Event ID: " + event.getId());
            IO.println("Title: " + event.getTitle());
            IO.println("Location: " + event.getLocation());
            IO.println("Start: " + event.getStartDateTime());
            IO.println("End: " + event.getEndDateTime());
            IO.println("Organizer: " + event.getOrganizer().getName());

            IO.println("\nWarning: Deleting this event will also delete all its invitations.");

            if (!readYesNo(
                    "Are you sure you want to delete this event? (Y/N): "
            )) {
                IO.println("Event deletion cancelled.");
                return;
            }

            boolean deleted = eventService.deleteEvent(eventId);

            if (deleted) {
                IO.println("Event deleted successfully!");
            } else {
                IO.println("Event could not be deleted. It may no longer exist.");
            }

        } catch (IllegalArgumentException | IllegalStateException e) {
            reportFailure("Unable to delete event: ", e);
        }
    }

    private boolean readYesNo(String prompt) {
        while (true) {
            String answer = menu.readInput(prompt);
            if (answer.equalsIgnoreCase("Y")) {
                return true;
            }
            if (answer.equalsIgnoreCase("N")) {
                return false;
            }
            IO.println("Invalid confirmation. Please enter Y or N.");
        }
    }


    private void displayUpcomingEvents() {

        try {
            var events = eventService.getUpcomingEvents();

            if (events.isEmpty()) {
                IO.println("No upcoming events found.");
                return;
            }

            IO.println();
            IO.println("========== Upcoming Events ==========");

            for (var event : events) {
                IO.println("-------------------------------------");
                IO.println("Event ID: " + event.getId());
                IO.println("Title: " + event.getTitle());
                IO.println("Description: " + event.getDescription());
                IO.println("Start: " + event.getStartDateTime());
                IO.println("End: " + event.getEndDateTime());
                IO.println("Location: " + event.getLocation());
                IO.println("Capacity: " + event.getCapacity());
                IO.println("Available Spots: "
                        + invitationService.getAvailableSpots(event));
                IO.println("Organizer: " + event.getOrganizer().getName());
            }

            IO.println("-------------------------------------");

        } catch (IllegalArgumentException | IllegalStateException e) {
            reportFailure("Unable to display upcoming events: ", e);
        }
    }

    // --------------------------------------------------
    // INVITATION CREATION
    // --------------------------------------------------

    private void createInvitation() {

        IO.println();
        IO.println("========== Create Invitation ==========");

        try {

            // Step 1: Get the event ID
            long eventId = readPositiveId("Enter Event ID:", "Event ID");

            // Step 2: Find the event
            Optional<Event> eventOptional =
                    eventService.getEventById(eventId);

            if (eventOptional.isEmpty()) {
                IO.println("Event not found with ID: " + eventId);
                return;
            }

            Event event = eventOptional.get();

            // Step 3: Get the participant ID
            long participantId = readPositiveId(
                    "Enter Participant ID:",
                    "Participant ID"
            );

            // Step 4: Find the participant
            Optional<Participant> participantOptional =
                    participantService.getParticipantById(participantId);

            if (participantOptional.isEmpty()) {
                IO.println("Participant not found with ID: " + participantId);
                return;
            }

            Participant participant = participantOptional.get();

            // Step 5: Create the invitation
            Invitation invitation =
                    invitationService.createInvitation(event, participant);

            // Step 6: Display the result
            IO.println();
            IO.println("Invitation created successfully!");
            IO.println("Invitation ID: " + invitation.getId());
            IO.println("Event: " + event.getTitle());
            IO.println("Participant: " + participant.getParticipantName());
            IO.println("Status: " + invitation.getStatus());

        } catch (DuplicateInvitationException e) {

            reportFailure("Invitation creation failed: ", e);

        } catch (IllegalArgumentException | IllegalStateException e) {

            reportFailure("Invitation creation failed: ", e);
        }
    }


    private void updateInvitationStatus() {

        IO.println();
        IO.println("========== Update Invitation Status ==========");

        try {

            // Step 1: Get the invitation ID
            long invitationId = readPositiveId(
                    "Enter Invitation ID:",
                    "Invitation ID"
            );

            // Step 2: Find the invitation
            Optional<Invitation> invitationOptional =
                    invitationService.getInvitationById(invitationId);

            if (invitationOptional.isEmpty()) {
                IO.println("Invitation not found with ID: " + invitationId);
                return;
            }

            Invitation invitation = invitationOptional.get();

            // Step 3: Display invitation details
            IO.println();
            IO.println("Invitation found!");
            IO.println("Invitation ID: " + invitation.getId());
            IO.println("Event: " + invitation.getEvent().getTitle());
            IO.println("Participant: "
                    + invitation.getParticipant().getParticipantName());
            IO.println("Current Status: " + invitation.getStatus());

            // Preserve the original status for the final message
            InvitationStatus previousStatus = invitation.getStatus();

            // Step 4: Ask for the new status
            InvitationStatus newStatus = readInvitationStatus(
                    "Enter new status (PENDING, ACCEPTED, DECLINED):"
            );

            // Step 5: Update through the service layer
            Invitation updatedInvitation =
                    invitationService.updateInvitationStatus(
                            invitationId,
                            newStatus
                    );

            // Step 6: Display the result
            IO.println();
            IO.println("Invitation status updated successfully!");
            IO.println("Invitation ID: " + updatedInvitation.getId());
            IO.println("Previous Status: " + previousStatus);
            IO.println("Updated Status: " + updatedInvitation.getStatus());

        } catch (EventCapacityExceededException e) {

            reportFailure("Status update failed: ", e);

        } catch (IllegalArgumentException | IllegalStateException e) {

            reportFailure("Invitation status update failed: ", e);
        }
    }


    // --------------------------------------------------
    // EVENT PARTICIPANT AND INVITATION LISTING
    // --------------------------------------------------

    private void displayParticipantsForEvent() {

        IO.println();
        IO.println("========== Participants and Invitations for Event ==========");

        try {

            // Step 1: Get the event ID
            long eventId = readPositiveId("Enter Event ID:", "Event ID");

            // Step 2: Find the event
            Optional<Event> eventOptional =
                    eventService.getEventById(eventId);

            if (eventOptional.isEmpty()) {
                IO.println("Event not found with ID: " + eventId);
                return;
            }

            Event event = eventOptional.get();

            // Step 3: Retrieve all invitations for the event
            List<Invitation> invitations =
                    invitationService.getInvitationsByEventId(eventId);

            // Step 4: Check whether the event has invitations
            if (invitations.isEmpty()) {
                IO.println("No participants have been invited to this event.");
                return;
            }

            Optional<InvitationStatus> statusFilter =
                    readInvitationStatusFilter();
            if (statusFilter.isPresent()) {
                invitations = invitationService.filterInvitationsByStatus(
                        invitations,
                        statusFilter.get()
                );
            }

            if (invitations.isEmpty()) {
                IO.println("No invitations match the selected status.");
                return;
            }

            // Step 5: Display event information
            IO.println();
            IO.println("Event ID: " + event.getId());
            IO.println("Event Title: " + event.getTitle());
            IO.println("Start Date: " + event.getStartDateTime());
            IO.println("End Date: " + event.getEndDateTime());
            IO.println("Location: " + event.getLocation());
            IO.println("Capacity: " + event.getCapacity());

            IO.println();
            IO.println("========== Invited Participants ==========");

            // Step 6: Display all invited participants
            for (Invitation invitation : invitations) {

                Participant participant = invitation.getParticipant();

                IO.println("-------------------------------------------");
                IO.println("Invitation ID: " + invitation.getId());
                IO.println("Participant ID: " + participant.getId());
                IO.println("Participant Name: " + participant.getParticipantName());
                IO.println("Email: " + participant.getEmail());
                IO.println("Phone: " + participant.getPhoneNumber());
                IO.println("Invitation Status: " + invitation.getStatus());
                IO.println("Invitation Created At: " + invitation.getCreatedAt());
            }

            IO.println("-------------------------------------------");
            IO.println("Total invitations: " + invitations.size());

        } catch (IllegalArgumentException | IllegalStateException e) {

            reportFailure("Unable to display event participants: ", e);
        }
    }

    private Optional<InvitationStatus> readInvitationStatusFilter() {
        while (true) {
            IO.println("Select invitation status filter:");
            IO.println("1. All invitations");
            IO.println("2. Pending");
            IO.println("3. Accepted");
            IO.println("4. Declined");

            String choice = menu.readInput("Enter your choice:");

            switch (choice) {
                case "1" -> {
                    return Optional.empty();
                }
                case "2" -> {
                    return Optional.of(InvitationStatus.PENDING);
                }
                case "3" -> {
                    return Optional.of(InvitationStatus.ACCEPTED);
                }
                case "4" -> {
                    return Optional.of(InvitationStatus.DECLINED);
                }
                default -> IO.println(
                        "Invalid status filter. Please select an option from 1 to 4."
                );
            }
        }
    }

    private InvitationStatus readInvitationStatus(String prompt) {
        String value = menu.readInput(prompt);
        try {
            return InvitationStatus.valueOf(
                    value.toUpperCase(java.util.Locale.ROOT)
            );
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Invalid status. Please enter PENDING, ACCEPTED or DECLINED."
            );
        }
    }


    // --------------------------------------------------
    // PARTICIPANT EVENT LISTING
    // --------------------------------------------------

    private void displayEventsForParticipant() {

        IO.println();
        IO.println("========== Events for Participant ==========");

        try {

            // Step 1: Get the participant ID
            long participantId = readPositiveId(
                    "Enter Participant ID:",
                    "Participant ID"
            );

            // Step 2: Find the participant
            Optional<Participant> participantOptional =
                    participantService.getParticipantById(participantId);

            if (participantOptional.isEmpty()) {
                IO.println("Participant not found with ID: " + participantId);
                return;
            }

            Participant participant = participantOptional.get();

            // Step 3: Retrieve invitations for the participant
            List<Invitation> invitations =
                    invitationService.getInvitationsByParticipantId(participantId);

            // Step 4: Check whether the participant has invitations
            if (invitations.isEmpty()) {
                IO.println("This participant has no event invitations.");
                return;
            }

            // Step 5: Display participant information
            IO.println();
            IO.println("Participant ID: " + participant.getId());
            IO.println("Participant Name: " + participant.getParticipantName());
            IO.println("Email: " + participant.getEmail());

            IO.println();
            IO.println("========== Invited Events ==========");

            // Step 6: Display event and invitation information
            for (Invitation invitation : invitations) {

                Event event = invitation.getEvent();

                IO.println("-------------------------------------------");
                IO.println("Invitation ID: " + invitation.getId());
                IO.println("Event ID: " + event.getId());
                IO.println("Event Title: " + event.getTitle());
                IO.println("Start Date: " + event.getStartDateTime());
                IO.println("End Date: " + event.getEndDateTime());
                IO.println("Location: " + event.getLocation());
                IO.println("Invitation Status: " + invitation.getStatus());
                IO.println("Invitation Created At: " + invitation.getCreatedAt());
            }

            IO.println("-------------------------------------------");
            IO.println("Total invitations: " + invitations.size());

        } catch (IllegalArgumentException | IllegalStateException e) {

            reportFailure("Unable to display participant events: ", e);
        }
    }


// --------------------------------------------------
// ATTENDANCE LIST
// --------------------------------------------------

    private void displayAttendanceList() {

        IO.println();
        IO.println("========== Event Attendance List ==========");

        try {

            // Step 1: Get the event ID
            long eventId = readPositiveId("Enter Event ID:", "Event ID");

            // Step 2: Find the event
            Optional<Event> eventOptional =
                    eventService.getEventById(eventId);

            if (eventOptional.isEmpty()) {
                IO.println("Event not found with ID: " + eventId);
                return;
            }

            Event event = eventOptional.get();

            // Step 3: Retrieve invitations and filter accepted ones
            List<Invitation> acceptedInvitations =
                    invitationService.getInvitationsByEventId(eventId)
                            .stream()
                            .filter(invitation ->
                                    invitation.getStatus() == InvitationStatus.ACCEPTED)
                            .toList();

            // Step 4: Check whether any participants have accepted
            if (acceptedInvitations.isEmpty()) {
                IO.println("No accepted participants found for this event.");
                return;
            }

            // Step 5: Display event information
            IO.println();
            IO.println("Event: " + event.getTitle());
            IO.println("Event ID: " + event.getId());
            IO.println("Location: " + event.getLocation());

            IO.println();
            IO.println("========== Accepted Participants ==========");

            // Step 6: Display accepted participants
            for (Invitation invitation : acceptedInvitations) {

                Participant participant = invitation.getParticipant();

                IO.println("-------------------------------------------");
                IO.println("Participant ID: " + participant.getId());
                IO.println("Name: " + participant.getParticipantName());
                IO.println("Email: " + participant.getEmail());
                IO.println("Phone: " + participant.getPhoneNumber());
            }

            IO.println("-------------------------------------------");
            IO.println("Total accepted participants: "
                    + acceptedInvitations.size());

        } catch (IllegalArgumentException | IllegalStateException e) {

            reportFailure("Unable to display attendance list: ", e);
        }
    }


    // --------------------------------------------------
    // PARTICIPANT LISTING
    // --------------------------------------------------

    private void displayAllParticipants() {

        try {
            List<Participant> participants =
                    participantService.getAllParticipants();

            if (participants.isEmpty()) {
                IO.println("No participants found.");
                return;
            }

            IO.println();
            IO.println("========== Registered Participants ==========");

            for (Participant participant : participants) {

                IO.println("---------------------------------------------");

                IO.println("Participant ID: " + participant.getId());

                if (participant instanceof IndividualParticipant) {
                    IO.println("Type: Individual");
                } else if (participant instanceof OrganizationParticipant) {
                    IO.println("Type: Organization");
                }

                IO.println("Name: " + participant.getParticipantName());
                IO.println("Email: " + participant.getEmail());
                IO.println("Phone: " + participant.getPhoneNumber());
            }

            IO.println("---------------------------------------------");
            IO.println("Total participants: " + participants.size());

        } catch (IllegalArgumentException | IllegalStateException e) {
            reportFailure("Unable to display participants: ", e);
        }
    }

}
