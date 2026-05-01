package com.bmik98.minibank.console;

public interface ConsoleCommandHandler {

    ConsoleCommand getCommand();

    String handle();
}
