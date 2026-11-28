package com.go.model;

// Color of a stone and of each player
public enum Color {
    Black,
    White;

    // The other player's color (used to switch turns and to find enemy stones)
    public Color opposite() {
        return this == Black ?  White : Black;
    }
}
