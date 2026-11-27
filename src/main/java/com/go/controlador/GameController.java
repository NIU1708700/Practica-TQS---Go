package com.go.controlador;

import com.go.model.Game;
import com.go.model.IlegalMoveException;
import com.go.model.Position;
import com.go.vista.GameListener;
import com.go.vista.GameView;

import java.util.Map;

public class GameController implements GameListener {
    private final Game game;
    private final GameView view;

    public GameController(Game game, GameView view) {
        assert game != null;
        assert view != null;

        this.game = game;
        this.view = view;
        view.setListener(this);
    }

    public void start() {
        view.showBoard(game.getBoard());
        view.showTurn(game.getTurn());
    }

    @Override
    public void onMove(Position position) {
        assert position != null;

        try {
            game.play(position);
        } catch (IlegalMoveException | IllegalStateException e) {
            view.showMessage(e.getMessage());
            return;
        }
        view.showBoard(game.getBoard());
        view.showTurn(game.getTurn());
    }

    @Override
    public void onPass() {
        try {
            game.pass();
        } catch (IllegalStateException e) {
            view.showMessage(e.getMessage());
            return;
        }

        if (game.isGameOver()) {
            view.showGameOver(game.getWinner(), game.getScore());
        } else {
            view.showTurn(game.getTurn());
        }
    }

    // A resignation ends the game without counting points
    @Override
    public void onResign() {
        try {
            game.resign();
        } catch (IllegalStateException e) {
            view.showMessage(e.getMessage());
            return;
        }
        view.showGameOver(game.getWinner(), Map.of());
    }
}
