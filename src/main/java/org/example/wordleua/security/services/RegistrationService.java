package org.example.wordleua.security.services;

import org.example.wordleua.repositories.WordsRepository;
import org.example.wordleua.security.domain.models.User;
import org.example.wordleua.security.repositories.UserRepository;
import org.example.wordleua.services.DataInitializer;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class RegistrationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private final DataInitializer dataInitializer;
    private final WordsRepository wordsRepository;


    public RegistrationService(UserRepository userRepository, PasswordEncoder passwordEncoder, DataInitializer dataInitializer, WordsRepository wordsRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.dataInitializer = dataInitializer;
        this.wordsRepository = wordsRepository;
    }

    public void registerNewUser(String username, String rawPassword) throws IllegalArgumentException {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Користувач з таким логином вже є.");
        }

        String encodedPassword = passwordEncoder.encode(rawPassword);

        if (wordsRepository.count() == 0) {
            dataInitializer.initWords();
        }

        User user = new User(username, encodedPassword);
        userRepository.save(user);
    }
}
