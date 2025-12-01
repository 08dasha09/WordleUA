package org.example.wordleua.controllers;

import lombok.extern.slf4j.Slf4j;
import org.example.wordleua.domain.dto.GameStatus;
import org.example.wordleua.domain.enums.Status;
import org.example.wordleua.services.GameService;
import org.example.wordleua.services.UserService;
import org.example.wordleua.services.WordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/game")
public class GameController {

    private final GameService gameService;
    private final WordService wordService;
    private final UserService userService;

    @Autowired
    public GameController(GameService gameService, WordService wordService, UserService userService) {
        this.gameService = gameService;
        this.wordService = wordService;
        this.userService = userService;
    }

    @PostMapping("/start")
    public ResponseEntity<?> startNewGame() {
        try {
            String randomWord = wordService.getRandomWord();
            gameService.startNewGame(randomWord);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "New game started");
            response.put("attemptsLeft", gameService.getAttemptsLeft());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error starting new game", e);
            return ResponseEntity.badRequest().body("Error starting game: " + e.getMessage());
        }
    }

    @PostMapping("/guess")
    public ResponseEntity<?> makeGuess(@RequestParam String word) {
        try {
            GameStatus gameStatus = gameService.makeGuess(word);

            Map<String, Object> response = new HashMap<>();
            response.put("correctLetters", gameStatus.getCorrectLetters());
            response.put("status", gameStatus.getStatus());
            response.put("attemptsLeft", gameService.getAttemptsLeft());

            if (gameStatus.getStatus() != Status.CONTINUE) {

                if (gameStatus.getStatus() == Status.WIN) {

                    int attemptsTotalUsed = 6 - gameService.getAttemptsLeft();
                    int hintsUsed = gameService.getHintsUsed();

                    int pointsEarned = userService.addScoreForWin(attemptsTotalUsed, hintsUsed);

                    response.put("pointsEarned", pointsEarned);
                    response.put("totalScore", userService.getCurrentUser().getScore());

                } else if (gameStatus.getStatus() == Status.LOSE) {

                    int deductedScore = userService.applyLosePenalty();
                    response.put("deductedScore", deductedScore);
                    response.put("totalScore", userService.getCurrentUser().getScore());
                }

                response.put("message", getGameEndMessage(gameStatus.getStatus()));
                response.put("targetWord", gameService.getTargetWord());
            }

            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            log.error("Error processing guess", e);
            return ResponseEntity.internalServerError().body("Error processing guess");
        }
    }

    @GetMapping("/status")
    public ResponseEntity<?> getGameStatus() {
        try {
            Map<String, Object> response = new HashMap<>();
            response.put("gameActive", gameService.isGameActive());
            response.put("attemptsLeft", gameService.getAttemptsLeft());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error getting game status", e);
            return ResponseEntity.internalServerError().body("Error getting game status");
        }
    }
    @PostMapping("/hint")
    public ResponseEntity<?> getHint() {
        try {
            String revealedMask = gameService.getHint();

            Map<String, Object> response = new HashMap<>();
            response.put("revealedMask", revealedMask);
            response.put("hintsUsed", gameService.getHintsUsed());

            return ResponseEntity.ok(response);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            log.error("Error getting hint", e);
            return ResponseEntity.internalServerError().body("Error getting hint");
        }
    }


    private String getGameEndMessage(Status status) {
        return switch (status) {
            case WIN -> "Congratulations! You won!";
            case LOSE -> "Game over! Better luck next time!";
            default -> "Game in progress";
        };
    }
}
