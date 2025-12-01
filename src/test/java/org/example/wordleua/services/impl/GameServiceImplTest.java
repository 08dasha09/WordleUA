package org.example.wordleua.services.impl;

import org.example.wordleua.domain.dto.GameStatus;
import org.example.wordleua.domain.enums.Status;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class GameServiceImplTest {

    private GameServiceImpl gameService;
    private final String VALID_WORD = "APPLE";
    private final String ANOTHER_VALID_WORD = "BRAIN";

    @BeforeEach
    void setUp() {
        gameService = new GameServiceImpl();
    }

    @Test
    void startNewGame_WithValidWord_InitializesGameState() {
        gameService.startNewGame(VALID_WORD);

        assertEquals(VALID_WORD.toUpperCase(), gameService.getTargetWord());
        assertEquals(6, gameService.getAttemptsLeft());
        assertTrue(gameService.isGameActive());
        assertEquals(0, gameService.getHintsUsed());
    }

    @Test
    void startNewGame_WithNullWord_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> gameService.startNewGame(null));
    }

    @Test
    void startNewGame_WithInvalidLengthWord_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> gameService.startNewGame("SHOT"));
        assertThrows(IllegalArgumentException.class, () -> gameService.startNewGame("VERYLONG"));
    }

    @Test
    void getHint_FirstTime_RevealsFirstLetter() {
        gameService.startNewGame(VALID_WORD);

        String hint = gameService.getHint();

        assertEquals("A----", hint);
        assertEquals(1, gameService.getHintsUsed());
    }

    @Test
    void getHint_MultipleTimes_RevealsLettersInOrder() {
        gameService.startNewGame(VALID_WORD);

        String hint1 = gameService.getHint();
        String hint2 = gameService.getHint();

        assertEquals("A----", hint1);
        assertEquals("AP---", hint2);
        assertEquals(2, gameService.getHintsUsed());
    }

    @Test
    void getHint_AfterMaxHints_ThrowsException() {
        gameService.startNewGame(VALID_WORD);

        for (int i = 0; i < 3; i++) {
            gameService.getHint();
        }

        assertThrows(IllegalStateException.class, () -> gameService.getHint());
    }

    @Test
    void getHint_WhenAllLettersRevealed_ThrowsException() {
        gameService.startNewGame("AAAAA");

        for (int i = 0; i < 3; i++) {
            gameService.getHint();
        }

        assertThrows(IllegalStateException.class, () -> gameService.getHint());
    }

    @Test
    void getHint_WithoutActiveGame_ThrowsException() {
        assertThrows(IllegalStateException.class, () -> gameService.getHint());
    }

    @Test
    void makeGuess_CorrectGuess_ReturnsWinStatus() {
        gameService.startNewGame(VALID_WORD);

        GameStatus result = gameService.makeGuess(VALID_WORD);

        assertEquals("GGGGG", result.getCorrectLetters());
        assertEquals(Status.WIN, result.getStatus());
        assertFalse(gameService.isGameActive());
    }

    @Test
    void makeGuess_IncorrectGuess_ReturnsContinueStatus() {
        gameService.startNewGame(VALID_WORD);

        GameStatus result = gameService.makeGuess(ANOTHER_VALID_WORD);

        assertNotEquals("GGGGG", result.getCorrectLetters());
        assertEquals(Status.CONTINUE, result.getStatus());
        assertTrue(gameService.isGameActive());
        assertEquals(5, gameService.getAttemptsLeft());
    }

    @Test
    void makeGuess_LastIncorrectGuess_ReturnsLoseStatus() {
        gameService.startNewGame(VALID_WORD);

        for (int i = 0; i < 5; i++) {
            gameService.makeGuess(ANOTHER_VALID_WORD);
        }

        GameStatus result = gameService.makeGuess(ANOTHER_VALID_WORD);

        assertEquals(Status.LOSE, result.getStatus());
        assertFalse(gameService.isGameActive());
        assertEquals(0, gameService.getAttemptsLeft());
    }

    @Test
    void makeGuess_WithNullGuess_ThrowsException() {
        gameService.startNewGame(VALID_WORD);

        assertThrows(IllegalArgumentException.class, () -> gameService.makeGuess(null));
    }


    @Test
    void makeGuess_WithNonLetterCharacters_ThrowsException() {
        gameService.startNewGame(VALID_WORD);

        assertThrows(IllegalArgumentException.class, () -> gameService.makeGuess("APP1E"));
        assertThrows(IllegalArgumentException.class, () -> gameService.makeGuess("APP E"));
    }

    @Test
    void makeGuess_WithoutActiveGame_ThrowsException() {
        assertThrows(IllegalStateException.class, () -> gameService.makeGuess(VALID_WORD));
    }

    @Test
    void makeGuess_AfterGameEnd_ThrowsException() {
        gameService.startNewGame(VALID_WORD);
        gameService.makeGuess(VALID_WORD);

        assertThrows(IllegalStateException.class, () -> gameService.makeGuess(VALID_WORD));
    }

    @Test
    void checkGuess_AllCorrect_Positions() {
        gameService.startNewGame(VALID_WORD);

        GameStatus result = gameService.makeGuess(VALID_WORD);

        assertEquals("GGGGG", result.getCorrectLetters());
    }

    @Test
    void checkGuess_SomeCorrectPositionsAndSomePresent() {
        gameService.startNewGame("ABCDE");

        GameStatus result = gameService.makeGuess("ACBDE");

        assertEquals("GYYGG", result.getCorrectLetters());
    }

    @Test
    void checkGuess_AllWrong() {
        gameService.startNewGame("ABCDE");

        GameStatus result = gameService.makeGuess("FGHIJ");

        assertEquals("XXXXX", result.getCorrectLetters());
    }

    @Test
    void isGameActive_AfterStarting_ReturnsTrue() {
        gameService.startNewGame(VALID_WORD);

        assertTrue(gameService.isGameActive());
    }

    @Test
    void isGameActive_BeforeStarting_ReturnsFalse() {
        assertFalse(gameService.isGameActive());
    }

    @Test
    void getAttemptsLeft_AfterStarting_ReturnsMaxAttempts() {
        gameService.startNewGame(VALID_WORD);

        assertEquals(6, gameService.getAttemptsLeft());
    }

    @Test
    void getAttemptsLeft_AfterGuesses_DecrementsCorrectly() {
        gameService.startNewGame(VALID_WORD);

        gameService.makeGuess(ANOTHER_VALID_WORD);
        assertEquals(5, gameService.getAttemptsLeft());

        gameService.makeGuess(ANOTHER_VALID_WORD);
        assertEquals(4, gameService.getAttemptsLeft());
    }

    @Test
    void getTargetWord_AfterStarting_ReturnsUpperCase() {
        gameService.startNewGame("apple");

        assertEquals("APPLE", gameService.getTargetWord());
    }

}