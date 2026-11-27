package com.go.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// Mock object hecho a mano de Scoring.
// - calculate() devuelve la puntuación que el test haya configurado con setResult().
// - Guarda los boards con los que se ha llamado, para comprobar la delegación.
public class ScoringMockObject extends Scoring {

    // Valor por defecto: tablero vacío, solo White tiene komi (igual que en BoardTest).
    private Map<Color, Double> result = Map.of(Color.Black, 0.0, Color.White, 7.5);
    private final List<Board> calls = new ArrayList<>();

    // El komi lo guarda Scoring; el mock no necesita su propia copia.
    public ScoringMockObject(double komi) {
        super(komi);
    }

    // Lo que devolverá calculate() a partir de ahora.
    public void setResult(Map<Color, Double> result) {
        assert result != null;
        this.result = result;
    }

    @Override
    public Map<Color, Double> calculate(Board board) {
        calls.add(board);
        return result;
    }

    // Veces que se ha llamado a calculate().
    public int getCalls() {
        return calls.size();
    }

    // Último board recibido (null si nunca se ha llamado).
    public Board getLastBoard() {
        return calls.isEmpty() ? null : calls.get(calls.size() - 1);
    }

    // true si alguna llamada recibió exactamente ese board (misma instancia).
    public boolean wasCalledWith(Board board) {
        for (Board b : calls) {
            if (b == board) return true;
        }
        return false;
    }
}
