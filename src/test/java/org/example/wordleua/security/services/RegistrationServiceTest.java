package org.example.wordleua.security.services;

import org.example.wordleua.repositories.WordsRepository;
import org.example.wordleua.security.domain.models.User;
import org.example.wordleua.security.repositories.UserRepository;
import org.example.wordleua.services.DataInitializer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegistrationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private DataInitializer dataInitializer;

    @Mock
    private WordsRepository wordsRepository;

    @InjectMocks
    private RegistrationService registrationService;

    @Test
    void registerNewUser_WithNewUsername_CreatesUser() {
        String username = "newuser";
        String rawPassword = "password";
        String encodedPassword = "encodedPassword";

        when(userRepository.findByUsername(username)).thenReturn(Optional.empty());
        when(passwordEncoder.encode(rawPassword)).thenReturn(encodedPassword);
        when(wordsRepository.count()).thenReturn(10L);

        registrationService.registerNewUser(username, rawPassword);

        verify(userRepository).findByUsername(username);
        verify(passwordEncoder).encode(rawPassword);
        verify(wordsRepository).count();
        verify(dataInitializer, never()).initWords();
        verify(userRepository).save(argThat(user ->
                user.getUsername().equals(username) &&
                        user.getPassword().equals(encodedPassword)
        ));
    }

    @Test
    void registerNewUser_WithEmptyWordsDatabase_InitializesWords() {
        String username = "newuser";
        String rawPassword = "password";
        String encodedPassword = "encodedPassword";

        when(userRepository.findByUsername(username)).thenReturn(Optional.empty());
        when(passwordEncoder.encode(rawPassword)).thenReturn(encodedPassword);
        when(wordsRepository.count()).thenReturn(0L);

        registrationService.registerNewUser(username, rawPassword);

        verify(dataInitializer).initWords();
        verify(userRepository).save(any(User.class));
    }

    @Test
    void registerNewUser_WithExistingUsername_ThrowsException() {
        String username = "existinguser";
        String rawPassword = "password";
        User existingUser = new User();

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(existingUser));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> registrationService.registerNewUser(username, rawPassword)
        );

        assertEquals("Користувач з таким логином вже є.", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
        verify(passwordEncoder, never()).encode(anyString());
    }


    @Test
    void registerNewUser_VerifiesPasswordEncoding() {
        String username = "testuser";
        String rawPassword = "plainPassword";
        String encodedPassword = "encodedPassword123";

        when(userRepository.findByUsername(username)).thenReturn(Optional.empty());
        when(passwordEncoder.encode(rawPassword)).thenReturn(encodedPassword);
        when(wordsRepository.count()).thenReturn(5L);

        registrationService.registerNewUser(username, rawPassword);

        verify(passwordEncoder).encode(rawPassword);
        verify(userRepository).save(argThat(user ->
                encodedPassword.equals(user.getPassword())
        ));
    }
}