package se.lexicon.eventmanagement.ui.console;

import se.lexicon.eventmanagement.ui.console.*;
import java.util.Scanner;

public class ConsoleApplication {

    public static void main(String[] args){
        try(Scanner scanner = new Scanner(System.in)){
            ConsoleMenu menu = new ConsoleMenu(scanner);

            menu.start();
        }
    }
}
