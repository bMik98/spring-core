package com.bmik98.minibank.console.handler;

import com.bmik98.minibank.console.ConsoleCommand;
import com.bmik98.minibank.console.ConsoleCommandHandler;
import com.bmik98.minibank.console.ConsoleIO;
import com.bmik98.minibank.model.WithdrawResult;
import com.bmik98.minibank.service.AccountService;
import org.springframework.stereotype.Component;

@Component
public class AccountWithdrawHandler implements ConsoleCommandHandler {

    private final ConsoleIO consoleIO;
    private final AccountService accountService;

    public AccountWithdrawHandler(ConsoleIO consoleIO, AccountService accountService) {
        this.consoleIO = consoleIO;
        this.accountService = accountService;
    }

    @Override
    public ConsoleCommand getCommand() {
        return ConsoleCommand.ACCOUNT_WITHDRAW;
    }

    @Override
    public String handle() {
        int accountId = consoleIO.promptForPositiveInt("Enter account id:");
        int withdrawAmount = consoleIO.promptForPositiveInt("Enter amount:");
        WithdrawResult result = accountService.withdraw(accountId, withdrawAmount);
        return "The amount of %d was withdrawn from account %d"
                .formatted(result.withdrawnAmount(), result.accountId());
    }
}
