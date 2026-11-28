package com.go;

import com.go.controlador.GameController;
import com.go.model.Board;
import com.go.model.ChineseScoring;
import com.go.model.Game;
import com.go.model.JapaneseScoring;
import com.go.model.Rules;
import com.go.model.Scoring;
import com.go.vista.SwingGameView;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

// Builds the model, the view and the controller, and starts the game
public class App {

    // Swing has to be created on its own thread (Event Dispatch Thread)
    public static void main(String[] args) {
        SwingUtilities.invokeLater(App::launch);
    }

    // Asks for the board size and the scoring rules, then wires model, view and controller.
    // If the user cancels any dialog the app just ends.
    private static void launch() {
        Integer[] sizes = {9, 13, 19};
        Integer size = (Integer) JOptionPane.showInputDialog(null, "Mida del tauler:", "Go",
                JOptionPane.QUESTION_MESSAGE, null, sizes, sizes[0]);
        if (size == null) return;

        String[] scorings = {"Xinesa", "Japonesa"};
        String choice = (String) JOptionPane.showInputDialog(null, "Puntuació:", "Go",
                JOptionPane.QUESTION_MESSAGE, null, scorings, scorings[0]);
        if (choice == null) return;

        Scoring scoring = choice.equals("Xinesa") ? new ChineseScoring(7.5) : new JapaneseScoring(6.5);
        Board board = new Board(size, scoring);
        Game game = new Game(new Rules(board), board);

        SwingGameView view = new SwingGameView(size);
        GameController controller = new GameController(game, view);
        view.setVisible(true);
        controller.start();
    }
}
