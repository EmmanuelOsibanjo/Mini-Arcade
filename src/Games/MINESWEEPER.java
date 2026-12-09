package Games;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class MINESWEEPER extends JFrame {
    // Game settings
    private static final int grid = 25;
    private static final int BOMBS = 50;

    // Game board
    private Square[][] board = new Square[grid][grid];

    // Game state
    private boolean gameOver = false;
    private int revealedSafeSquares = 0;
    private int totalSafeSquares = grid * grid - BOMBS;

    public MINESWEEPER() {
        setTitle("Minesweeper");
        setResizable(false);
        setSize(600, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new GridLayout(grid, grid));
        initBoard();
        placeBombs();
        calculateNumbers();
        setVisible(true);
    }
    private void showMessage(String message) {
        JLabel label = new JLabel(message, SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 48));
        String[] options = {"Restart", "Close"};
        int result = JOptionPane.showOptionDialog(this,label,"",JOptionPane.DEFAULT_OPTION,JOptionPane.PLAIN_MESSAGE,null,options,options[0]);
        if (result==0) {
            restartGame();
        }
        else{
            System.exit(0);
        }
    }

    private void initBoard() {
        for (int r=0; r<grid ; r++) {
            for (int c = 0; c < grid; c++) {
                board[r][c] = new Square(r, c);
                add(board[r][c]);
            }
        }
    }

    private void placeBombs() {
        Random rand = new Random();
        int placed = 0;
        while (placed < BOMBS) {
            int r = rand.nextInt(grid);
            int c = rand.nextInt(grid);
            if (!board[r][c].bomb) {
                board[r][c].bomb = true;
                placed++;
            }
        }
    }

    private void calculateNumbers() {
        for (int r = 0; r < grid; r++) {
            for (int c = 0; c < grid; c++) {
                if (board[r][c].bomb) continue;
                int count = 0;
                for (int dr = -1; dr <= 1; dr++) {
                    for (int dc = -1; dc <= 1; dc++) {
                        int nr = r + dr;
                        int nc = c + dc;

                        if (nr >= 0 && nr < grid && nc >= 0 && nc < grid) {
                            if (board[nr][nc].bomb) count++;
                        }
                    }
                }
                board[r][c].number = count;
            }
        }
    }

    private void restartGame() {
        gameOver = false;
        revealedSafeSquares = 0;
        getContentPane().removeAll();
        setLayout(new GridLayout(grid, grid));
        board = new Square[grid][grid];
        initBoard();
        placeBombs();
        calculateNumbers();
        revalidate();
        repaint();
    }

    private void revealAllBombs() {
        for (int r = 0; r < grid; r++) {
            for (int c = 0; c < grid; c++) {
                if (board[r][c].bomb) {
                    board[r][c].setBackground(Color.RED);
                }
            }
        }
    }

    private void checkWin() {
        if (revealedSafeSquares == totalSafeSquares && !gameOver) {
            gameOver = true;
            showMessage("YOU WIN");
        }
    }

    class Square extends JPanel implements MouseListener {
        int row, col;
        boolean bomb = false;
        boolean revealed = false;
        boolean flagged = false;
        int number = 0;

        public Square(int r, int c) {
            this.row = r;
            this.col = c;
            setBackground(Color.LIGHT_GRAY);
            setBorder(BorderFactory.createLineBorder(Color.BLACK));
            addMouseListener(this);
            setFocusable(true);
            getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke("SPACE"), "toggleFlag");
            getActionMap().put("toggleFlag", new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    toggleFlag();
                }
            });
        }

        public void toggleFlag() {
            if (revealed || gameOver) return;
            flagged = !flagged;
            if (flagged) {
                setBackground(Color.BLUE);
            }
            else {
                setBackground(Color.LIGHT_GRAY);
            }
        }

        public void reveal() {
            if (revealed || flagged) return;
            revealed = true;
            if (bomb) {
                setBackground(Color.RED);
                gameOver = true;
                revealAllBombs();
                showMessage("YOU LOSE");
                return;
            }
            setBackground(Color.GREEN);
            revealedSafeSquares++;
            checkWin();
            if (number > 0) {
                add(new JLabel("" + number));
            } else {
                for (int dr = -1; dr <= 1; dr++) {
                    for (int dc = -1; dc <= 1; dc++) {
                        int nr = row + dr;
                        int nc = col + dc;

                        if (nr >= 0 && nr < grid && nc >= 0 && nc < grid) {
                            board[nr][nc].reveal();
                        }
                    }
                }
            }
            revalidate();
            repaint();
        }

        @Override
        public void mouseEntered(MouseEvent e) {
            requestFocusInWindow();
        }
        @Override
        public void mouseClicked(MouseEvent e) {
            if (gameOver) return;
            if (SwingUtilities.isRightMouseButton(e)) {
                toggleFlag();
            }
            if (SwingUtilities.isLeftMouseButton(e)) {
                reveal();
            }
        }

        public void mouseExited(MouseEvent e) {}
        public void mousePressed(MouseEvent e) {}
        public void mouseReleased(MouseEvent e) {}
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(MINESWEEPER::new);
    }
}