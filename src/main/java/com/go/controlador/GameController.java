package com.go.controlador;

import com.go.model.Game;
import com.go.model.IlegalMoveException;
import com.go.model.Position;
import com.go.vista.GameListener;
import com.go.vista.GameView;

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
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public void onResign() {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
