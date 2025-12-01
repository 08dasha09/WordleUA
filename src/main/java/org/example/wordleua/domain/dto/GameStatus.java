package org.example.wordleua.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.wordleua.domain.enums.Status;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GameStatus {

    private String correctLetters;
    private Status status;
}
