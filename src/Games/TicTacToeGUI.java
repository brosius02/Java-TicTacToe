package Games;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

/**
 * Modern Swing GUI for Tic-Tac-Toe with an unbeatable minimax AI.
 * Player is X, Computer is O.
 */
public class TicTacToeGUI extends JFrame {
    private static final char PLAYER = 'X';
    private static final char AI = 'O';
    private static final char EMPTY = ' ';

    private final char[][] board = new char[3][3];
    private final JButton[][] buttons = new JButton[3][3];
    private final JLabel statusLabel = new JLabel("Your turn (X)", SwingConstants.CENTER);
    private boolean gameOver = false;
    private boolean playerTurn = true;

    public TicTacToeGUI() {
        setTitle("Tic-Tac-Toe — Modern GUI");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Header / status
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(statusLabel, BorderLayout.NORTH);

        // Board panel
        JPanel boardPanel = new JPanel(new GridLayout(3, 3, 8, 8));
        boardPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        boardPanel.setBackground(new Color(240, 240, 245));

        Font buttonFont = new Font("Segoe UI", Font.BOLD, 48);
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                board[i][j] = EMPTY;
                JButton btn = new JButton();
                btn.setFont(buttonFont);
                btn.setFocusPainted(false);
                btn.setBackground(Color.WHITE);
                btn.setForeground(new Color(50, 50, 50));
                btn.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 210), 2));
                final int row = i, col = j;
                btn.addActionListener(e -> handlePlayerMove(row, col));
                buttons[i][j] = btn;
                boardPanel.add(btn);
            }
        }
        add(boardPanel, BorderLayout.CENTER);

        // Bottom controls
        JPanel bottom = new JPanel(new FlowLayout());
        JButton restartBtn = new JButton("Restart");
        restartBtn.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        restartBtn.addActionListener(e -> resetGame());
        bottom.add(restartBtn);
        add(bottom, BorderLayout.SOUTH);

        setVisible(true);
    }

    private void handlePlayerMove(int row, int col) {
        if (gameOver || !playerTurn || board[row][col] != EMPTY) return;

        board[row][col] = PLAYER;
        buttons[row][col].setText("X");
        buttons[row][col].setForeground(new Color(30, 120, 220));
        playerTurn = false;

        if (checkWinner(PLAYER)) {
            endGame("You win!");
            return;
        }
        if (isBoardFull()) {
            endGame("It's a tie!");
            return;
        }

        statusLabel.setText("Computer thinking...");
        // Slight delay so the UI feels responsive
        Timer timer = new Timer(400, e -> {
            ((Timer) e.getSource()).stop();
            makeAIMove();
        });
        timer.setRepeats(false);
        timer.start();
    }

    private void makeAIMove() {
        if (gameOver) return;

        int[] best = minimax(board, AI, 0, Integer.MIN_VALUE, Integer.MAX_VALUE);
        int row = best[1];
        int col = best[2];

        if (row >= 0 && col >= 0) {
            board[row][col] = AI;
            buttons[row][col].setText("O");
            buttons[row][col].setForeground(new Color(220, 60, 60));
        }

        if (checkWinner(AI)) {
            endGame("Computer wins!");
            return;
        }
        if (isBoardFull()) {
            endGame("It's a tie!");
            return;
        }

        playerTurn = true;
        statusLabel.setText("Your turn (X)");
    }

    /** Minimax with alpha-beta pruning. Returns [score, row, col]. */
    private int[] minimax(char[][] b, char current, int depth, int alpha, int beta) {
        char winner = getWinner(b);
        if (winner == PLAYER) return new int[]{-10 + depth, -1, -1};
        if (winner == AI) return new int[]{10 - depth, -1, -1};
        if (isBoardFull(b)) return new int[]{0, -1, -1};

        List<int[]> moves = getEmptyCells(b);
        int bestScore = (current == AI) ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        int bestRow = -1, bestCol = -1;

        for (int[] move : moves) {
            int r = move[0], c = move[1];
            b[r][c] = current;
            int[] result = minimax(b, current == AI ? PLAYER : AI, depth + 1, alpha, beta);
            b[r][c] = EMPTY;

            if (current == AI) {
                if (result[0] > bestScore) {
                    bestScore = result[0];
                    bestRow = r;
                    bestCol = c;
                }
                alpha = Math.max(alpha, bestScore);
            } else {
                if (result[0] < bestScore) {
                    bestScore = result[0];
                    bestRow = r;
                    bestCol = c;
                }
                beta = Math.min(beta, bestScore);
            }
            if (beta <= alpha) break;
        }
        return new int[]{bestScore, bestRow, bestCol};
    }

    private List<int[]> getEmptyCells(char[][] b) {
        List<int[]> cells = new ArrayList<>();
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                if (b[i][j] == EMPTY) cells.add(new int[]{i, j});
        return cells;
    }

    private boolean checkWinner(char player) {
        return getWinner(board) == player;
    }

    private char getWinner(char[][] b) {
        // Rows, columns, diagonals
        for (int i = 0; i < 3; i++) {
            if (b[i][0] != EMPTY && b[i][0] == b[i][1] && b[i][1] == b[i][2]) return b[i][0];
            if (b[0][i] != EMPTY && b[0][i] == b[1][i] && b[1][i] == b[2][i]) return b[0][i];
        }
        if (b[0][0] != EMPTY && b[0][0] == b[1][1] && b[1][1] == b[2][2]) return b[0][0];
        if (b[0][2] != EMPTY && b[0][2] == b[1][1] && b[1][1] == b[2][0]) return b[0][2];
        return EMPTY;
    }

    private boolean isBoardFull() {
        return isBoardFull(board);
    }

    private boolean isBoardFull(char[][] b) {
        for (char[] row : b)
            for (char c : row)
                if (c == EMPTY) return false;
        return true;
    }

    private void endGame(String message) {
        gameOver = true;
        statusLabel.setText(message);
        // Disable remaining buttons
        for (JButton[] row : buttons)
            for (JButton btn : row)
                btn.setEnabled(false);
    }

    private void resetGame() {
        gameOver = false;
        playerTurn = true;
        statusLabel.setText("Your turn (X)");
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                board[i][j] = EMPTY;
                buttons[i][j].setText("");
                buttons[i][j].setEnabled(true);
                buttons[i][j].setForeground(new Color(50, 50, 50));
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(TicTacToeGUI::new);
    }
}
