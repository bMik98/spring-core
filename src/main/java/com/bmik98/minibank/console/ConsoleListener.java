package com.bmik98.minibank.console;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class ConsoleListener {

    private final ConsoleIO consoleIO;
    private final Map<ConsoleCommand, ConsoleCommandHandler> handlers;

    public ConsoleListener(ConsoleIO consoleIO, List<ConsoleCommandHandler> handlers) {
        this.consoleIO = consoleIO;
        this.handlers = handlers.stream()
                .collect(Collectors.toMap(ConsoleCommandHandler::getCommand, Function.identity()));
    }

    public void listenConsoleInputUntilExit() {
        consoleIO.printGreeting();
        boolean listening = true;
        while (listening) {
            ConsoleCommand command = consoleIO.promptForCommand();
            listening = processCommand(command);
        }
        consoleIO.printFarewell();
    }

    private boolean processCommand(ConsoleCommand command) {
        if (command == ConsoleCommand.EXIT) {
            return false;
        }
        ConsoleCommandHandler handler = handlers.get(command);
        if (handler == null) {
            consoleIO.println("System error: No action defined for command: " + command);
            return true;
        }
        try {
            String output = handler.handle();
            consoleIO.println(output);
        } catch (RuntimeException e) {
            consoleIO.printError(e);
        }
        return true;
    }
}
