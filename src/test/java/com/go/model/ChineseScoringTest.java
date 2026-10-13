package com.go.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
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

    @Nested
    @DisplayName("calculate(Board)")
    class Calculate {

        @Test
        void emptyBoard_onlyWhiteHasKomi() {
        }

        @Test
        void stonesOnBoard_areCountedForEachColor() {
        }

        @Test
        void territorySurroundedByOneColor_countsForThatColor() {
        }

        @Test
        void territoryTouchingBothColors_countsForNobody() {
        }

        @Test
        void komi_isAddedToWhiteScore() {
        }
    }

}
