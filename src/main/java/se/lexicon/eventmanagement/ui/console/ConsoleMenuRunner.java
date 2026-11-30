package se.lexicon.eventmanagement.ui.console;

public class ConsoleMenuRunner {
    private final ConsoleMenu menu = new ConsoleMenu();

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
                case "7" -> IO.println("Upcoming events are not implemented yet.");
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
}
