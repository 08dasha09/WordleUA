package org.example.wordleua.services;

import org.example.wordleua.security.domain.models.User;

import java.util.List;

public interface UserService {

    User getCurrentUser();
    List<User> getTopUsers();
    int addScoreForWin(int attemptsUsed, int hintsUsed);
    int applyLosePenalty();
}
