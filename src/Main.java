import Games.TicTacToeGUI;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Launch the modern Swing GUI version
        SwingUtilities.invokeLater(TicTacToeGUI::new);
    }
}
