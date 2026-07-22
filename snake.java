import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Random;

public class snake extends JPanel implements ActionListener {

    private final int TILE_SIZE = 25;
    private final int WIDTH = 400;
    private final int HEIGHT = 400;
    
    private final ArrayList<Point> snake = new ArrayList<>();
    private Point apple;
    private char direction = 'R';
    private boolean running = true;
    private Timer timer;

    public snake() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(new KeyHandler());
        startGame();
    }

    private void startGame() {
        snake.clear();
        snake.add(new Point(5, 5));
        snake.add(new Point(4, 5));
        snake.add(new Point(3, 5));
        
        spawnApple();
        
        timer = new Timer(150, this);
        timer.start();
    }

    private void spawnApple() {
        Random rand = new Random();
        while (true) {
            int x = rand.nextInt(WIDTH / TILE_SIZE);
            int y = rand.nextInt(HEIGHT / TILE_SIZE);
            Point p = new Point(x, y);
            if (!snake.contains(p)) {
                apple = p;
                break;
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (running) {
            // Draw Apple
            g.setColor(Color.RED);
            g.fillOval(apple.x * TILE_SIZE, apple.y * TILE_SIZE, TILE_SIZE, TILE_SIZE);

            // Draw Snake
            for (int i = 0; i < snake.size(); i++) {
                g.setColor(i == 0 ? Color.GREEN : Color.LIGHT_GRAY);
                Point p = snake.get(i);
                g.fillRect(p.x * TILE_SIZE, p.y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
            }
        } else {
            g.setColor(Color.RED);
            g.setFont(new Font("Arial", Font.BOLD, 30));
            g.drawString("GAME OVER", WIDTH / 4, HEIGHT / 2);
        }

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 18));
        g.drawString("Score: " + (snake.size() - 3), 10, 20);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!running) {
            return;
        }

        Point head = new Point(snake.get(0));
        
        // Changed to classic switch syntax for backwards compatibility
        switch (direction) {
            case 'U':
                head.y--;
                break;
            case 'D':
                head.y++;
                break;
            case 'L':
                head.x--;
                break;
            case 'R':
                head.x++;
                break;
        }

        if (head.x < 0 || head.x >= WIDTH / TILE_SIZE || head.y < 0 || head.y >= HEIGHT / TILE_SIZE) {
            running = false;
            timer.stop();
            repaint();
            return;
        }

        if (snake.contains(head)) {
            running = false;
            timer.stop();
            repaint();
            return;
        }

        snake.add(0, head);

        if (head.equals(apple)) {
            spawnApple();
        } else {
            snake.remove(snake.size() - 1);
        }

        repaint();
    }

    private class KeyHandler extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_UP:
                    if (direction != 'D') direction = 'U';
                    break;
                case KeyEvent.VK_DOWN:
                    if (direction != 'U') direction = 'D';
                    break;
                case KeyEvent.VK_LEFT:
                    if (direction != 'R') direction = 'L';
                    break;
                case KeyEvent.VK_RIGHT:
                    if (direction != 'L') direction = 'R';
                    break;
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Snake Game");
            snake game = new snake();
            
            frame.add(game);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);
            frame.setVisible(true);
        });
    }
}