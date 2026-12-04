package se.lexicon.eventmanagement.ui.console;

import se.lexicon.eventmanagement.exception.DuplicateInvitationException;
import se.lexicon.eventmanagement.exception.EventCapacityExceededException;
import se.lexicon.eventmanagement.model.*;
import se.lexicon.eventmanagement.service.EventService;
import se.lexicon.eventmanagement.service.InvitationService;
import se.lexicon.eventmanagement.service.OrganizerService;
import se.lexicon.eventmanagement.service.ParticipantService;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

public class ConsoleMenuRunner {
    private ConsoleMenu menu = new ConsoleMenu();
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

                    default -> IO.println("Invalid choice.");
                }

            } catch (IllegalArgumentException | IllegalStateException e) {
                IO.println("Operation failed: " + e.getMessage());
                IO.println("Please try again.");
            }
        }
    }


    private void registerOrganizer() {

        IO.println();
        IO.println("========== Register Organizer ==========");

        try {
            String name = menu.readInput("Enter organizer name:");
            String email = menu.readInput("Enter organizer email:");

            Organizer organizer = organizerService.registerOrganizer(
                    new Organizer(name, email)
            );

            IO.println("Organizer registered successfully!");
            IO.println("Organizer ID: " + organizer.getId());
            IO.println("Name: " + organizer.getName());
            IO.println("Email: " + organizer.getEmail());
        } catch (IllegalArgumentException | IllegalStateException e) {
            IO.println("Organizer registration failed: " + e.getMessage());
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

        String type = menu.readInput("Select participant type:");

        try {

            Participant participant;

            if ("1".equals(type)) {

                String firstName =
                        menu.readInput("Enter first name:");

                String lastName =
                        menu.readInput("Enter last name:");

                String email =
                        menu.readInput("Enter email:");

                String phoneNumber =
                        menu.readInput("Enter phone number:");

                participant = new IndividualParticipant(
                        email,
                        phoneNumber,
                        firstName,
                        lastName
                );

            } else if ("2".equals(type)) {

                String organizationName =
                        menu.readInput("Enter organization name:");

                String contactPerson =
                        menu.readInput("Enter contact person:");

                String email =
                        menu.readInput("Enter email:");

                String phoneNumber =
                        menu.readInput("Enter phone number:");

                participant = new OrganizationParticipant(
                        email,
                        phoneNumber,
                        organizationName,
                        contactPerson
                );

            } else {

                IO.println("Invalid participant type.");
                return;
            }

            Participant savedParticipant =
                    participantService.registerParticipant(participant);

            IO.println();
            IO.println("Participant registered successfully!");
            IO.println("Participant ID: " + savedParticipant.getId());
            IO.println("Name: " + savedParticipant.getParticipantName());
            IO.println("Email: " + savedParticipant.getEmail());

        } catch (IllegalArgumentException | IllegalStateException e) {

            IO.println("Participant registration failed: " + e.getMessage());
        }
    }

    private void createEvent() {

        IO.println("\n=== Create New Event ===");

        try {
            String title = menu.readInput("Enter event title: ");

            String description = menu.readInput("Enter event description: ");

            IO.println("Enter start date and time (format: yyyy-MM-ddTHH:mm):");
            LocalDateTime startDateTime =
                    LocalDateTime.parse(menu.readInput("Start date and time: "));

            IO.println("Enter end date and time (format: yyyy-MM-ddTHH:mm):");
            LocalDateTime endDateTime =
                    LocalDateTime.parse(menu.readInput("End date and time: "));

            String location = menu.readInput("Enter event location: ");

            int capacity = Integer.parseInt(
                    menu.readInput("Enter event capacity: ")
            );

            long organizerId = Long.parseLong(
                    menu.readInput("Enter organizer ID: ")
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

        } catch (NumberFormatException | DateTimeParseException e) {
            IO.println("Invalid input. Please enter a valid number or date/time.");

        } catch (IllegalArgumentException | IllegalStateException e) {
            IO.println("Unable to create event: " + e.getMessage());
        }
    }

    private void updateEvent() {

        IO.println("\n=== Update Event ===");

        try {
            long eventId = Long.parseLong(
                    menu.readInput("Enter event ID: ")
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

            String title = menu.readInput("Enter new event title: ");

            String description = menu.readInput("Enter new event description: ");

            IO.println("Enter start date and time (format: yyyy-MM-ddTHH:mm):");
            LocalDateTime startDateTime =
                    LocalDateTime.parse(menu.readInput("Start date and time: "));

            IO.println("Enter end date and time (format: yyyy-MM-ddTHH:mm):");
            LocalDateTime endDateTime =
                    LocalDateTime.parse(menu.readInput("End date and time: "));

            String location = menu.readInput("Enter new event location: ");

            int capacity = Integer.parseInt(
                    menu.readInput("Enter new event capacity: ")
            );

            long organizerId = Long.parseLong(
                    menu.readInput("Enter new organizer ID: ")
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

        } catch (NumberFormatException | DateTimeParseException e) {
            IO.println("Invalid input. Please enter a valid number or date/time.");

        } catch (IllegalArgumentException | IllegalStateException e) {
            IO.println("Unable to update event: " + e.getMessage());
        }
    }

    private void deleteEvent() {

        IO.println("\n=== Delete Event ===");

        try {
            long eventId = Long.parseLong(
                    menu.readInput("Enter event ID: ")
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

            String confirmation = menu.readInput(
                    "Are you sure you want to delete this event? (Y/N): "
            );

            if (!confirmation.equalsIgnoreCase("Y")) {
                IO.println("Event deletion cancelled.");
                return;
            }

            boolean deleted = eventService.deleteEvent(eventId);

            if (deleted) {
                IO.println("Event deleted successfully!");
            } else {
                IO.println("Event could not be deleted. It may no longer exist.");
            }

        } catch (NumberFormatException e) {
            IO.println("Invalid input. Please enter a valid event ID.");

        } catch (IllegalArgumentException | IllegalStateException e) {
            IO.println("Unable to delete event: " + e.getMessage());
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
            IO.println("Unable to display upcoming events: " + e.getMessage());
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
            String eventIdInput =
                    menu.readInput("Enter Event ID:");

            long eventId = Long.parseLong(eventIdInput);

            // Step 2: Find the event
            Optional<Event> eventOptional =
                    eventService.getEventById(eventId);

            if (eventOptional.isEmpty()) {
                IO.println("Event not found with ID: " + eventId);
                return;
            }

            Event event = eventOptional.get();

            // Step 3: Get the participant ID
            String participantIdInput =
                    menu.readInput("Enter Participant ID:");

            long participantId = Long.parseLong(participantIdInput);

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

        } catch (NumberFormatException e) {

            IO.println("Please enter a valid numeric ID.");

        } catch (DuplicateInvitationException e) {

            IO.println("Invitation creation failed: " + e.getMessage());

        } catch (IllegalArgumentException | IllegalStateException e) {

            IO.println("Invitation creation failed: " + e.getMessage());
        }
    }


    private void updateInvitationStatus() {

        IO.println();
        IO.println("========== Update Invitation Status ==========");

        try {

            // Step 1: Get the invitation ID
            String invitationIdInput =
                    menu.readInput("Enter Invitation ID:");

            long invitationId = Long.parseLong(invitationIdInput);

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
            String statusInput = menu.readInput(
                    "Enter new status (PENDING, ACCEPTED, DECLINED):"
            );

            InvitationStatus newStatus;

            try {
                newStatus = InvitationStatus.valueOf(
                        statusInput.trim().toUpperCase(java.util.Locale.ROOT)
                );
            } catch (IllegalArgumentException e) {
                IO.println(
                        "Invalid status. Please enter PENDING, ACCEPTED or DECLINED."
                );
                return;
            }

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

        } catch (NumberFormatException e) {

            IO.println("Please enter a valid numeric invitation ID.");

        } catch (EventCapacityExceededException e) {

            IO.println("Status update failed: " + e.getMessage());

        } catch (IllegalArgumentException | IllegalStateException e) {

            IO.println("Invitation status update failed: " + e.getMessage());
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
            String eventIdInput =
                    menu.readInput("Enter Event ID:");

            long eventId = Long.parseLong(eventIdInput);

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

        } catch (NumberFormatException e) {

            IO.println("Please enter a valid numeric event ID.");

        } catch (IllegalArgumentException | IllegalStateException e) {

            IO.println("Unable to display event participants: " + e.getMessage());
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


    // --------------------------------------------------
    // PARTICIPANT EVENT LISTING
    // --------------------------------------------------

    private void displayEventsForParticipant() {

        IO.println();
        IO.println("========== Events for Participant ==========");

        try {

            // Step 1: Get the participant ID
            String participantIdInput =
                    menu.readInput("Enter Participant ID:");

            long participantId = Long.parseLong(participantIdInput);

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

        } catch (NumberFormatException e) {

            IO.println("Please enter a valid numeric participant ID.");

        } catch (IllegalArgumentException | IllegalStateException e) {

            IO.println("Unable to display participant events: " + e.getMessage());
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
            String eventIdInput =
                    menu.readInput("Enter Event ID:");

            long eventId = Long.parseLong(eventIdInput);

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

        } catch (NumberFormatException e) {

            IO.println("Please enter a valid numeric event ID.");

        } catch (IllegalArgumentException | IllegalStateException e) {

            IO.println("Unable to display attendance list: " + e.getMessage());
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
            IO.println("Unable to display participants: " + e.getMessage());
        }
    }

}
