package com.bmik98.minibank.console;

import org.springframework.stereotype.Component;

import java.io.PrintStream;
import java.util.Scanner;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
public class ConsoleIO {

    private static final String GREETING_MESSAGE = """
            MiniBank started. Type EXIT to stop.
            Available commands: %s""";
    private static final String FAREWELL_MESSAGE = "MiniBank stopped. Bye!";
    private static final String COMMAND_PROMPT = "Enter command:";

    private final Scanner scanner;
    private final PrintStream printStream;

    public ConsoleIO(Scanner scanner, PrintStream printStream) {
        this.scanner = scanner;
        this.printStream = printStream;
    }

    @SuppressWarnings("java:S1166")
    public ConsoleCommand promptForCommand() {
        while (true) {
            println();
            String command = promptForNonBlankString(COMMAND_PROMPT);
            try {
                return ConsoleCommand.fromString(command);
            } catch (IllegalArgumentException e) {
                println("Command not recognized. Please try again.");
            }
        }
    }

    public int promptForPositiveInt(String prompt) {
        while (true) {
            String input = promptForNonBlankString(prompt);
            try {
                int value = Integer.parseInt(input);
                if (value > 0) {
                    return value;
                }
                println("Number must be positive. Please try again.");
            } catch (NumberFormatException e) {
                println("Invalid number. Please try again.");
            }
        }
    }

    public String promptForNonBlankString(String prompt) {
        while (true) {
            println(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isBlank()) {
                return input;
            }
            println("Input cannot be blank. Please try again.");
        }
    }

    public void println(String message) {
        printStream.println(message);
    }

    public void println() {
        printStream.println();
    }

    public void printError(Throwable throwable) {
        printStream.println("Error: " + throwable.getMessage());
    }

    public void printGreeting() {
        String commands = Stream.of(ConsoleCommand.values())
                .map(Enum::name)
                .collect(Collectors.joining(", "));
        println(GREETING_MESSAGE.formatted(commands));
    }

    public void printFarewell() {
        println(FAREWELL_MESSAGE);
    }
}
