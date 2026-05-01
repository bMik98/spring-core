package com.bmik98.minibank.console.handler;

import com.bmik98.minibank.console.ConsoleCommand;
import com.bmik98.minibank.console.ConsoleCommandHandler;
import com.bmik98.minibank.console.ConsoleIO;
import com.bmik98.minibank.model.User;
import com.bmik98.minibank.service.UserService;
import org.springframework.stereotype.Component;

@Component
public class UserCreateHandler implements ConsoleCommandHandler {

    private final ConsoleIO consoleIO;
    private final UserService userService;

    public UserCreateHandler(ConsoleIO consoleIO, UserService userService) {
        this.consoleIO = consoleIO;
        this.userService = userService;
    }

    @Override
    public ConsoleCommand getCommand() {
        return ConsoleCommand.USER_CREATE;
    }

    @Override
    public String handle() {
        String login = consoleIO.promptForNonBlankString("Enter user login: ");
        User user = userService.createUser(login);
        return "User created: " + user;
    }
}
