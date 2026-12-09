package Games;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class PONG extends JPanel implements KeyListener, ActionListener {
    // Left paddle
    private int x = 0, y = 210;
    private final int RECT_WIDTH = 10;
    private final int RECT_HEIGHT = 150;

    // Right paddle
    private int x2 = 990, y2 = 210;
    private final int RECT_WIDTH2 = 10;
    private final int RECT_HEIGHT2 = 150;

    // Centre line
    private final int[][] centerRects = {
            {500, 0}, {500, 50}, {500, 100}, {500, 150}, {500, 200},
            {500, 250}, {500, 300}, {500, 350}, {500, 400}, {500, 450},
            {500, 500}, {500, 550}
    };

    // Ball
    private double ballX = 475;
    private double ballY = 230;
    private int ballDiameter = 50;
    private double ballXSpeed = 4;
    private double ballYSpeed = 4;

    // Scores
    private int leftscore = 0;
    private int rightscore = 0;

    // Paddle controls
    private boolean wPressed = false;
    private boolean sPressed = false;
    private boolean upPressed = false;
    private boolean downPressed = false;

    // Pause system
    private boolean paused = false;
    private String statusMessage = "";
    private long statusUntil = 0;

    // Ball deformation
    private double deformX = 1.0;
    private double deformY = 1.0;
    private double deformRecovery = 0.1;

    public PONG() {
        setDoubleBuffered(true);
        setFocusable(true);
        addKeyListener(this);
        Timer timer = new Timer(10, this);
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Left paddle
        g.setColor(Color.BLUE);
        g.fillRect(x, y, RECT_WIDTH, RECT_HEIGHT);

        // Center line
        g.setColor(Color.BLACK);
        for (int[] r : centerRects) {
            g.fillRect(r[0], r[1], 2, 25);
        }

        // Right paddle
        g.setColor(Color.RED);
        g.fillRect(x2, y2, RECT_WIDTH2, RECT_HEIGHT2);

        // Ball with deformation
        int drawW = (int)(ballDiameter * deformX);
        int drawH = (int)(ballDiameter * deformY);

        g.fillOval((int)ballX, (int)ballY, drawW, drawH);

        // Score
        g.setFont(new Font("Arial", Font.BOLD, 24));
        g.drawString("Left: " + leftscore, 50, 50);
        g.drawString("Right: " + rightscore, getWidth() - 150, 50);

        // Pause, resume and reset display
        if (paused || System.currentTimeMillis() < statusUntil) {
            String message;
            if (paused) {
                message = "PAUSED";
            }
            else {
                message = statusMessage;
            }

            g2.setFont(new Font("Arial", Font.BOLD, 40));

            FontMetrics fm = g2.getFontMetrics();
            int messageWidth = fm.stringWidth(message);

            int messageX = (getWidth() - messageWidth) / 2;
            int messageY = getHeight() / 2;

            g2.setColor(new Color(0, 0, 0, 180));
            g2.fillRoundRect(
                    messageX - 20, messageY - 45,
                    messageWidth + 40, 65, 20, 20
            );

            g2.setColor(Color.WHITE);
            g2.drawString(message, messageX, messageY);
        }
    }

    private void showStatus(String message) {
        statusMessage = message;
        statusUntil = System.currentTimeMillis() + 500;
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        // Smooth paddle movement flags
        if (key == KeyEvent.VK_W) wPressed = true;
        if (key == KeyEvent.VK_S) sPressed = true;
        if (key == KeyEvent.VK_UP) upPressed = true;
        if (key == KeyEvent.VK_DOWN) downPressed = true;

        // Reset game
        if (key == KeyEvent.VK_R) {
            leftscore = 0;
            rightscore = 0;

            ballX = (getWidth() - ballDiameter) / 2.0;
            ballY = (getHeight() - ballDiameter) / 2.0;

            ballXSpeed = 4;
            ballYSpeed = 4;

            deformX = 1.0;
            deformY = 1.0;

            y = 210;
            y2 = 210;

            wPressed = false;
            sPressed = false;
            upPressed = false;
            downPressed = false;

            paused = false;
            showStatus("RESET");
        }

        // Pause game
        if (key == KeyEvent.VK_P && !paused) {
            paused = true;
            showStatus("PAUSED");
        }

        // Resume game
        if (key == KeyEvent.VK_O && paused) {
            paused = false;
            showStatus("RESUMED");
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();

        if (key == KeyEvent.VK_W) wPressed = false;
        if (key == KeyEvent.VK_S) sPressed = false;
        if (key == KeyEvent.VK_UP) upPressed = false;
        if (key == KeyEvent.VK_DOWN) downPressed = false;
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void actionPerformed(ActionEvent e) {
        if (paused) {
            repaint();
            return;
        }

        // Smooth paddle movement
        int paddleSpeed = 8;

        if (wPressed) y = Math.max(0, y - paddleSpeed);
        if (sPressed) y = Math.min(getHeight() - RECT_HEIGHT, y + paddleSpeed);

        if (upPressed) y2 = Math.max(0, y2 - paddleSpeed);
        if (downPressed) y2 = Math.min(getHeight() - RECT_HEIGHT, y2 + paddleSpeed);

        // Ball movement
        ballX += ballXSpeed;
        ballY += ballYSpeed;

        // Speed limits
        ballXSpeed = Math.max(Math.min(ballXSpeed, 10), -10);
        ballYSpeed = Math.max(Math.min(ballYSpeed, 10), -10);

        // Scoring
        if (ballX <= -50 || ballX + ballDiameter >= getWidth() + 50) {
            if (ballX <= 0) rightscore++;
            else leftscore++;

            ballX = 475;
            ballY = 230;
            if (Math.random() > 0.5) {
                ballXSpeed = 1 * 4;
            }
            else {
                ballXSpeed = -1 * 4;
            }

            if (Math.random() > 0.5) {
                ballYSpeed = 1 * 4;
            }
            else {
                ballYSpeed = -1 * 4;
            }
        }

        // Wall collision
        if (ballY <= 0 || ballY + ballDiameter >= getHeight()) {
            ballYSpeed = -ballYSpeed * 1.1;

            deformX = 1.3;
            deformY = 0.7;
        }

        // Paddle collision
        Rectangle ballRect = new Rectangle((int)ballX, (int)ballY, ballDiameter, ballDiameter);
        Rectangle paddle1 = new Rectangle(x, y, RECT_WIDTH, RECT_HEIGHT);
        Rectangle paddle2 = new Rectangle(x2, y2, RECT_WIDTH2, RECT_HEIGHT2);

        if (ballRect.intersects(paddle1) || ballRect.intersects(paddle2)) {
            ballXSpeed = -ballXSpeed * 1.1;

            deformX = 0.7;
            deformY = 1.3;
        }

        // Deformation recovery
        deformX += (1.0 - deformX) * deformRecovery;
        deformY += (1.0 - deformY) * deformRecovery;

        repaint();
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Games.PONG");
        PONG panel = new PONG();
        frame.add(panel);
        frame.setResizable(false);
        frame.setSize(1020, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }
}