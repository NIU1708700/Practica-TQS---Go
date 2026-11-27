package com.go.controlador;

import com.go.model.Board;
import com.go.model.Color;
import com.go.model.Game;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GameControllerTest {

    @Mock
    private Game game;
    @Mock
    private Board board;

    private MockView view;
    private GameController controller;

    @BeforeEach
    void setUp() {
        view = new MockView();
        controller = new GameController(game, view);
    }

    @Nested
    @DisplayName("GameController(Game, GameView)")
    class Constructor {

        @Test
        void registersItselfAsTheViewListener() {
            assertSame(controller, view.getListener());
        }

        @Test
        void nullGame_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> new GameController(null, view));
        }

        @Test
        void nullView_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> new GameController(game, null));
        }
    }

    @Nested
    @DisplayName("start()")
    class Start {

        @Test
        void showsTheInitialBoardAndTurn() {
            when(game.getBoard()).thenReturn(board);
            when(game.getTurn()).thenReturn(Color.Black);

            controller.start();

            assertEquals(1, view.getBoards().size());
            assertSame(board, view.getBoards().get(0));
            assertEquals(Color.Black, view.getTurns().get(0));
        }
    }
}
