package com.bmik98.minibank.service;

import com.bmik98.minibank.model.Account;
import com.bmik98.minibank.model.User;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class DataStorage {
    private final AtomicInteger userIdGenerator;
    private final ConcurrentMap<Integer, User> users;
    private final AtomicInteger accountIdGenerator;
    private final ConcurrentMap<Integer, Account> accounts;

    public DataStorage() {
        this.accountIdGenerator = new AtomicInteger(0);
        this.accounts = new ConcurrentHashMap<>();
        this.userIdGenerator = new AtomicInteger(0);
        this.users = new ConcurrentHashMap<>();
    }

    public List<User> findAllUsers() {
        return List.copyOf(users.values());
    }

    public Optional<User> findUserById(int id) {
        return Optional.ofNullable(users.get(id));
    }

    public User getUserById(int id) {
        return findUserById(id)
                .orElseThrow(() -> new IllegalArgumentException("User with id " + id + " not found"));
    }

    public Optional<Account> findAccountById(int id) {
        return Optional.ofNullable(accounts.get(id));
    }

    public Account getAccountById(int id) {
        return findAccountById(id)
                .orElseThrow(() -> new IllegalArgumentException("Account with id " + id + " does not exist"));
    }

    public User createNewUser(String login) {
        int id = userIdGenerator.incrementAndGet();
        User user = new User(id, login);
        users.put(id, user);
        return user;
    }

    public Account createNewAccount(int userId, int moneyAmount) {
        int id = accountIdGenerator.incrementAndGet();
        Account account = new Account(id, userId, moneyAmount);
        accounts.put(id, account);
        return account;
    }

    public void removeAccount(int accountId) {
        accounts.remove(accountId);
    }

    public void clear() {
        users.clear();
        accounts.clear();
        userIdGenerator.set(0);
        accountIdGenerator.set(0);
    }
}
