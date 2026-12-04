
package se.lexicon.eventmanagement.ui.console;

import java.util.Scanner;

public class ConsoleMenu {

    private final Scanner scanner = new Scanner(System.in);

    public void display() {

        IO.println();
        IO.println("=== Event Management System ===");
        IO.println("1. Register Participant");
        IO.println("2. Create Event");
        IO.println("3. Update Event");
        IO.println("4. Delete Event");
        IO.println("5. Invite Participant to Event");
        IO.println("6. Update Invitation Status");
        IO.println("7. View Upcoming Events");
        IO.println("8. View Participants and Invitations for an Event");
        IO.println("9. View Events for a Participant");
        IO.println("10. View Attendance List");
        IO.println("11. View All Participants");
        IO.println("12. Register Organizer");
        IO.println("0. Exit");
    }

    public String readChoice() {
        IO.println("Select an option:");

        if (!scanner.hasNextLine()) {
            return "0";
        }

        return scanner.nextLine().trim();
    }

    public String readInput(String prompt) {
        IO.println(prompt);

        if (!scanner.hasNextLine()) {
            throw new IllegalStateException("Console input is no longer available.");
        }

        return scanner.nextLine().trim();
    }
}
