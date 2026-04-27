package com.bmik98.minibank.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

@Configuration
@PropertySource("classpath:application.properties")
@ComponentScan(basePackages = "com.bmik98.minibank")
public class AppConfig {

    @Bean(destroyMethod = "")
    public InputStream defaultInputStream() {
        return System.in;
    }

    @Bean
    public PrintStream printStream() {
        return System.out;
    }

    @Bean(destroyMethod = "close")
    public Scanner scanner(InputStream inputStream) {
        return new Scanner(inputStream, StandardCharsets.UTF_8);
    }
}
