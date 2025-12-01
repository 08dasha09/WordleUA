package org.example.wordleua.services;

import org.example.wordleua.domain.dto.GameStatus;

public interface GameService {
    void startNewGame(String targetWord);
    GameStatus makeGuess(String guess);
    boolean isGameActive();
    int getAttemptsLeft();
    String getTargetWord();
    int getHintsUsed();
    String getHint();
}
