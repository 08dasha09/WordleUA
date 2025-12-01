package org.example.wordleua.services.impl;

import lombok.AllArgsConstructor;
import org.example.wordleua.security.domain.models.User;
import org.example.wordleua.security.repositories.UserRepository;
import org.example.wordleua.services.UserService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    private static final int MAX_ATTEMPTS = 6;
    private static final int BASE_SCORE = 1000;
    private static final int HINT_PENALTY = 500;
    private static final int LOSE_PENALTY = 500;

    public User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("The authenticated user was not found in the database."));
    }

    public List<User> getTopUsers() {
        return userRepository.findAllByOrderByScoreDesc();
    }

    @Transactional
    public int addScoreForWin(int attemptsUsed, int hintsUsed) {
        if (attemptsUsed < 1 || attemptsUsed > MAX_ATTEMPTS) {
            throw new IllegalArgumentException("Неправильна кількість спроб.");
        }

        int pointsMultiplier = MAX_ATTEMPTS - attemptsUsed + 1;
        int basePoints = BASE_SCORE * pointsMultiplier;

        int penalty = hintsUsed * HINT_PENALTY;

        int newPoints = Math.max(0, basePoints - penalty);

        User user = getCurrentUser();
        user.setScore(user.getScore() + newPoints);
        userRepository.save(user);

        return newPoints;
    }

    @Transactional
    public int applyLosePenalty() {
        User user = getCurrentUser();

        int newScore = Math.max(0, user.getScore() - LOSE_PENALTY);
        int deducted = user.getScore() - newScore;

        user.setScore(newScore);
        userRepository.save(user);

        return deducted;
    }
}