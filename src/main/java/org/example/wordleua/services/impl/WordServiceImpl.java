package org.example.wordleua.services.impl;

import org.example.wordleua.domain.models.Word;
import org.example.wordleua.repositories.WordsRepository;
import org.example.wordleua.services.WordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Random;

@Service
public class WordServiceImpl implements WordService {

    private final WordsRepository repository;

    @Autowired
    public WordServiceImpl(WordsRepository repository){
        this.repository = repository;
    }

    @Override
    public String getRandomWord() {
        Random random = new Random();

        Long wordId = (long) random.nextInt(100) + 1;

        Optional<Word> foundWord = repository.findById(wordId);

        return foundWord.isPresent() ? foundWord.get().getWord() : "";

    }
}
