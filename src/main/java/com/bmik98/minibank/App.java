package com.bmik98.minibank;

import com.bmik98.minibank.config.AppConfig;
import com.bmik98.minibank.console.ConsoleListener;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class App {

    public static void main(String[] args) {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class)) {
            ConsoleListener consoleListener = context.getBean(ConsoleListener.class);
            consoleListener.listenConsoleInputUntilExit();
        }
    }
}
