package Games;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
public class SNAKE extends JPanel implements ActionListener, KeyListener {
    // Game settings
    private final int TILE_SIZE = 40;
    private final int GRID_SIZE = 15;
    private final int SCREEN_SIZE = TILE_SIZE * GRID_SIZE;

    // Snake and food
    private java.util.List<Point> snake = new ArrayList<>();
    private java.util.List<Point> foods = new ArrayList<>();

    // Movement
    private int dx = 1, dy = 0;

    // Game statistics
    private int score = 0;
    private int foodSpawnCount = 1;

    // Game state
    private boolean running = true;
    private boolean win = false;

    // Game timers
    private final javax.swing.Timer gameTimer = new javax.swing.Timer(300, this);
    private final javax.swing.Timer startDelayTimer = new javax.swing.Timer(50, e -> gameTimer.start());

    public SNAKE() {
        setPreferredSize(new Dimension(SCREEN_SIZE, SCREEN_SIZE));
        setBackground(Color.BLACK);
        setDoubleBuffered(true);
        setFocusable(true);
        addKeyListener(this);
        initGame();
        startDelayTimer.setRepeats(false);
        startDelayTimer.start();
    }

    private void initGame() {
        snake.clear();
        int mid = GRID_SIZE / 2;
        snake.add(new Point(mid, mid));
        snake.add(new Point(mid - 1, mid));
        snake.add(new Point(mid - 2, mid));
        spawnFoods();
    }

    private void spawnFoods() {
        foods.clear();
        Random r = new Random();
        while (foods.size() < foodSpawnCount) {
            int x = r.nextInt(GRID_SIZE);
            int y = r.nextInt(GRID_SIZE);
            Point p = new Point(x, y);
            if (!snake.contains(p) && !foods.contains(p)) {
                foods.add(p);
            }
        }
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g.setColor(Color.DARK_GRAY);
        for (int i = 0; i <= GRID_SIZE; i++) {
            g.drawLine(i * TILE_SIZE, 0, i * TILE_SIZE, SCREEN_SIZE);
            g.drawLine(0, i * TILE_SIZE, SCREEN_SIZE, i * TILE_SIZE);
        }
        g.setColor(Color.GREEN);
        for (Point p : snake) {
            g.fillRect(p.x * TILE_SIZE, p.y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
        }
        g.setColor(Color.RED);
        for (Point f : foods) {
            g.fillOval(f.x * TILE_SIZE, f.y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
        }
        g.setColor(Color.WHITE);
        g.drawString("Score: " + score, 10, 20);
        if (!running) {
            g.setColor(Color.WHITE);
            g.setFont(new Font("Futura Md BT", Font.BOLD, 40));
            if (win)
                g.drawString("YOU WIN!", SCREEN_SIZE/4, SCREEN_SIZE/2);
            else
                g.drawString("YOU LOSE!", SCREEN_SIZE/4, SCREEN_SIZE/2);
            g.setFont(new Font("Futura Md BT", Font.BOLD, 25));
            g.drawString("Score: " + score, SCREEN_SIZE/3, SCREEN_SIZE/2 + 40);
            g.setFont(new Font("Futura Md BT", Font.BOLD, 20));
            g.drawString("Press R to Restart", SCREEN_SIZE/3 - 10, SCREEN_SIZE/2 + 80);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!running) return;
        moveSnake();
        checkCollision();
        repaint();
    }

    private void moveSnake() {
        Point head = snake.get(0);
        Point newHead = new Point(head.x + dx, head.y + dy);
        boolean grew = false;
        for (int i = 0; i < foods.size(); i++) {
            if (newHead.equals(foods.get(i))) {
                score++;
                grew = true;
                if (score % 10 == 0 && foodSpawnCount < 10) {
                    foodSpawnCount++;
                }
                spawnFoods();
                break;
            }
        }
        snake.add(0, newHead);
        if (!grew) {
            snake.remove(snake.size() - 1);
        }
    }

    private void checkCollision() {
        Point head = snake.get(0);
        if (score >= 225) {
            running = false;
            win = true;
            return;
        }
        if (head.x < 0 || head.y < 0 || head.x >= GRID_SIZE || head.y >= GRID_SIZE) {
            running = false;
            return;
        }
        for (int i = 1; i < snake.size(); i++) {
            if (head.equals(snake.get(i))) {
                running = false;
                return;
            }
        }
    }

    private void restartGame() {
        running = true;
        win = false;
        score = 0;
        dx = 1;
        dy = 0;
        foodSpawnCount = 1;
        snake.clear();
        foods.clear();
        initGame();
        gameTimer.stop();
        startDelayTimer.restart();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        if (!running) {
            if (key == KeyEvent.VK_R) {
                restartGame();
            }
            return;
        }
        if ((key == KeyEvent.VK_UP || key == KeyEvent.VK_W) && dy != 1) {
            dx = 0; dy = -1;
        }
        if ((key == KeyEvent.VK_DOWN || key == KeyEvent.VK_S) && dy != -1) {
            dx = 0; dy = 1;
        }
        if ((key == KeyEvent.VK_LEFT || key == KeyEvent.VK_A) && dx != 1) {
            dx = -1; dy = 0;
        }
        if ((key == KeyEvent.VK_RIGHT || key == KeyEvent.VK_D) && dx != -1) {
            dx = 1; dy = 0;
        }
    }

    public void keyReleased(KeyEvent e) {}

    public void keyTyped(KeyEvent e) {}

    public static void main(String[] args) {
        JFrame frame = new JFrame("Games.SNAKE");
        SNAKE game = new SNAKE();
        frame.add(game);
        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}