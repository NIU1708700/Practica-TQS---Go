package com.go.controlador;

import com.go.model.Board;
import com.go.model.Color;
import com.go.model.Game;
import com.go.model.IlegalMoveException;
import com.go.model.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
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

    @Nested
    @DisplayName("onMove(Position)")
    class OnMove {

        @Test
        void validMove_isPlayedInTheGame() {
            Position pos = new Position(3, 3);

            view.getListener().onMove(pos);

            verify(game).play(pos);
        }

        @Test
        void validMove_showsNewBoardAndTurn() {
            Board next = mock(Board.class);
            when(game.getBoard()).thenReturn(next);
            when(game.getTurn()).thenReturn(Color.White);

            view.getListener().onMove(new Position(3, 3));

            assertSame(next, view.getBoards().get(0));
            assertEquals(Color.White, view.getTurns().get(0));
            assertTrue(view.getMessages().isEmpty());
        }

        @Test
        void illegalMove_showsMessageAndKeepsBoard() {
            Position pos = new Position(3, 3);
            doThrow(new IlegalMoveException("Ko: the position would repeat")).when(game).play(pos);

            view.getListener().onMove(pos);

            assertEquals(List.of("Ko: the position would repeat"), view.getMessages());
            assertTrue(view.getBoards().isEmpty());
        }

        @Test
        void moveAfterGameOver_showsMessage() {
            Position pos = new Position(3, 3);
            doThrow(new IllegalStateException("Game is over.")).when(game).play(pos);

            view.getListener().onMove(pos);

            assertEquals(List.of("Game is over."), view.getMessages());
            assertTrue(view.getBoards().isEmpty());
        }

        @Test
        void nullPosition_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> view.getListener().onMove(null));
        }
    }
}
