package com.bmik98.minibank.console.handler;

import com.bmik98.minibank.console.ConsoleCommand;
import com.bmik98.minibank.console.ConsoleCommandHandler;
import com.bmik98.minibank.model.User;
import com.bmik98.minibank.service.UserService;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class ShowAllUsersHandler implements ConsoleCommandHandler {

    private final UserService userService;

    public ShowAllUsersHandler(UserService userService) {
        this.userService = userService;
    }

    @Override
    public ConsoleCommand getCommand() {
        return ConsoleCommand.SHOW_ALL_USERS;
    }

    @Override
    public String handle() {
        return userService.getUsers().stream()
                .map(User::toString)
                .collect(Collectors.joining(System.lineSeparator()));
    }
}
