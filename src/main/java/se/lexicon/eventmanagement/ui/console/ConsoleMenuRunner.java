package se.lexicon.eventmanagement.ui.console;

import se.lexicon.eventmanagement.exception.DuplicateInvitationException;
import se.lexicon.eventmanagement.exception.EventCapacityExceededException;
import se.lexicon.eventmanagement.model.*;
import se.lexicon.eventmanagement.service.EventService;
import se.lexicon.eventmanagement.service.InvitationService;
import se.lexicon.eventmanagement.service.ParticipantService;

import java.util.List;
import java.util.Optional;

public class ConsoleMenuRunner {
    private ConsoleMenu menu = new ConsoleMenu();
    private final EventService eventService;
    private final ParticipantService participantService;
    private final InvitationService invitationService;

    public ConsoleMenuRunner(EventService eventService,  ParticipantService participantService,  InvitationService invitationService) {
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

        this.menu = new ConsoleMenu();
        this.eventService = eventService;
        this.participantService = participantService;
        this.invitationService = invitationService;
    }

    public void run(){

        boolean running = true;

        while(running){
            menu.display();
            String choice = menu.readChoice();

            switch (choice){
                case "1" -> registerParticipant();

                case "2" -> IO.println(
                        "Event creation is not implemented yet."
                );

                case "3" -> IO.println(
                        "Event update is not implemented yet."
                );

                case "4" -> IO.println(
                        "Event deletion is not implemented yet."
                );

                case "5" -> createInvitation();

                case "6" -> updateInvitationStatus();

                case "7" -> displayUpcomingEvents();

                case "8" -> displayParticipantsForEvent();

                case "9" -> displayEventsForParticipant();

                case "10" -> displayAttendanceList();

                case "11" -> displayAllParticipants();

                case "0" -> {
                    IO.println("Thank you for using Event Management System.");
                    IO.println("Goodbye!");
                    running = false;
                }

                default -> IO.println("Invalid choice.");
            }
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




    private void displayUpcomingEvents() {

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
            IO.println("Organizer: " + event.getOrganizer().getName());
        }

        IO.println("-------------------------------------");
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
    }

}
