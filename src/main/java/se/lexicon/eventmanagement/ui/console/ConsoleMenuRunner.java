package se.lexicon.eventmanagement.ui.console;

import se.lexicon.eventmanagement.service.EventService;

public class ConsoleMenuRunner {
    private ConsoleMenu menu = new ConsoleMenu();
    private final EventService eventService;

    public ConsoleMenuRunner(EventService eventService) {
        if (eventService == null) {
            throw new IllegalArgumentException(
                    "Event service cannot be null."
            );
        }

        this.menu = new ConsoleMenu();
        this.eventService = eventService;
    }

    public void run(){

        boolean running = true;

        while(running){
            menu.display();
            String choice = menu.readChoice();

            switch (choice){
                case "1" -> IO.println("Participant registration is not implemented yet.");
                case "2" -> IO.println("Event creation is not implemented yet.");
                case "3" -> IO.println("Event update is not implemented yet.");
                case "4" -> IO.println("Event deletion is not implemented yet.");
                case "5" -> IO.println("Invitations are not implemented yet.");
                case "6" -> IO.println("Invitation status updates are not implemented yet.");
                case "7" -> displayUpcomingEvents();
                case "8" -> IO.println("Event participant and invitation views are not implemented yet.");
                case "9" -> IO.println("Participant event views are not implemented yet.");
                case "10" -> IO.println("Attendance lists are not implemented yet.");
                case "0" -> {
                    IO.println("Thank you for using Event Management System.");
                    IO.println("Goodbye!");

                    running = false;
                }
                default -> IO.println("Invalid choice.");
            }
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
}
