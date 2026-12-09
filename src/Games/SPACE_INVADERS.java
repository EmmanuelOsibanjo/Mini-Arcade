package Games;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
public class SPACE_INVADERS extends JPanel implements KeyListener, ActionListener {
    // Game states
    enum GameState { RUNNING, WON, LOST }
    GameState gameState = GameState.RUNNING;

    enum PowerType {
        RAPID_FIRE,
        SHIELD,
        DOUBLE_POINTS,
        SLOW_ALIENS,
        CLEAR_SCREEN
    }

    // Game state
    int score = 0;
    int lives = 1;
    String gameOverReason = "";

    // Player
    Ship ship;
    boolean left = false, right = false, shooting = false;

    // Alien movement and shooting
    java.util.List<Alien> aliens = new ArrayList<>();
    double alienSpeedMultiplier = 1.2;
    double alienShootMultiplier = 1.0;
    long lastAlienShot = 0;

    boolean aliensSlowed = false;
    long slowEndTime = 0;
    double alienShootSlowMultiplier = 1.0;

    // Bullets
    java.util.List<Bullet> bullets = new ArrayList<>();
    java.util.List<AlienBullet> alienBullets = new ArrayList<>();

    // Power-ups
    java.util.List<PowerUp> powerUps = new ArrayList<>();
    int powerUpsThisWave = 0;
    int maxPowerUpsPerWave = 3;
    double powerUpDropChance = 0.15;
    int forcedDropsRemaining = 0;
    int lastWavePowerUps = 0;
    boolean spawnGuaranteedPowerUps = false;

    boolean rapidFire = false;
    long rapidFireEnd = 0;
    boolean doublePointsActive = false;
    long doublePointsEnd = 0;

    // Shield
    boolean shieldActive = false;
    int shieldYoffset = -20;
    long shieldBreakEndTime = 0;
    boolean shieldBreaking = false;

    // Pop-up messages
    String popupText = "";
    long popupEndTime = 0;
    boolean popupVisible = false;
    int popupWidth = 0;

    // Wave management
    long lastWaveTime = System.currentTimeMillis();
    int waveNumber = 1;
    int waveInterval = 20000;
    long nextWaveDelayEnd = 0;

    // Win animation
    float winScale = 1.0f;
    boolean winGrowing = true;
    long winAnimStart = 0;
    javax.swing.Timer winAnimTimer;
    java.util.List<Point> winStars = new ArrayList<>();

    // Game controls
    javax.swing.Timer timer;
    JButton restartButton;

    public SPACE_INVADERS() {
        setPreferredSize(new Dimension(800, 600));
        setBackground(Color.BLACK);
        setDoubleBuffered(true);
        setFocusable(true);
        addKeyListener(this);
        setLayout(null);
        restartButton = new JButton("Restart");
        restartButton.setBounds(350, 400, 100, 50);
        restartButton.setVisible(false);
        restartButton.addActionListener(e -> restartGame());
        add(restartButton);
        ship = new Ship(400, 520);
        timer = new javax.swing.Timer(16, this);
        timer.start();
        launchWave();
    }
    void restartGame() {
        lives = 1;
        score = 0;
        waveNumber = 1;
        waveInterval = 20000;
        alienSpeedMultiplier = 1.2;
        alienShootMultiplier = 1.0;
        alienShootSlowMultiplier = 1.0;
        powerUpsThisWave = 0;
        rapidFire = false;
        rapidFireEnd = 0;
        doublePointsActive = false;
        doublePointsEnd = 0;
        gameState = GameState.RUNNING;

        ship = new Ship(400, 520);
        bullets.clear();
        alienBullets.clear();
        aliens.clear();
        powerUps.clear();

        shieldActive = false;
        shieldBreaking = false;
        aliensSlowed = false;

        lastWaveTime = System.currentTimeMillis();

        if (winAnimTimer != null) winAnimTimer.stop();
        winScale = 1.0f;
        winGrowing = true;

        restartButton.setVisible(false);

        launchWave();
        timer.start();
        requestFocusInWindow();
        repaint();
    }
    void activatePowerUp(PowerType type) {
        switch (type) {
            case RAPID_FIRE:
                rapidFire = true;
                rapidFireEnd = System.currentTimeMillis() + 8000;
                showPopup("!RAPID FIRE!");
                break;

            case SHIELD:
                shieldActive = true;
                showPopup("!SHIELD ACTIVATED!");
                break;

            case DOUBLE_POINTS:
                doublePointsActive = true;
                doublePointsEnd = System.currentTimeMillis() + 8000;
                showPopup("!DOUBLE POINTS!");
                break;

            case SLOW_ALIENS:
                alienSpeedMultiplier *= 0.4;
                alienShootSlowMultiplier = 2.0;
                slowEndTime = System.currentTimeMillis() + 3500; // lasts 3.5 seconds
                aliensSlowed = true;
                showPopup("ALIENS SLOWED!");
                break;
                
            case CLEAR_SCREEN:
                int aliensCleared = aliens.size();
                int pointsEarned = (aliensCleared * 5) + 10;

                score += pointsEarned;
                aliens.clear();

                showPopup("!CLEAR SCREEN! +" + pointsEarned + " POINTS");
                break;
        }
    }
    PowerType getRandomPowerUp() {
        Random r = new Random();
        int roll = r.nextInt(100);

        if (roll < 25) return PowerType.RAPID_FIRE;
        if (roll < 50) return PowerType.SHIELD;
        if (roll < 70) return PowerType.DOUBLE_POINTS;
        if (roll < 90) return PowerType.SLOW_ALIENS;
        return PowerType.CLEAR_SCREEN;
    }
    void showPopup(String text) {
        popupText = text;
        popupVisible = true;
        popupEndTime = System.currentTimeMillis() + 1500;
    }
    void triggerShieldBreak() {
        shieldActive = false;
        shieldBreaking = true;
        shieldBreakEndTime = System.currentTimeMillis() + 400; // 0.4 sec animation
    }
    void startWinAnimation() {
        winAnimStart = System.currentTimeMillis();

        winStars.clear();
        Random r = new Random();
        for (int i = 0; i < 60; i++) {
            winStars.add(new Point(r.nextInt(800), r.nextInt(600)));
        }

        winAnimTimer = new javax.swing.Timer(16, e -> {
            if (winGrowing) {
                winScale += 0.01f;
                if (winScale >= 1.25f) winGrowing = false;
            } else {
                winScale -= 0.01f;
                if (winScale <= 0.85f) winGrowing = true;
            }

            repaint();
        });

        winAnimTimer.start();
    }
    void launchWave() {
        aliens.clear();
        powerUps.clear();
        alienBullets.clear();
        lastAlienShot = System.currentTimeMillis();

        Random r = new Random();
        int alienCount = 10 + (waveNumber / 3);

        for (int i = 0; i < alienCount; i++) {
            aliens.add(new Alien(50 + i * 70, 50, i % 5));
        }
        if (aliensSlowed && System.currentTimeMillis() > slowEndTime) {
            aliensSlowed = false;
            alienSpeedMultiplier /= 0.4;  // undo slow
            alienShootSlowMultiplier = 1.0;
        }
    }
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (gameState == GameState.RUNNING) {
            ship.draw(g);
            g.setColor(Color.WHITE);
            for (Bullet b : bullets) b.draw(g);
            for (Alien a : aliens) a.draw(g);
            g.drawString("Score: " + score, 10, 20);
            g.drawString("Wave: " + waveNumber, 10, 40);
            long timeToNextWave = waveInterval - (System.currentTimeMillis() - lastWaveTime);
            g.drawString("Next wave in: " + Math.max(0, (int) ((timeToNextWave + 999) / 1000)) + "s", 10, 60);
            for (AlienBullet ab : alienBullets) ab.draw(g);
            g.drawString("Lives: " + lives, 10, 80);
            for (PowerUp p : powerUps) p.draw(g);
            if (popupVisible) {
                g.setFont(new Font("Arial", Font.BOLD, 40));
                FontMetrics fm = g.getFontMetrics();
                popupWidth = fm.stringWidth(popupText);
                g.drawString(popupText, (getWidth() - popupWidth) / 2, 200);
            }
            if (shieldActive) {
                g.setColor(new Color(0, 200, 255, 150));
                g.fillOval(ship.x - 25, ship.y + shieldYoffset, 50, 20);
            }
            if (shieldBreaking) {
                g.setColor(new Color(255, 100, 0, 180));
                g.fillOval(ship.x - 35, ship.y + shieldYoffset - 10, 70, 40);
            }
        } else if (gameState == GameState.WON) {
            g.setColor(new Color(0, 0, 0, 180));
            g.fillRect(0, 0, getWidth(), getHeight());

            g.setColor(Color.WHITE);
            for (Point p : winStars) {
                g.fillRect(p.x, p.y, 2, 2);
            }

            g2.setFont(new Font("Arial", Font.BOLD, 60));
            String msg = "YOU WIN";

            FontMetrics fm = g2.getFontMetrics();
            int w = fm.stringWidth(msg);
            int h = fm.getAscent();

            g2.translate(getWidth() / 2, 250);
            g2.scale(winScale, winScale);
            g2.setColor(Color.YELLOW);
            g2.drawString(msg, -w / 2, h / 2);
            g2.scale(1.0 / winScale, 1.0 / winScale);
            g2.translate(-getWidth() / 2, -250);

            if (System.currentTimeMillis() - winAnimStart > 5000) {
                restartButton.setVisible(true);
            }
        }
        else {
            int centre = getWidth() / 2;

            g.setColor(Color.WHITE);

            g.setFont(new Font("Futura Md BT", Font.BOLD, 50));
            g.drawString("GAME OVER", centre - g.getFontMetrics().stringWidth("GAME OVER") / 2, 200);

            g.setFont(new Font("Futura Md BT", Font.PLAIN, 40));
            g.drawString(gameOverReason, centre - g.getFontMetrics().stringWidth(gameOverReason) / 2, 260);

            g.setFont(new Font("Futura Md BT", Font.PLAIN, 24));
            g.drawString("Final Score: " + score, centre - g.getFontMetrics().stringWidth("Final Score: " + score) / 2, 320);
            g.drawString("Wave Reached: " + waveNumber, centre - g.getFontMetrics().stringWidth("Wave Reached: " + waveNumber) / 2, 360);

            restartButton.setBounds(centre - 50, 400, 100, 50);
            restartButton.setVisible(true);
        }
    }
    @Override
    public void actionPerformed(ActionEvent e) {
        if (gameState != GameState.RUNNING) return;
        long now = System.currentTimeMillis();
        if (popupVisible && now > popupEndTime) {
            popupVisible = false;
        }
        if (left) ship.move(-6);
        if (right) ship.move(6);
        if (shooting) shipShoot();
        bullets.removeIf(b -> {
            b.y -= b.speed;
            return b.y < -20;
        });
        for (Alien a : aliens) a.update();
        Iterator<Alien> ai = aliens.iterator();
        while (ai.hasNext()) {
            Alien a = ai.next();
            Iterator<Bullet> bi = bullets.iterator();

            while (bi.hasNext()) {
                Bullet b = bi.next();
                if (a.getBounds().intersects(b.getBounds())) {
                    bi.remove();
                    ai.remove();
                    if (doublePointsActive) {
                        score += 2;
                    }
                    else {
                        score += 1;
                    }
                    ;
                    boolean dropped = false;

                    if (powerUpsThisWave < maxPowerUpsPerWave && Math.random() < powerUpDropChance) {
                        PowerType type = getRandomPowerUp();
                        powerUps.add(new PowerUp(a.x, a.y, type));
                        powerUpsThisWave++;
                        dropped = true;
                    }
                    if (!dropped && forcedDropsRemaining > 0 && powerUpsThisWave < maxPowerUpsPerWave) {
                        PowerType type = getRandomPowerUp();
                        powerUps.add(new PowerUp(a.x, a.y, type));
                        powerUpsThisWave++;
                        forcedDropsRemaining--;
                        dropped = true;
                    }
                    if (dropped && forcedDropsRemaining > 0) {
                        forcedDropsRemaining--;
                    }
                    break;
                }
            }
        }
        for (Alien a : aliens) {
            if (a.getBounds().intersects(ship.getBounds())) {
                gameState = GameState.LOST;
                timer.stop();
            }
        }
        if (aliens.isEmpty()) {
            long timeLeft = waveInterval - (now - lastWaveTime);

            if (timeLeft > 5000) {
                lastWaveTime = now - waveInterval + 5000;
            }
        }
        if (rapidFire && now > rapidFireEnd) rapidFire = false;
        if (doublePointsActive && now > doublePointsEnd) {
            doublePointsActive = false;
        }
        if (waveNumber == 15) {
            gameState = GameState.WON;
            timer.stop();
            startWinAnimation();
            return;
        }
        if (nextWaveDelayEnd > 0 && now >= nextWaveDelayEnd) {
            waveNumber++;
            alienSpeedMultiplier = Math.min(alienSpeedMultiplier * 1.05, 3.0);
            alienShootMultiplier = Math.min(alienShootMultiplier * 1.05, 2.0);

            powerUpsThisWave = 0;
            forcedDropsRemaining = 2;

            lastWaveTime = now;
            nextWaveDelayEnd = 0;

            launchWave();
        }
        if (nextWaveDelayEnd == 0 && now - lastWaveTime >= waveInterval) {
            if (!aliens.isEmpty()) {
                gameState = GameState.LOST;
                gameOverReason = "TIME RAN OUT!";
                timer.stop();
                repaint();
                return;
            }
            lastWavePowerUps = powerUpsThisWave;

            waveNumber++;
            alienSpeedMultiplier = Math.min(alienSpeedMultiplier * 1.05, 3.0);
            alienShootMultiplier = Math.min(alienShootMultiplier * 1.05, 2.0);

            powerUpsThisWave = 0;
            forcedDropsRemaining = 2;

            if (waveNumber % 10 == 0) {
                waveInterval -= 5000;
                if (waveInterval < 10000) waveInterval = 10000;
            }

            lastWaveTime = now;
            launchWave();
        }
        if (shieldBreaking && now > shieldBreakEndTime) {
            shieldBreaking = false;
        }
        if (aliensSlowed && now > slowEndTime) {
            aliensSlowed = false;
            alienSpeedMultiplier /= 0.4;
            alienShootSlowMultiplier = 1.0;
        }
        alienShoot();
        Iterator<AlienBullet> abi = alienBullets.iterator();
        while (abi.hasNext()) {
            AlienBullet ab = abi.next();
            ab.update();

            if (ab.y > 600) {
                abi.remove();
                continue;
            }

            if (shieldActive) {
                Rectangle shieldBounds = new Rectangle(
                        ship.x - 25,
                        ship.y + shieldYoffset,
                        50,
                        20
                );

                if (ab.getBounds().intersects(shieldBounds)) {
                    abi.remove();
                    triggerShieldBreak();
                    continue;
                }
            }
            if (ab.getBounds().intersects(ship.getBounds())) {
                abi.remove();
                lives--;
                if (lives <= 0) {
                    gameState = GameState.LOST;
                    gameOverReason = "SHIP DESTROYED";
                    timer.stop();
                }
            }
        }
        Iterator<PowerUp> pui = powerUps.iterator();
        while (pui.hasNext()) {
            PowerUp p = pui.next();
            p.update();

            if (p.y > 600) {
                pui.remove();
                continue;
            }

            if (p.getBounds().intersects(ship.getBounds())) {
                activatePowerUp(p.type);
                pui.remove();
            }
        }
        repaint();
    }

    void alienShoot() {
        long now = System.currentTimeMillis();

        if (aliens.isEmpty()) return;

        for (Alien a : aliens) {
            if (Math.random() < 0.015) {
                alienBullets.add(new AlienBullet(
                        a.x + 10, a.y + 20, ship.x, ship.y
                ));
            }
        }
    }

    void shipShoot() {
        long now = System.currentTimeMillis();
        int interval;
        if (rapidFire) {
            interval = 150;
        }
        else {
            interval = 300;
        }

        if (now - ship.lastShot < interval) return;
        ship.lastShot = now;

        bullets.add(new Bullet(ship.x - 6, ship.y - 10, 8));
        bullets.add(new Bullet(ship.x + 6, ship.y - 10, 8));
    }

    @Override public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_LEFT) left = true;
        if (e.getKeyCode() == KeyEvent.VK_RIGHT) right = true;
        if (e.getKeyCode() == KeyEvent.VK_SPACE) shooting = true;
    }

    @Override public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_LEFT) left = false;
        if (e.getKeyCode() == KeyEvent.VK_RIGHT) right = false;
        if (e.getKeyCode() == KeyEvent.VK_SPACE) shooting = false;
    }

    @Override public void keyTyped(KeyEvent e) {}
    class Ship {
        int x, y;
        long lastShot = 0;

        Ship(int x, int y) {
            this.x = x;
            this.y = y;
        }

        void move(int dx) {
            x = Math.max(20, Math.min(780, x + dx));
        }

        Rectangle getBounds() {return new Rectangle(x - 15, y, 30, 25);}

        void draw(Graphics g) {
            if (rapidFire) {
                g.setColor(Color.RED);
            }
            else {
                g.setColor(Color.WHITE);
            }
            g.fillPolygon(new int[]{x, x - 15, x + 15}, new int[]{y, y + 25, y + 25}, 3);
        }
    }

    class Alien {
        double dx, dy;
        int x, y, direction = 1;
        int type;

        Color color;

        String[][] designs = {
                {
                        "..XX..XX",
                        "...XXXX.",
                        "..XXXXXX",
                        ".XX.XX.X",
                        "XXXXXXXX",
                        "X.XXXX.X",
                        "X.X..X.X",
                        "...XX..."
                },
                {
                        "...XX...",
                        "..XXXX..",
                        ".XXXXXX.",
                        "XX.XX.XX",
                        "XXXXXXXX",
                        "..X..X..",
                        ".X....X.",
                        "X......X"
                },
                {
                        "..XXXX..",
                        ".XXXXXX.",
                        "XX.XX.XX",
                        "XXXXXXXX",
                        "XX.XX.XX",
                        "..XXXX..",
                        ".XX..XX.",
                        "XX....XX"
                },
                {
                        "...XX...",
                        "..XXXX..",
                        ".XXXXXX.",
                        "XXXXXXXX",
                        "XX.XX.XX",
                        "...XX...",
                        "..X..X..",
                        ".X....X."
                },
                {
                        "XX....XX",
                        ".XX..XX.",
                        "..XXXX..",
                        ".XXXXXX.",
                        "XX.XX.XX",
                        "XXXXXXXX",
                        ".X.XX.X.",
                        "X......X"
                }
        };

        Alien(int x, int y, int type) {
            this.x = x;
            this.y = y;
            this.type = type;

            this.dx = x;
            this.dy = y;

            Color[] colours = {
                    Color.GREEN,
                    Color.CYAN,
                    Color.MAGENTA,
                    Color.YELLOW,
                    new Color(180, 80, 255)
            };

            this.color = colours[type];
        }

        void update() {
            dx += direction * (2 * alienSpeedMultiplier);
            x = (int) dx;

            int size = 3;

            if (x < 20 || x > 800 - (size * 8) - 20) {
                direction *= -1;
                dy += 30;
                y = (int) dy;
            }
        }

        void draw(Graphics g) {
            int pixelSize = 3;

            g.setColor(color);

            for (int row = 0; row < 8; row++) {
                for (int col = 0; col < 8; col++) {
                    if (designs[type][row].charAt(col) == 'X') {
                        g.fillRect(
                                x + col * pixelSize,
                                y + row * pixelSize,
                                pixelSize,
                                pixelSize
                        );
                    }
                }
            }
        }

        Rectangle getBounds() {
            int size = 3;
            return new Rectangle(x, y, size * 8, size * 8);
        }
    }

    class AlienBullet {
        double x, y;
        double dx, dy;
        double speed = 6;

        AlienBullet(int x, int y, int targetX, int targetY) {
            this.x = x;
            this.y = y;

            double differenceX = targetX - x;
            double differenceY = targetY - y;
            double distance = Math.sqrt(
                    differenceX * differenceX + differenceY * differenceY
            );

            if (distance > 0) {
                dx = differenceX / distance * speed;
                dy = differenceY / distance * speed;
            }
        }

        void update() {
            double currentSpeed;
            if (aliensSlowed) {
                currentSpeed = speed / 2;
            }
            else {
                currentSpeed = speed;
            }

            x += dx * currentSpeed;
            y += dy * currentSpeed;
        }

        void draw(Graphics g) {
            g.setColor(Color.RED);
            g.fillRect((int) x - 2, (int) y, 4, 10);
        }

        Rectangle getBounds() {
            return new Rectangle((int) x - 2, (int) y, 4, 10);
        }
    }

    class PowerUp {
        int x, y;
        int size = 20;
        PowerType type;
        int speed = 3;

        PowerUp(int x, int y, PowerType type) {
            this.x = x;
            this.y = y;
            this.type = type;
        }

        void update() {
            y += speed;
        }

        void draw(Graphics g) {
            switch (type) {
                case RAPID_FIRE: g.setColor(Color.YELLOW); break;
                case SHIELD: g.setColor(Color.CYAN); break;
                case DOUBLE_POINTS: g.setColor(Color.GREEN); break;
                case SLOW_ALIENS: g.setColor(Color.MAGENTA); break;
                case CLEAR_SCREEN: g.setColor(Color.ORANGE); break;
            }
            g.fillOval(x, y, size, size);
        }

        Rectangle getBounds() {
            return new Rectangle(x, y, size, size);
        }
    }

    class Bullet {
        int x, y, speed;
        Bullet(int x, int y, int speed) { this.x = x; this.y = y; this.speed = speed; }
        void draw(Graphics g) { g.fillRect(x - 2, y - 10, 4, 10); }
        Rectangle getBounds() { return new Rectangle(x - 2, y - 10, 4, 10); }
    }
}