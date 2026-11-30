package se.lexicon.eventmanagement.ui.console;

public class ConsoleApplication {
    private final ConsoleMenuRunner consoleMenuRunner;

    public ConsoleApplication() {
        consoleMenuRunner = new ConsoleMenuRunner();
    }

    public void start() {
        consoleMenuRunner.run();
    }
}
