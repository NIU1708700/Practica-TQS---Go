package com.go.vista;

import com.go.model.Board;
import com.go.model.Color;
import com.go.model.Position;

import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Optional;

// Draws the board (lines and stones) and turns a click into a Position
class BoardPanel extends JPanel {

    private static final int MARGIN = 30;
    private static final java.awt.Color WOOD = new java.awt.Color(220, 179, 92);

    private final int cell;
    private Board board;
    private GameListener listener;
    private boolean enabled = true;

    // Bigger boards get smaller cells so the window keeps a reasonable size
    BoardPanel(int size) {
        this.cell = size <= 9 ? 50 : size <= 13 ? 40 : 30;
        int side = 2 * MARGIN + (size - 1) * cell;
        setPreferredSize(new Dimension(side, side));
        setBackground(WOOD);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleClick(e.getX(), e.getY());
            }
        });
    }

    // Changes the board to draw and repaints it
    void setBoard(Board board) {
        this.board = board;
        repaint();
    }

    void setListener(GameListener listener) {
        this.listener = listener;
    }

    // false when the game is over: clicks are ignored from then on
    void setPlayable(boolean playable) {
        this.enabled = playable;
    }

    // The closest intersection to the click; clicks outside the board are ignored
    private void handleClick(int px, int py) {
        if (!enabled || board == null || listener == null) return;

        int col = Math.round((px - MARGIN) / (float) cell);
        int row = Math.round((py - MARGIN) / (float) cell);
        if (col < 0 || row < 0 || col >= board.getSize() || row >= board.getSize()) return;

        listener.onMove(new Position(col, row));
    }

    // Draws the grid lines and then a circle for every stone on the board
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (board == null) return;

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int size = board.getSize();
        int end = MARGIN + (size - 1) * cell;

        g2.setColor(java.awt.Color.BLACK);
        for (int i = 0; i < size; i++) {
            int p = MARGIN + i * cell;
            g2.drawLine(MARGIN, p, end, p);
            g2.drawLine(p, MARGIN, p, end);
        }

        int radius = cell * 9 / 20;
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                Optional<Color> stone = board.get(new Position(col, row));
                if (stone.isEmpty()) continue;

                int cx = MARGIN + col * cell;
                int cy = MARGIN + row * cell;
                g2.setColor(stone.get() == Color.Black ? java.awt.Color.BLACK : java.awt.Color.WHITE);
                g2.fillOval(cx - radius, cy - radius, 2 * radius, 2 * radius);
                g2.setColor(java.awt.Color.BLACK);
                g2.drawOval(cx - radius, cy - radius, 2 * radius, 2 * radius);
            }
        }
    }
}
