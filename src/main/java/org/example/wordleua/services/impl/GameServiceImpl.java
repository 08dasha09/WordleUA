package org.example.wordleua.services.impl;

import lombok.extern.slf4j.Slf4j;
import org.example.wordleua.domain.dto.GameStatus;
import org.example.wordleua.services.GameService;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Service;
import org.example.wordleua.domain.enums.Status;
import org.springframework.web.context.annotation.SessionScope;

@Service
@Slf4j
@SessionScope(proxyMode = ScopedProxyMode.TARGET_CLASS)
public class GameServiceImpl implements GameService {

    private static final int MAX_ATTEMPTS = 6;
    private static final int WORD_LENGTH = 5;
    private static final int MAX_HINTS = 3;
    private int hintsUsed;
    private String revealedWordMask;

    private String targetWord;
    private int attemptsLeft;
    private boolean gameActive;


    @Override
    public void startNewGame(String targetWord) {

        if (targetWord == null || targetWord.length() != WORD_LENGTH) {
            throw new IllegalArgumentException("Target word must be exactly " + WORD_LENGTH + " characters long");
        }
        this.targetWord = targetWord.toUpperCase();
        this.attemptsLeft = MAX_ATTEMPTS;
        this.gameActive = true;

        this.hintsUsed = 0;
        this.revealedWordMask = "-".repeat(WORD_LENGTH);

        log.info("Started new game with target word: {}", this.targetWord);
    }

    @Override
    public String getHint() {
        validateGameState();

        if (hintsUsed >= MAX_HINTS) {
            throw new IllegalStateException("You have used the maximum number of hints. (" + MAX_HINTS + ").");
        }

        int nextIndexToReveal = revealedWordMask.indexOf('-');
        if (nextIndexToReveal == -1) {
            throw new IllegalStateException("All letters are already open.");
        }

        char nextLetter = targetWord.charAt(nextIndexToReveal);

        this.revealedWordMask = this.revealedWordMask.substring(0, nextIndexToReveal)
                + nextLetter
                + this.revealedWordMask.substring(nextIndexToReveal + 1);

        this.hintsUsed++;
        log.info("Hint used. Mask: {}", revealedWordMask);

        return revealedWordMask;
    }

    @Override
    public int getHintsUsed() {
        return hintsUsed;
    }

    @Override
    public GameStatus makeGuess(String guess) {
        validateGameState();
        validateGuess(guess);

        guess = guess.toUpperCase();
        String feedback = checkGuess(guess);
        attemptsLeft--;

        Status status = determineGameStatus(feedback);
        if (status != Status.CONTINUE) {
            gameActive = false;
        }

        log.debug("Guess: '{}', Feedback: '{}', Attempts left: {}, Status: {}",
                guess, feedback, attemptsLeft, status);

        return new GameStatus(feedback, status);
    }

    @Override
    public boolean isGameActive() {
        return gameActive;
    }

    @Override
    public int getAttemptsLeft() {
        return attemptsLeft;
    }
    @Override
    public String getTargetWord() {
        return targetWord;
    }

    private void validateGameState() {
        if (!gameActive) {
            throw new IllegalStateException("Game is not active. Start a new game first.");
        }
        if (targetWord == null) {
            throw new IllegalStateException("Target word is not set. Start a new game first.");
        }
    }

    private void validateGuess(String guess) {
        if (guess == null || guess.length() != WORD_LENGTH) {
            throw new IllegalArgumentException("Guess must be exactly " + WORD_LENGTH + " characters long");
        }
        if (!guess.matches("[A-Za-zА-Яа-яІіЇїЄє]+")) {
            throw new IllegalArgumentException("Guess must contain only letters");
        }
    }

    private String checkGuess(String guess) {
        char[] result = new char[WORD_LENGTH];

        boolean[] targetUsed = new boolean[WORD_LENGTH];
        boolean[] guessUsed = new boolean[WORD_LENGTH];

        for (int i = 0; i < WORD_LENGTH; i++) {
            if (guess.charAt(i) == targetWord.charAt(i)) {
                result[i] = 'G';
                targetUsed[i] = true;
                guessUsed[i] = true;
            }
        }

        for (int i = 0; i < WORD_LENGTH; i++) {
            if (guessUsed[i]) continue;

            char currentChar = guess.charAt(i);

            for (int j = 0; j < WORD_LENGTH; j++) {
                if (!targetUsed[j] && targetWord.charAt(j) == currentChar) {
                    result[i] = 'Y';
                    targetUsed[j] = true;
                    guessUsed[i] = true;
                    break;
                }
            }

            if (!guessUsed[i]) {
                result[i] = 'X';
            }
        }

        return new String(result);
    }

    private Status determineGameStatus(String feedback) {
        if (feedback.equals("GGGGG")) {
            return Status.WIN;
        } else if (attemptsLeft == 0) {
            return Status.LOSE;
        } else {
            return Status.CONTINUE;
        }
    }
}
