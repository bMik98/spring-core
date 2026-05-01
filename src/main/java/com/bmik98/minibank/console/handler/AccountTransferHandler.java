package com.bmik98.minibank.console.handler;

import com.bmik98.minibank.console.ConsoleCommand;
import com.bmik98.minibank.console.ConsoleCommandHandler;
import com.bmik98.minibank.console.ConsoleIO;
import com.bmik98.minibank.model.TransferResult;
import com.bmik98.minibank.service.AccountService;
import org.springframework.stereotype.Component;

@Component
public class AccountTransferHandler implements ConsoleCommandHandler {

    private final ConsoleIO consoleIO;
    private final AccountService accountService;

    public AccountTransferHandler(ConsoleIO consoleIO, AccountService accountService) {
        this.consoleIO = consoleIO;
        this.accountService = accountService;
    }

    @Override
    public ConsoleCommand getCommand() {
        return ConsoleCommand.ACCOUNT_TRANSFER;
    }

    @Override
    public String handle() {
        int fromAccountId = consoleIO.promptForPositiveInt("Enter source account id:");
        int toAccountId = consoleIO.promptForPositiveInt("Enter target account id:");
        if (fromAccountId == toAccountId) {
            return "Source and target accounts cannot be the same";
        }
        int amountToTransfer = consoleIO.promptForPositiveInt("Enter amount:");
        TransferResult result = accountService.transfer(fromAccountId, toAccountId, amountToTransfer);
        if (result.commissionAmount() == 0) {
            return "Transfer completed from account %d to account %d. Amount: %d, with no commission".formatted(
                    result.sourceAccountId(), result.targetAccountId(), result.withdrawnAmount());
        } else {
            return "Transfer completed from account %d to account %d. Amount: %d, commission: %d, recipient received: %d".formatted(
                    result.sourceAccountId(),
                    result.targetAccountId(),
                    result.withdrawnAmount(),
                    result.commissionAmount(),
                    result.depositedAmount());
        }
    }
}
