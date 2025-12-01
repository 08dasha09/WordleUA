package org.example.wordleua.controllers;

import lombok.AllArgsConstructor;
import org.example.wordleua.security.domain.models.User;
import org.example.wordleua.services.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@AllArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/profile")
    public String userProfile(Authentication authentication, Model model) {
        if (authentication != null && authentication.isAuthenticated()) {
            User user = userService.getCurrentUser();

            model.addAttribute("username", user.getUsername());
            model.addAttribute("score", user.getScore());

            return "profile";
        }

        return "redirect:/login";
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).build();
        }
        User user = userService.getCurrentUser();
        Map<String, Object> response = new HashMap<>();
        response.put("username", user.getUsername());
        response.put("score", user.getScore());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/leaderboard")
    public ResponseEntity<?> getLeaderboard() {
        return ResponseEntity.ok(userService.getTopUsers());
    }
}
