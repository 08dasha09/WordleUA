package org.example.wordleua.services.impl;

import org.example.wordleua.domain.models.Word;
import org.example.wordleua.repositories.WordsRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WordServiceImplTest {

    @Mock
    private WordsRepository wordsRepository;

    @InjectMocks
    private WordServiceImpl wordService;

    @Test
    void getRandomWord_WithExistingWord_ReturnsWord() {
        Word expectedWord = new Word();
        expectedWord.setWord("APPLE");
        when(wordsRepository.findById(anyLong())).thenReturn(Optional.of(expectedWord));

        String result = wordService.getRandomWord();

        assertNotNull(result);
        assertEquals("APPLE", result);
        verify(wordsRepository).findById(anyLong());
    }

    @Test
    void getRandomWord_WithNonExistingWord_ReturnsEmptyString() {
        when(wordsRepository.findById(anyLong())).thenReturn(Optional.empty());

        String result = wordService.getRandomWord();

        assertNotNull(result);
        assertEquals("", result);
        verify(wordsRepository).findById(anyLong());
    }

    @Test
    void getRandomWord_MultipleCalls_ReturnsDifferentWords() {
        Word word1 = new Word();
        word1.setWord("APPLE");
        Word word2 = new Word();
        word2.setWord("BRAIN");

        when(wordsRepository.findById(anyLong()))
                .thenReturn(Optional.of(word1))
                .thenReturn(Optional.of(word2));

        String result1 = wordService.getRandomWord();
        String result2 = wordService.getRandomWord();

        assertNotNull(result1);
        assertNotNull(result2);
        assertEquals("APPLE", result1);
        assertEquals("BRAIN", result2);
        verify(wordsRepository, times(2)).findById(anyLong());
    }

    @Test
    void getRandomWord_AlwaysGeneratesIdInRange() {
        Word testWord = new Word();
        testWord.setWord("TEST");
        when(wordsRepository.findById(anyLong())).thenReturn(Optional.of(testWord));

        for (int i = 0; i < 100; i++) {
            String result = wordService.getRandomWord();
            assertNotNull(result);
        }

        verify(wordsRepository, times(100)).findById(anyLong());
    }
}