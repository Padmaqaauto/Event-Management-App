package se.lexicon.eventmanagement.ui.console;

import java.util.Scanner;

public class ConsoleMenu {
    private final Scanner scanner;

    public ConsoleMenu(Scanner scanner){
        this.scanner = new Scanner(System.in);
    }

    public void start(){
        boolean running = true;
        while(running){
            displayMenu();

            IO.println("========================================");
            IO.println("Enter your choice");

            String choice = scanner.nextLine().trim();

            switch (choice){

                case "1" -> IO.println("Create Event");
                case "2" -> IO.println("View All Events");
                case "3" -> IO.println("View Event By ID");
                case "4" -> IO.println("Update Event");
                case "5" -> IO.println("Delete Event");
                case "0" -> {
                    IO.println("Existing Event Management System");
                        running = false;
                }

                default -> IO.println("Invalid choice");
            }
        }

    }

    public void displayMenu(){
        IO.println("\n========================================");
        IO.println("             Event Management System      ");
        IO.println("========================================");

        IO.println("1. Create Event");
        IO.println("2. View All Events");
        IO.println("3. View Event By ID");
        IO.println("4. Update Event");
        IO.println("5. Delete Event");
        IO.println("0. Exit");
    }
}
