package com.bmik98.minibank.console.handler;

import com.bmik98.minibank.console.ConsoleCommand;
import com.bmik98.minibank.console.ConsoleCommandHandler;
import com.bmik98.minibank.console.ConsoleIO;
import com.bmik98.minibank.model.Account;
import com.bmik98.minibank.service.AccountService;
import org.springframework.stereotype.Component;

@Component
public class AccountCreateHandler implements ConsoleCommandHandler {

    private final ConsoleIO consoleIO;
    private final AccountService accountService;

    public AccountCreateHandler(ConsoleIO consoleIO, AccountService accountService) {
        this.consoleIO = consoleIO;
        this.accountService = accountService;
    }

    @Override
    public ConsoleCommand getCommand() {
        return ConsoleCommand.ACCOUNT_CREATE;
    }

    @Override
    public String handle() {
        int userId = consoleIO.promptForPositiveInt("Enter user id: ");
        Account account = accountService.createAccountFor(userId);
        return "Account created: " + account;
    }
}
