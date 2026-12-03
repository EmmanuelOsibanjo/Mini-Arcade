package Games;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URL;

public class MENU extends JFrame {

    public MENU() {

        setTitle("Arcade Main Menu");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Start maximized
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        setMinimumSize(new Dimension(1200, 700));

        JPanel buttonPanel = new JPanel(
                new GridLayout(2, 2, 20, 20));

        buttonPanel.setBackground(new Color(15, 15, 25));

        buttonPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        20, 20, 20, 20));

        JButton minesButton =
                createImageButton("/picResource/MINESWEEPERS.png");

        JButton invadersButton =
                createImageButton("/picResource/SPACE INVADERS.jpg");

        JButton snakeButton =
                createImageButton("/picResource/SNAKE.jpg");

        JButton pongButton =
                createImageButton("/picResource/PONG.png");

        buttonPanel.add(minesButton);
        buttonPanel.add(invadersButton);
        buttonPanel.add(snakeButton);
        buttonPanel.add(pongButton);

        add(buttonPanel);

        // MINESWEEPER
        minesButton.addActionListener(e -> {
            JFrame frame = new JFrame("MINESWEEPER");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.add(new MINESWEEPER());
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });

        // SPACE INVADERS
        invadersButton.addActionListener(e -> {
            JFrame frame = new JFrame("SPACE INVADERS");

            frame.setDefaultCloseOperation(
                    JFrame.DISPOSE_ON_CLOSE);

            SPACE_INVADERS game =
                    new SPACE_INVADERS();

            frame.add(game);

            frame.pack();

            frame.setLocationRelativeTo(null);

            frame.setVisible(true);

            game.requestFocusInWindow();
        });

        // SNAKE
        snakeButton.addActionListener(e -> {
            JFrame frame = new JFrame("SNAKE");

            frame.setDefaultCloseOperation(
                    JFrame.DISPOSE_ON_CLOSE);

            frame.add(new SNAKE());

            frame.pack();

            frame.setLocationRelativeTo(null);

            frame.setVisible(true);
        });

        // PONG
        pongButton.addActionListener(e -> {

            JFrame frame = new JFrame("PONG");

            frame.setDefaultCloseOperation(
                    JFrame.DISPOSE_ON_CLOSE);

            frame.setSize(1014, 600);

            frame.add(new PONG());

            frame.setLocationRelativeTo(null);

            frame.setVisible(true);
        });

        setVisible(true);
    }

    private JButton createImageButton(String resourcePath) {

        URL imageURL =
                getClass().getResource(resourcePath);

        if (imageURL == null) {

            JButton button =
                    new JButton("Missing Image");

            button.setForeground(Color.WHITE);

            button.setBackground(Color.DARK_GRAY);

            return button;
        }

        Image image =
                new ImageIcon(imageURL).getImage();

        JButton button = new JButton() {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                int panelWidth = getWidth();
                int panelHeight = getHeight();

                int imgWidth =
                        image.getWidth(this);

                int imgHeight =
                        image.getHeight(this);

                double scale =
                        Math.min(
                                (double) panelWidth / imgWidth,
                                (double) panelHeight / imgHeight
                        );

                int drawWidth =
                        (int) (imgWidth * scale);

                int drawHeight =
                        (int) (imgHeight * scale);

                int x =
                        (panelWidth - drawWidth) / 2;

                int y =
                        (panelHeight - drawHeight) / 2;

                g.drawImage(
                        image,
                        x,
                        y,
                        drawWidth,
                        drawHeight,
                        this
                );
            }
        };

        button.setContentAreaFilled(false);
        button.setFocusPainted(false);

        button.setBorder(
                BorderFactory.createLineBorder(
                        new Color(70, 70, 70),
                        4
                )
        );

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        button.addMouseListener(
                new MouseAdapter() {

                    @Override
                    public void mouseEntered(
                            MouseEvent e) {

                        button.setBorder(
                                BorderFactory
                                        .createLineBorder(
                                                Color.CYAN,
                                                5
                                        )
                        );
                    }

                    @Override
                    public void mouseExited(
                            MouseEvent e) {

                        button.setBorder(
                                BorderFactory
                                        .createLineBorder(
                                                new Color(
                                                        70,
                                                        70,
                                                        70),
                                                4
                                        )
                        );
                    }
                }
        );

        return button;
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(
                MENU::new
        );
    }
}