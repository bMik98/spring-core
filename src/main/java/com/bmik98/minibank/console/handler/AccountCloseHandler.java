package com.bmik98.minibank.console.handler;

import com.bmik98.minibank.console.ConsoleCommand;
import com.bmik98.minibank.console.ConsoleCommandHandler;
import com.bmik98.minibank.console.ConsoleIO;
import com.bmik98.minibank.model.CloseAccountResult;
import com.bmik98.minibank.service.AccountService;
import org.springframework.stereotype.Component;

@Component
public class AccountCloseHandler implements ConsoleCommandHandler {

    private final ConsoleIO consoleIO;
    private final AccountService accountService;

    public AccountCloseHandler(ConsoleIO consoleIO, AccountService accountService) {
        this.consoleIO = consoleIO;
        this.accountService = accountService;
    }

    @Override
    public ConsoleCommand getCommand() {
        return ConsoleCommand.ACCOUNT_CLOSE;
    }

    @Override
    public String handle() {
        int accountId = consoleIO.promptForPositiveInt("Enter account id: ");
        CloseAccountResult result = accountService.closeAccount(accountId);
        return "Account %d closed. Remaining balance %d transferred to account %d".formatted(
                result.closedAccountId(), result.transferredAmount(), result.depositAccountId());
    }
}
