package com.bmik98.minibank.console;

import java.util.Locale;
import java.util.regex.Pattern;

public enum ConsoleCommand {
    EXIT,
    USER_CREATE,
    SHOW_ALL_USERS,
    ACCOUNT_CREATE,
    ACCOUNT_DEPOSIT,
    ACCOUNT_WITHDRAW,
    ACCOUNT_TRANSFER,
    ACCOUNT_CLOSE;

    private static final Pattern WHITESPACE_PATTERN = Pattern.compile("\\s+", Pattern.UNICODE_CHARACTER_CLASS);

    public static ConsoleCommand fromString(String value) {
        String normalizedCommand = WHITESPACE_PATTERN.matcher(value.trim())
                .replaceAll("_")
                .toUpperCase(Locale.ROOT);
        return ConsoleCommand.valueOf(normalizedCommand);
    }
}
