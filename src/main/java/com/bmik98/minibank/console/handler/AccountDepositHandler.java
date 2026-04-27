package com.bmik98.minibank.console.handler;

import com.bmik98.minibank.console.ConsoleCommand;
import com.bmik98.minibank.console.ConsoleCommandHandler;
import com.bmik98.minibank.console.ConsoleIO;
import com.bmik98.minibank.model.DepositResult;
import com.bmik98.minibank.service.AccountService;
import org.springframework.stereotype.Component;

@Component
public class AccountDepositHandler implements ConsoleCommandHandler {

    private final ConsoleIO consoleIO;
    private final AccountService accountService;

    public AccountDepositHandler(ConsoleIO consoleIO, AccountService accountService) {
        this.consoleIO = consoleIO;
        this.accountService = accountService;
    }

    @Override
    public ConsoleCommand getCommand() {
        return ConsoleCommand.ACCOUNT_DEPOSIT;
    }

    @Override
    public String handle() {
        int accountId = consoleIO.promptForPositiveInt("Enter account id:");
        int depositAmount = consoleIO.promptForPositiveInt("Enter amount:");
        DepositResult result = accountService.deposit(accountId, depositAmount);
        return "The amount of %d was deposited into account %d".formatted(result.depositedAmount(), result.accountId());
    }
}
