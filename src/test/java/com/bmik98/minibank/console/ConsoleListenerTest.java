package com.bmik98.minibank.console;

import com.bmik98.minibank.config.AppConfig;
import com.bmik98.minibank.service.DataStorage;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@SpringJUnitConfig(ConsoleListenerTest.TestConfig.class)
class ConsoleListenerTest {

    private static final MutableInputStream TEST_INPUT_STREAM = new MutableInputStream();
    private static final ByteArrayOutputStream TEST_OUTPUT_STREAM = new ByteArrayOutputStream();

    @Autowired
    private ConsoleListener consoleListener;

    @Autowired
    private DataStorage dataStorage;

    static Stream<Arguments> consoleCommandCases() {
        return Stream.of(
                arguments(
                        "exit command",
                        """
                                EXIT
                                """,
                        List.of(
                                "MiniBank started. Type EXIT to stop.",
                                "MiniBank stopped. Bye!"
                        )
                ),
                arguments(
                        "user create command",
                        """
                                USER_CREATE
                                testUser
                                EXIT
                                """,
                        List.of(
                                "User created:",
                                "testUser"
                        )
                ),
                arguments(
                        "show all users command",
                        """
                                USER_CREATE
                                testUser
                                USER_CREATE
                                testUser2
                                SHOW_ALL_USERS
                                EXIT
                                """,
                        List.of("testUser", "testUser2")
                ),
                arguments(
                        "account create command",
                        """
                                USER_CREATE
                                testUser
                                ACCOUNT_CREATE
                                1
                                EXIT
                                """,
                        List.of(
                                "Account created:",
                                "userId=1"
                        )
                ),
                arguments(
                        "account deposit command",
                        """
                                USER_CREATE
                                testUser
                                ACCOUNT_CREATE
                                1
                                ACCOUNT_DEPOSIT
                                1
                                100
                                EXIT
                                """,
                        List.of("The amount of 100 was deposited into account 1")
                ),
                arguments(
                        "account withdraw command",
                        """
                                USER_CREATE
                                testUser
                                ACCOUNT_CREATE
                                1
                                ACCOUNT_WITHDRAW
                                1
                                50
                                EXIT
                                """,
                        List.of("The amount of 50 was withdrawn from account 1")
                ),
                arguments(
                        "account transfer command without commission",
                        """
                                USER_CREATE
                                testUser
                                ACCOUNT_CREATE
                                1
                                ACCOUNT_CREATE
                                1
                                ACCOUNT_TRANSFER
                                1
                                2
                                100
                                EXIT
                                """,
                        List.of("Transfer completed from account 1 to account 2. Amount: 100, with no commission")
                ),
                arguments(
                        "account transfer command with commission",
                        """
                                USER_CREATE
                                sourceUser
                                USER_CREATE
                                targetUser
                                ACCOUNT_CREATE
                                1
                                ACCOUNT_CREATE
                                2
                                ACCOUNT_TRANSFER
                                1
                                2
                                100
                                EXIT
                                """,
                        List.of("Transfer completed from account 1 to account 2. Amount: 100, commission: 2, recipient received: 98")
                ),
                arguments(
                        "account close command",
                        """
                                USER_CREATE
                                testUser
                                ACCOUNT_CREATE
                                1
                                ACCOUNT_CLOSE
                                1
                                EXIT
                                """,
                        List.of("Account 1 closed. Remaining balance 500 transferred to account 2")
                ),
                arguments(
                        "insufficient funds error",
                        """
                                USER_CREATE
                                testUser
                                ACCOUNT_CREATE
                                1
                                ACCOUNT_WITHDRAW
                                1
                                1000
                                EXIT
                                """,
                        List.of("Error: Insufficient funds")
                ),
                arguments(
                        "account does not exist error",
                        """
                                USER_CREATE
                                testUser
                                ACCOUNT_CREATE
                                1
                                ACCOUNT_CLOSE
                                5
                                EXIT
                                """,
                        List.of("Error: Account with id 5 does not exist")
                ),
                arguments(
                        "close the only one account error",
                        """
                                USER_CREATE
                                testUser
                                ACCOUNT_CLOSE
                                1
                                EXIT
                                """,
                        List.of("Unable to close account with id 1. The user has only one account")
                ),
                arguments(
                        "transfer money to the same account error",
                        """
                                USER_CREATE
                                testUser
                                ACCOUNT_CREATE
                                1
                                ACCOUNT_TRANSFER
                                1
                                1
                                100
                                EXIT
                                """,
                        List.of("Source and target accounts cannot be the same")
                )
        );
    }

    private static void setInput(String input) {
        TEST_INPUT_STREAM.setInput(input);
    }

    private static String output() {
        return TEST_OUTPUT_STREAM.toString(StandardCharsets.UTF_8);
    }

    @BeforeEach
    void setUp() {
        TEST_INPUT_STREAM.setInput("");
        TEST_OUTPUT_STREAM.reset();
        dataStorage.clear();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("consoleCommandCases")
    void testConsoleCommand(String testName, String input, List<String> expectedOutputs) {
        setInput(input);

        consoleListener.listenConsoleInputUntilExit();

        String output = output();
        expectedOutputs.forEach(expectedOutput ->
                assertTrue(
                        output.contains(expectedOutput),
                        () -> "Expected output to contain: " + expectedOutput
                )
        );
    }

    @Configuration
    @Import(AppConfig.class)
    static class TestConfig {

        @Bean
        @Primary
        InputStream testInputStream() {
            return TEST_INPUT_STREAM;
        }

        @Bean
        @Primary
        PrintStream testPrintStream() {
            return new PrintStream(TEST_OUTPUT_STREAM, true, StandardCharsets.UTF_8);
        }
    }

    private static class MutableInputStream extends InputStream {

        private ByteArrayInputStream delegate = new ByteArrayInputStream(new byte[0]);

        void setInput(String input) {
            delegate = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        }

        @Override
        public int read() {
            return delegate.read();
        }

        @Override
        public int read(byte @NonNull [] b, int off, int len) {
            return delegate.read(b, off, len);
        }
    }
}
