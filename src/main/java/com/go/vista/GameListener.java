package com.go.vista;

import com.go.model.Position;

// User actions that the view forwards to the controller
public interface GameListener {

    void onMove(Position position);

    void onPass();

    void onResign();
}
