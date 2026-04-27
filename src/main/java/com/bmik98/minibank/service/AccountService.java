package com.bmik98.minibank.service;

import com.bmik98.minibank.model.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AccountService {

    private final AccountProperties accountProperties;
    private final DataStorage dataStorage;

    public AccountService(AccountProperties accountProperties, DataStorage dataStorage) {
        this.accountProperties = accountProperties;
        this.dataStorage = dataStorage;
    }

    private static Account findDepositAccount(List<Account> accounts, int accountToCloseId) {
        return accounts.stream()
                .filter(a -> a.getId() != accountToCloseId)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unable to close account with id "
                        + accountToCloseId + ". The user has only one account"));
    }

    public Account createAccountFor(int userId) {
        User user = dataStorage.getUserById(userId);
        return createAccountFor(user);
    }

    public Account createAccountFor(User user) {
        int defaultAmount = accountProperties.getDefaultAmount();
        Account account = dataStorage.createNewAccount(user.getId(), defaultAmount);
        user.addAccount(account);
        return account;
    }

    public WithdrawResult withdraw(int accountId, int withdrawAmount) {
        Account account = dataStorage.getAccountById(accountId);
        return withdraw(account, withdrawAmount);
    }

    public WithdrawResult withdraw(Account account, int withdrawAmount) {
        if (account.getMoneyAmount() < withdrawAmount) {
            String msg = "Insufficient funds on account id %d. Current balance: %d, attempted withdraw: %d".formatted(
                    account.getId(), account.getMoneyAmount(), withdrawAmount);
            throw new IllegalArgumentException(msg);
        }
        account.setMoneyAmount(account.getMoneyAmount() - withdrawAmount);
        return new WithdrawResult(account.getId(), withdrawAmount, account.getMoneyAmount());
    }

    public DepositResult deposit(int accountId, int depositAmount) {
        Account account = dataStorage.getAccountById(accountId);
        return deposit(account, depositAmount);
    }

    @SuppressWarnings("java:S2325")
    private DepositResult deposit(Account account, int depositAmount) {
        account.setMoneyAmount(account.getMoneyAmount() + depositAmount);
        return new DepositResult(account.getId(), depositAmount, account.getMoneyAmount());
    }

    public TransferResult transfer(int sourceAccountId, int targetAccountId, int moneyAmount) {
        Account source = dataStorage.getAccountById(sourceAccountId);
        Account target = dataStorage.getAccountById(targetAccountId);
        return transfer(source, target, moneyAmount);
    }

    private TransferResult transfer(Account source, Account target, int moneyAmount) {
        if (source.getId() == target.getId()) {
            throw new IllegalArgumentException("Cannot transfer money to the same account");
        }
        withdraw(source, moneyAmount);
        int transferCommission = (source.getUserId() == target.getUserId())
                ? 0
                : (int) (moneyAmount * accountProperties.getTransferCommission());
        int transferAmount = moneyAmount - transferCommission;
        deposit(target, transferAmount);
        return new TransferResult(
                source.getId(),
                target.getId(),
                moneyAmount,
                transferCommission,
                transferAmount,
                source.getMoneyAmount(),
                target.getMoneyAmount());
    }

    @SuppressWarnings("java:S1941")
    public CloseAccountResult closeAccount(int accountId) {
        Account accountToClose = dataStorage.getAccountById(accountId);
        User user = dataStorage.getUserById(accountToClose.getUserId());
        Account depositAccount = findDepositAccount(user.getAccounts(), accountId);
        TransferResult transferResult = transfer(accountToClose, depositAccount, accountToClose.getMoneyAmount());
        if (accountToClose.getMoneyAmount() > 0) {
            throw new IllegalArgumentException("Unable to close account with id " + accountId + ". The account has non-zero balance");
        }
        dataStorage.removeAccount(accountToClose.getId());
        user.removeAccount(accountToClose);
        return new CloseAccountResult(
                accountToClose.getId(),
                transferResult.depositedAmount(),
                transferResult.targetAccountId());
    }
}
