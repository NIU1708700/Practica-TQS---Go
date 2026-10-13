package com.go.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ChineseScoringTest {

    @Mock
    private Board board;

    private ChineseScoring scoring;

    @BeforeEach
    void setUp() {
        scoring = new ChineseScoring(7.5);
    }

    @Test
    void shouldCalculateScoresFromBoard() {
        // Simula aquí las respuestas de Board que use calculate()
        when(board.count(Color.Black)).thenReturn(10);
        when(board.count(Color.White)).thenReturn(8);

        Map<Color, Double> scores = scoring.calculate(board);

        // Comprueba los resultados esperados según las reglas que implementes
        assertEquals(/* puntuación esperada */, scores.get(Color.Black));
        assertEquals(/* puntuación esperada */, scores.get(Color.White));
    }
}