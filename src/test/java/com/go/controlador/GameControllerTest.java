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
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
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

    @Nested
    @DisplayName("onPass()")
    class OnPass {

        @Test
        void firstPass_showsTheNextTurn() {
            when(game.isGameOver()).thenReturn(false);
            when(game.getTurn()).thenReturn(Color.White);

            view.getListener().onPass();

            verify(game).pass();
            assertEquals(List.of(Color.White), view.getTurns());
            assertFalse(view.isGameOverShown());
        }

        @Test
        void secondPass_showsWinnerAndScore() {
            Map<Color, Double> score = Map.of(Color.Black, 10.0, Color.White, 15.5);
            when(game.isGameOver()).thenReturn(true);
            when(game.getWinner()).thenReturn(Color.White);
            when(game.getScore()).thenReturn(score);

            view.getListener().onPass();

            assertTrue(view.isGameOverShown());
            assertEquals(Color.White, view.getWinner());
            assertEquals(score, view.getScore());
        }

        @Test
        void secondPass_tie_showsNoWinner() {
            Map<Color, Double> score = Map.of(Color.Black, 7.5, Color.White, 7.5);
            when(game.isGameOver()).thenReturn(true);
            when(game.getWinner()).thenReturn(null);
            when(game.getScore()).thenReturn(score);

            view.getListener().onPass();

            assertTrue(view.isGameOverShown());
            assertNull(view.getWinner());
        }

        @Test
        void passAfterGameOver_showsMessage() {
            doThrow(new IllegalStateException("Game is over.")).when(game).pass();

            view.getListener().onPass();

            assertEquals(List.of("Game is over."), view.getMessages());
            assertFalse(view.isGameOverShown());
        }
    }

    @Nested
    @DisplayName("onResign()")
    class OnResign {

        @Test
        void resign_showsTheOtherPlayerAsWinner() {
            when(game.getWinner()).thenReturn(Color.Black);

            view.getListener().onResign();

            verify(game).resign();
            assertTrue(view.isGameOverShown());
            assertEquals(Color.Black, view.getWinner());
        }

        @Test
        void resign_doesNotCalculateTheScore() {
            when(game.getWinner()).thenReturn(Color.Black);

            view.getListener().onResign();

            verify(game, never()).getScore();
            assertTrue(view.getScore().isEmpty());
        }

        @Test
        void resignAfterGameOver_showsMessage() {
            doThrow(new IllegalStateException("Game is over.")).when(game).resign();

            view.getListener().onResign();

            assertEquals(List.of("Game is over."), view.getMessages());
            assertFalse(view.isGameOverShown());
        }
    }
}
