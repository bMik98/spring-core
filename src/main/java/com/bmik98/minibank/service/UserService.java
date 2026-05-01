package com.bmik98.minibank.service;

import com.bmik98.minibank.model.User;
import org.springframework.stereotype.Component;

import java.util.Collection;

@Component
public class UserService {

    private final DataStorage dataStorage;
    private final AccountService accountService;

    public UserService(DataStorage dataStorage, AccountService accountService) {
        this.dataStorage = dataStorage;
        this.accountService = accountService;
    }

    public User createUser(String login) {
        if (loginAlreadyExists(login)) {
            throw new IllegalArgumentException("User with login " + login + " already exists");
        }
        User user = dataStorage.createNewUser(login);
        accountService.createAccountFor(user.getId());
        return user;
    }

    public boolean loginAlreadyExists(String login) {
        return dataStorage.findAllUsers()
                .stream()
                .map(User::getLogin)
                .anyMatch(s -> s.equals(login));
    }

    public Collection<User> getUsers() {
        return dataStorage.findAllUsers();
    }
}
