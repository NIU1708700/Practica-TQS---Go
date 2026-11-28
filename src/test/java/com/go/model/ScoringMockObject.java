package com.go.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// Hand-written mock object of Scoring.
// - calculate() returns the score the test has set with setResult().
// - It keeps the boards it has been called with, to check the delegation.
public class ScoringMockObject extends Scoring {

    // Default value: empty board, only White has komi (as in BoardTest).
    private Map<Color, Double> result = Map.of(Color.Black, 0.0, Color.White, 7.5);
    private final List<Board> calls = new ArrayList<>();

    // The komi is kept by Scoring; the mock does not need its own copy.
    public ScoringMockObject(double komi) {
        super(komi);
    }

    // What calculate() will return from now on.
    public void setResult(Map<Color, Double> result) {
        assert result != null;
        this.result = result;
    }

    // It calculates nothing: it records the board received and returns the configured result.
    @Override
    public Map<Color, Double> calculate(Board board) {
        calls.add(board);
        return result;
    }

    // Number of times calculate() has been called.
    public int getCalls() {
        return calls.size();
    }

    // Last board received (null if it has never been called).
    public Board getLastBoard() {
        return calls.isEmpty() ? null : calls.get(calls.size() - 1);
    }

    // true if any call received exactly that board (same instance).
    public boolean wasCalledWith(Board board) {
        for (Board b : calls) {
            if (b == board) return true;
        }
        return false;
    }
}
