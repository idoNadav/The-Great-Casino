package com.gth.casino;

import com.gth.casino.config.CasinoConfig;
import com.gth.casino.repository.PlayerRepository;
import com.gth.casino.service.CasinoService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = {
    "casino.commands.register=register",
    "casino.commands.deposit=deposit",
    "casino.commands.withdraw=withdraw",
    "casino.commands.playBlackjack=playblackjack",
    "casino.commands.playSlots=playslots",
    "casino.commands.playRoulette=playroulette",
    "casino.games.blackjack=Blackjack",
    "casino.games.slots=Slots",
    "casino.games.roulette=Roulette"
})
class TheGreatCasinoTest {

    @Autowired
    private CasinoService casinoService;

    @Autowired
    private CasinoConfig casinoConfig;

    @Autowired
    private PlayerRepository playerRepository;

    private CasinoApplication.TheGreatCasino theGreatCasino;
    private ByteArrayOutputStream outputStream;
    private PrintStream originalOut;

    @BeforeEach
    void setUp() {
        playerRepository.deleteAll();
        theGreatCasino = new CasinoApplication.TheGreatCasino(casinoService, casinoConfig);
        theGreatCasino.init();
        
        originalOut = System.out;
        outputStream = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outputStream));
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
        playerRepository.deleteAll();
    }

    @Test
    void testExample1_RegisterDepositPlaySlots() {
        String[] actions = {
            "register,erezlevi,100",
            "deposit,erezlevi,10",
            "playSlots,erezlevi,5"
        };

        theGreatCasino.runCasino(actions);

        String output = outputStream.toString();
        assertTrue(output.contains("Slots validation passed"));
        assertTrue(output.contains("Spinning the reels"));
        assertTrue(output.contains("Finished round Slots for player erezlevi, current balance: 105"));
    }

    @Test
    void testExample2_DuplicateRegistration_ShouldThrowException() {
        String[] actions = {
            "register,erezlevi,50",
            "register,erezlevi,80"
        };

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            theGreatCasino.runCasino(actions);
        });

        assertTrue(exception.getMessage().contains("Failed to process action"));
        assertTrue(exception.getCause() instanceof IllegalArgumentException);
        assertTrue(exception.getCause().getMessage().contains("already exists"));
    }

    @Test
    void testExample3_PlayRouletteAndSlots() {
        String[] actions = {
            "register,erezlevi,100",
            "playRoulette,erezlevi,5",
            "playSlots,erezlevi,10",
            "playSlots,erezlevi,5"
        };

        theGreatCasino.runCasino(actions);

        String output = outputStream.toString();
        assertTrue(output.contains("Roulette validation passed"));
        assertTrue(output.contains("Spinning wheel"));
        assertTrue(output.contains("Finished round Roulette for player erezlevi, current balance: 95"));
        assertTrue(output.contains("Slots validation passed"));
        assertTrue(output.contains("Spinning the reels"));
        assertTrue(output.contains("Finished round Slots for player erezlevi, current balance: 105"));
        assertTrue(output.contains("Finished round Slots for player erezlevi, current balance: 100"));
    }

    @Test
    void testExample4_WithdrawAndPlayBlackjack() {
        String[] actions = {
            "register,erezlevi,100",
            "withdraw,erezlevi,80",
            "playBlackjack,erezlevi,90",
            "playBlackjack,erezlevi,20"
        };

        theGreatCasino.runCasino(actions);

        String output = outputStream.toString();
        assertTrue(output.contains("Blackjack validation failed"));
        assertTrue(output.contains("Blackjack validation passed"));
        assertTrue(output.contains("Shuffling deck"));
        assertTrue(output.contains("Drawing cards"));
    }

    @ParameterizedTest
    @MethodSource("provideNegativeAmountActions")
    void testNegativeAmounts_ShouldThrowException(String[] actions) {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            theGreatCasino.runCasino(actions);
        });

        assertTrue(exception.getMessage().contains("Failed to process action"));
    }

    static Stream<Arguments> provideNegativeAmountActions() {
        return Stream.of(
            Arguments.of((Object) new String[]{"register,erezlevi,-100"}),
            Arguments.of((Object) new String[]{"register,erezlevi,100", "deposit,erezlevi,-10"}),
            Arguments.of((Object) new String[]{"register,erezlevi,100", "withdraw,erezlevi,-10"})
        );
    }

    @Test
    void testInsufficientBalance_ValidationFailed() {
        String[] actions = {
            "register,erezlevi,10",
            "playSlots,erezlevi,20"
        };

        theGreatCasino.runCasino(actions);

        String output = outputStream.toString();
        assertTrue(output.contains("Slots validation failed"));
        assertFalse(output.contains("Spinning the reels"));
    }

    @Test
    void testEvenBet_Wins() {
        String[] actions = {
            "register,erezlevi,100",
            "playSlots,erezlevi,10"
        };

        theGreatCasino.runCasino(actions);

        String output = outputStream.toString();
        assertTrue(output.contains("Finished round Slots for player erezlevi, current balance: 110"));
    }

    @Test
    void testOddBet_Loses() {
        String[] actions = {
            "register,erezlevi,100",
            "playSlots,erezlevi,5"
        };

        theGreatCasino.runCasino(actions);

        String output = outputStream.toString();
        assertTrue(output.contains("Finished round Slots for player erezlevi, current balance: 95"));
    }

    @Test
    void testEmptyActions_ShouldNotThrowException() {
        String[] actions = {};
        
        assertDoesNotThrow(() -> {
            theGreatCasino.runCasino(actions);
        });
    }

    @Test
    void testNullActions_ShouldNotThrowException() {
        assertDoesNotThrow(() -> {
            theGreatCasino.runCasino(null);
        });
    }

    @Test
    void testZeroBalance_ShouldWork() {
        String[] actions = {
            "register,erezlevi,0"
        };

        assertDoesNotThrow(() -> {
            theGreatCasino.runCasino(actions);
        });
    }

    @ParameterizedTest
    @MethodSource("provideInvalidActions")
    void testInvalidActions_ShouldThrowException(String[] actions, String expectedMessage) {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            theGreatCasino.runCasino(actions);
        });

        assertTrue(exception.getMessage().contains("Failed to process action"));
        assertTrue(exception.getCause() instanceof IllegalArgumentException);
        if (expectedMessage != null) {
            assertTrue(exception.getCause().getMessage().contains(expectedMessage));
        }
    }

    static Stream<Arguments> provideInvalidActions() {
        return Stream.of(
            Arguments.of(new String[]{"register,erezlevi"}, "requires an amount"),
            Arguments.of(new String[]{"register"}, "Invalid action format"),
            Arguments.of(new String[]{"register,erezlevi,100", "unknownCommand,erezlevi,50"}, "Unknown command"),
            Arguments.of(new String[]{"register,erezlevi,100", "withdraw,erezlevi,150"}, "Insufficient balance")
        );
    }

    @Test
    void testDecimalAmount_ShouldWork() {
        String[] actions = {
            "register,erezlevi,100.50",
            "deposit,erezlevi,10.25",
            "playSlots,erezlevi,5.50"
        };

        assertDoesNotThrow(() -> {
            theGreatCasino.runCasino(actions);
        });

        String output = outputStream.toString();
        assertTrue(output.contains("Slots validation passed"));
    }

    @Test
    void testActionWithSpaces_ShouldWork() {
        String[] actions = {
            "register , erezlevi , 100",
            "deposit , erezlevi , 10"
        };

        assertDoesNotThrow(() -> {
            theGreatCasino.runCasino(actions);
        });
    }

    @Test
    void testNullActionInArray_ShouldSkip() {
        String[] actions = {
            "register,erezlevi,100",
            null,
            "deposit,erezlevi,10"
        };

        assertDoesNotThrow(() -> {
            theGreatCasino.runCasino(actions);
        });
    }

    @Test
    void testEmptyActionInArray_ShouldSkip() {
        String[] actions = {
            "register,erezlevi,100",
            "",
            "   ",
            "deposit,erezlevi,10"
        };

        assertDoesNotThrow(() -> {
            theGreatCasino.runCasino(actions);
        });
    }

    @Test
    void testInvalidAmountFormat_ShouldThrowException() {
        String[] actions = {
            "register,erezlevi,abc"
        };

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            theGreatCasino.runCasino(actions);
        });

        assertTrue(exception.getMessage().contains("Failed to process action"));
        assertTrue(exception.getCause() instanceof IllegalArgumentException);
        assertTrue(exception.getCause().getMessage().contains("Invalid amount format"));
    }

    @Test
    void testBetZero_ShouldThrowException() {
        String[] actions = {
            "register,erezlevi,100",
            "playSlots,erezlevi,0"
        };

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            theGreatCasino.runCasino(actions);
        });

        assertTrue(exception.getMessage().contains("Failed to process action"));
    }

    @Test
    void testPlayerNotFound_ShouldThrowException() {
        String[] actions = {
            "deposit,nonexistent,100"
        };

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            theGreatCasino.runCasino(actions);
        });

        assertTrue(exception.getMessage().contains("Failed to process action"));
        assertTrue(exception.getCause() instanceof IllegalArgumentException);
        assertTrue(exception.getCause().getMessage().contains("not found"));
    }


    @Test
    void testBetExactBalance_ShouldWork() {
        String[] actions = {
            "register,erezlevi,100",
            "playSlots,erezlevi,100"
        };

        assertDoesNotThrow(() -> {
            theGreatCasino.runCasino(actions);
        });

        String output = outputStream.toString();
        assertTrue(output.contains("Slots validation passed"));
    }
}
