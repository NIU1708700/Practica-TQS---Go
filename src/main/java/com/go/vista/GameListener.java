package com.go.vista;

import com.go.model.Position;

// User actions that the view forwards to the controller
public interface GameListener {

    // The user clicked an intersection
    void onMove(Position position);

    // The user pressed "Pass"
    void onPass();

    // The user pressed "Resign"
    void onResign();
}
