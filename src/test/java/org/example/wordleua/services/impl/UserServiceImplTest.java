package org.example.wordleua.services.impl;

import org.example.wordleua.security.domain.models.User;
import org.example.wordleua.security.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    private UserServiceImpl userService;
    private User testUser;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl(userRepository);
        testUser = new User();
        testUser.setUsername("testUser");
        testUser.setScore(1000);

        SecurityContextHolder.setContext(securityContext);
    }

    @Test
    void getCurrentUser_WithValidUser_ReturnsUser() {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("testUser");
        when(userRepository.findByUsername("testUser")).thenReturn(Optional.of(testUser));

        User result = userService.getCurrentUser();

        assertEquals(testUser, result);
        verify(userRepository).findByUsername("testUser");
    }

    @Test
    void getCurrentUser_WithNonExistentUser_ThrowsException() {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("nonExistentUser");
        when(userRepository.findByUsername("nonExistentUser")).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class, () -> userService.getCurrentUser());
    }

    @Test
    void getTopUsers_ReturnsUsersOrderedByScoreDesc() {
        User user1 = new User();
        user1.setUsername("user1");
        user1.setScore(1500);

        User user2 = new User();
        user2.setUsername("user2");
        user2.setScore(1200);

        User user3 = new User();
        user3.setUsername("user3");
        user3.setScore(800);

        List<User> expectedUsers = Arrays.asList(user1, user2, user3);
        when(userRepository.findAllByOrderByScoreDesc()).thenReturn(expectedUsers);

        List<User> result = userService.getTopUsers();

        assertEquals(3, result.size());
        assertEquals("user1", result.get(0).getUsername());
        assertEquals(1500, result.get(0).getScore());
        assertEquals("user2", result.get(1).getUsername());
        assertEquals("user3", result.get(2).getUsername());
        verify(userRepository).findAllByOrderByScoreDesc();
    }

    @Test
    void addScoreForWin_WithMinimumAttemptsAndNoHints_ReturnsMaximumPoints() {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("testUser");
        when(userRepository.findByUsername("testUser")).thenReturn(Optional.of(testUser));

        int points = userService.addScoreForWin(1, 0);

        assertEquals(6000, points);
        assertEquals(7000, testUser.getScore());
        verify(userRepository).save(testUser);
    }

    @Test
    void addScoreForWin_WithMaximumAttemptsAndNoHints_ReturnsMinimumWinPoints() {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("testUser");
        when(userRepository.findByUsername("testUser")).thenReturn(Optional.of(testUser));

        int points = userService.addScoreForWin(6, 0);

        assertEquals(1000, points);
        assertEquals(2000, testUser.getScore());
        verify(userRepository).save(testUser);
    }

    @Test
    void addScoreForWin_WithHints_AppliesPenalty() {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("testUser");
        when(userRepository.findByUsername("testUser")).thenReturn(Optional.of(testUser));

        int points = userService.addScoreForWin(3, 2);

        int expectedBasePoints = 1000 * (6 - 3 + 1);
        int expectedPenalty = 2 * 500;
        int expectedPoints = Math.max(0, expectedBasePoints - expectedPenalty);

        assertEquals(expectedPoints, points);
        assertEquals(1000 + expectedPoints, testUser.getScore());
        verify(userRepository).save(testUser);
    }

    @Test
    void addScoreForWin_WithHighPenalty_ReturnsZeroPoints() {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("testUser");
        when(userRepository.findByUsername("testUser")).thenReturn(Optional.of(testUser));

        int points = userService.addScoreForWin(6, 3);

        int expectedBasePoints = 1000;
        int expectedPenalty = 3 * 500;
        int expectedPoints = Math.max(0, expectedBasePoints - expectedPenalty);

        assertEquals(0, points);
        assertEquals(1000, testUser.getScore());
        verify(userRepository).save(testUser);
    }

    @Test
    void addScoreForWin_WithInvalidAttempts_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> userService.addScoreForWin(0, 0));
        assertThrows(IllegalArgumentException.class, () -> userService.addScoreForWin(7, 0));
    }

    @Test
    void applyLosePenalty_WithSufficientScore_DeductsPenalty() {
        testUser.setScore(1000);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("testUser");
        when(userRepository.findByUsername("testUser")).thenReturn(Optional.of(testUser));

        int deducted = userService.applyLosePenalty();

        assertEquals(500, deducted);
        assertEquals(500, testUser.getScore());
        verify(userRepository).save(testUser);
    }

    @Test
    void applyLosePenalty_WithLowScore_DeductsOnlyAvailableScore() {
        testUser.setScore(300);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("testUser");
        when(userRepository.findByUsername("testUser")).thenReturn(Optional.of(testUser));

        int deducted = userService.applyLosePenalty();

        assertEquals(300, deducted);
        assertEquals(0, testUser.getScore());
        verify(userRepository).save(testUser);
    }

    @Test
    void applyLosePenalty_WithZeroScore_DeductsZero() {
        testUser.setScore(0);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("testUser");
        when(userRepository.findByUsername("testUser")).thenReturn(Optional.of(testUser));

        int deducted = userService.applyLosePenalty();

        assertEquals(0, deducted);
        assertEquals(0, testUser.getScore());
        verify(userRepository).save(testUser);
    }
}