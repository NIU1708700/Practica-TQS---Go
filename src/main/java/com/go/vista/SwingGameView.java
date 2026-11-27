package com.go.vista;

import com.go.model.Board;
import com.go.model.Color;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.Map;

// Swing window: status line on top, the board in the middle, Pass and Resign buttons below
public class SwingGameView extends JFrame implements GameView {

    private final BoardPanel boardPanel;
    private final JLabel turnLabel = new JLabel();
    private final JLabel capturesLabel = new JLabel();
    private final JButton passButton = new JButton("Passar");
    private final JButton resignButton = new JButton("Abandonar");
    private GameListener listener;

    public SwingGameView(int size) {
        super("Go");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        boardPanel = new BoardPanel(size);

        JPanel status = new JPanel(new BorderLayout());
        status.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        status.add(turnLabel, BorderLayout.WEST);
        status.add(capturesLabel, BorderLayout.EAST);

        JPanel buttons = new JPanel(new FlowLayout());
        buttons.add(passButton);
        buttons.add(resignButton);
        passButton.addActionListener(e -> {
            if (listener != null) listener.onPass();
        });
        resignButton.addActionListener(e -> {
            if (listener != null) listener.onResign();
        });

        add(status, BorderLayout.NORTH);
        add(boardPanel, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
    }

    @Override
    public void setListener(GameListener listener) {
        this.listener = listener;
        boardPanel.setListener(listener);
    }

    @Override
    public void showBoard(Board board) {
        boardPanel.setBoard(board);
        capturesLabel.setText("Captures  negre: " + board.getCaptures(Color.Black)
                + "   blanc: " + board.getCaptures(Color.White));
    }

    @Override
    public void showTurn(Color turn) {
        turnLabel.setText("Torn: " + name(turn));
    }

    @Override
    public void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Jugada no vàlida", JOptionPane.WARNING_MESSAGE);
    }

    @Override
    public void showGameOver(Color winner, Map<Color, Double> score) {
        boardPanel.setPlayable(false);
        passButton.setEnabled(false);
        resignButton.setEnabled(false);

        String result = winner == null ? "Empat" : "Guanya el " + name(winner);
        if (!score.isEmpty()) {
            result += String.format("%nNegre: %.1f   Blanc: %.1f", score.get(Color.Black), score.get(Color.White));
        }
        turnLabel.setText("Partida acabada");
        JOptionPane.showMessageDialog(this, result, "Fi de la partida", JOptionPane.INFORMATION_MESSAGE);
    }

    private String name(Color color) {
        return color == Color.Black ? "negre" : "blanc";
    }
}
