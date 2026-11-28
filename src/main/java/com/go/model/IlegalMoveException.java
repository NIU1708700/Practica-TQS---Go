package com.go.model;

// Thrown by Rules when a move breaks a rule of Go (outside, occupied, suicide or ko)
public class IlegalMoveException extends RuntimeException {

    public IlegalMoveException(String message) {
        super(message);
    }
}

