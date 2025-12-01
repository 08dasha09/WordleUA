package org.example.wordleua.services.impl;

import lombok.extern.slf4j.Slf4j;
import org.example.wordleua.domain.models.Word;
import org.example.wordleua.repositories.WordsRepository;
import org.example.wordleua.services.DataInitializer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class DataInitializerImpl implements DataInitializer {

    @Value("${file.word.url}")
    private String filePath;

    private final WordsRepository repository;

    @Autowired
    public DataInitializerImpl(WordsRepository repository){
        this.repository = repository;
    }

    @Override
    public void initWords() {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(filePath), StandardCharsets.UTF_8))) {

            List<Word> words = new ArrayList<>();
            String word;
            while ((word = reader.readLine()) != null) {
                words.add(new Word(null, word));
            }
            repository.saveAll(words);
            log.info("Words initialized successfully");
        } catch (IOException e) {
            log.error("ERROR with init, message: {}", String.valueOf(e));
        }
    }
}
