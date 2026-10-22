package com.go.model;

public enum Color {
    Black,
    White;

    public Color opposite() {
        return this == Black ?  White : Black;
    }
}
