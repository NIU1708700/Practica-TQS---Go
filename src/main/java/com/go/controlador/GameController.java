package com.go.controlador;

import com.go.model.Game;
import com.go.model.Position;
import com.go.vista.GameListener;
import com.go.vista.GameView;

public class GameController implements GameListener {
    private final Game game;
    private final GameView view;

    public GameController(Game game, GameView view) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public void start() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public void onMove(Position position) {
        throw new UnsupportedOperationException("Not implemented yet");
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
