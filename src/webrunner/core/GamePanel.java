package webrunner.core;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Random;

import javax.swing.JPanel;
import javax.swing.Timer;

import webrunner.entity.Building;
import webrunner.entity.LampPost;
import webrunner.entity.Player;
import webrunner.obstacle.Antenna;
import webrunner.obstacle.Drone;
import webrunner.obstacle.FlowerTub;
import webrunner.obstacle.Obstacle;

public class GamePanel extends JPanel implements ActionListener {

    private static final int OBSTACLE_CHANCE = 65;

    private static final Color SKY_COLOR = new Color(12, 18, 45);
    private static final Color MOON_COLOR = new Color(245, 240, 210);
    private static final Color SHADE_COLOR = new Color(0, 0, 0, 160);
    private static final Color GAME_OVER_COLOR = new Color(230, 40, 50);
    private static final Font TITLE_FONT = new Font("Arial", Font.BOLD, 72);
    private static final Font SCORE_FONT = new Font("Arial", Font.BOLD, 26);
    private static final Font HINT_FONT = new Font("Arial", Font.PLAIN, 20);

    private static final int[][] STARS = {
        {60, 40}, {150, 110}, {230, 60}, {320, 150}, {410, 30},
        {480, 120}, {560, 70}, {640, 160}, {720, 50}, {870, 140},
        {900, 30}, {110, 200}, {380, 220}, {600, 230}, {820, 210},
        {30, 120}, {270, 190}, {520, 20}, {680, 110}, {940, 180}
    };

    private final ArrayList<Building> buildings = new ArrayList<>();
    private final ArrayList<Obstacle> obstacles = new ArrayList<>();
    private final ArrayList<LampPost> lampPosts = new ArrayList<>();
    private final Random random = new Random();
    private final SoundManager sounds = new SoundManager();
    private final Player player = new Player(sounds);
    private final ScoreBoard scoreBoard = new ScoreBoard();
    private GameState state;

    public GamePanel() {
        setPreferredSize(new Dimension(Constants.WIDTH, Constants.HEIGHT));
        setBackground(SKY_COLOR);
        setFocusable(true);
        addKeyListener(new InputHandler(player, this));

        startGame();
        sounds.playBackgroundMusic();

        new Timer(Constants.FRAME_DELAY, this).start();
    }

    private void startGame() {
        buildings.clear();
        obstacles.clear();
        lampPosts.clear();
        Building first = new Building(0, 700, 150);
        buildings.add(first);
        obstacles.add(new FlowerTub(420, first.getY()));
        player.reset(first.getY());
        scoreBoard.reset();
        state = GameState.PLAYING;
    }

    public void restart() {
        startGame();
        requestFocusInWindow();
        repaint();
    }

    public boolean isPlaying() {
        return state == GameState.PLAYING;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (state == GameState.PLAYING) {
            update();
        }
        repaint();
    }

    private void update() {
        for (Building b : buildings) {
            b.update();
        }
        for (Obstacle obstacle : obstacles) {
            obstacle.update();
        }
        for (LampPost lampPost : lampPosts) {
            lampPost.update();
        }
        buildings.removeIf(b -> b.isOffScreen());
        obstacles.removeIf(obstacle -> obstacle.isOffScreen());
        lampPosts.removeIf(lampPost -> lampPost.isOffScreen());
        addBuildingIfNeeded();

        player.setWebTarget(findLampPostInRange());
        player.update();
        player.checkBuildings(buildings);
        player.checkObstacles(obstacles);
        scoreBoard.addDistance(Constants.SPEED);

        if (player.isCrashed()) {
            state = GameState.GAME_OVER;
            scoreBoard.updateBest();
        }
    }

    private LampPost findLampPostInRange() {
        for (LampPost lampPost : lampPosts) {
            int distance = lampPost.getAnchorX() - player.getRight();
            if (distance >= 0 && distance <= Constants.WEB_RANGE) {
                return lampPost;
            }
        }
        return null;
    }

    private void addBuildingIfNeeded() {
        Building last = buildings.get(buildings.size() - 1);
        if (last.getRight() > Constants.WIDTH) {
            return;
        }

        int lastHeight = last.getHeight();

        // With no gap the next roof must be lower, so if the last building is
        // already short there is no room to step down and we need a gap.
        boolean canStepDown = lastHeight - Constants.MIN_STEP_DOWN >= Constants.MIN_BUILDING_HEIGHT;
        boolean hasGap = random.nextInt(100) < Constants.GAP_CHANCE || !canStepDown;
        boolean bigGap = hasGap && random.nextInt(100) < Constants.BIG_GAP_CHANCE;

        int gap;
        if (bigGap) {
            gap = randomBetween(Constants.BIG_GAP_MIN, Constants.BIG_GAP_MAX);
        } else if (hasGap) {
            gap = randomBetween(Constants.SMALL_GAP_MIN, Constants.SMALL_GAP_MAX);
        } else {
            gap = 0;
        }

        int height;
        if (hasGap) {
            // Across a gap the next roof can be a bit higher (the player jumps up to it).
            int tallest = Math.min(Constants.MAX_BUILDING_HEIGHT, lastHeight + Constants.MAX_STEP_UP);
            height = randomBetween(Constants.MIN_BUILDING_HEIGHT, tallest);
        } else {
            // Right next to the last building the roof must be lower (the player drops down).
            height = randomBetween(Constants.MIN_BUILDING_HEIGHT, lastHeight - Constants.MIN_STEP_DOWN);
        }
        int width = randomBetween(Constants.MIN_BUILDING_WIDTH, Constants.MAX_BUILDING_WIDTH);

        Building next = new Building(last.getRight() + gap, width, height);
        buildings.add(next);
        if (bigGap) {
            lampPosts.add(new LampPost(last.getRight() + gap / 2, next));
        }
        addObstacle(next);
    }

    private void addObstacle(Building building) {
        if (building.getWidth() < 480 || random.nextInt(100) >= OBSTACLE_CHANCE) {
            return;
        }

        int x = building.getX() + randomBetween(220, building.getWidth() - 260);
        switch (random.nextInt(3)) {
            case 0:
                obstacles.add(new FlowerTub(x, building.getY()));
                break;
            case 1:
                obstacles.add(new Antenna(x, building.getY()));
                break;
            default:
                obstacles.add(new Drone(x, building.getY()));
                break;
        }
    }

    private int randomBetween(int min, int max) {
        return min + random.nextInt(max - min + 1);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(Color.WHITE);
        for (int[] star : STARS) {
            g2.fillOval(star[0], star[1], 3, 3);
        }

        g2.setColor(MOON_COLOR);
        g2.fillOval(780, 50, 70, 70);

        for (LampPost lampPost : lampPosts) {
            lampPost.draw(g2);
        }
        for (Building b : buildings) {
            b.draw(g2);
        }
        for (Obstacle obstacle : obstacles) {
            obstacle.draw(g2);
        }
        player.draw(g2);
        scoreBoard.draw(g2);

        if (state == GameState.GAME_OVER) {
            drawGameOver(g2);
        }
    }

    private void drawGameOver(Graphics2D g2) {
        g2.setColor(SHADE_COLOR);
        g2.fillRect(0, 0, Constants.WIDTH, Constants.HEIGHT);

        g2.setColor(GAME_OVER_COLOR);
        g2.setFont(TITLE_FONT);
        drawCentered(g2, "GAME OVER", 230);

        g2.setColor(Color.WHITE);
        g2.setFont(SCORE_FONT);
        drawCentered(g2, "Score: " + scoreBoard.getScore(), 290);
        g2.setFont(HINT_FONT);
        drawCentered(g2, "Press Enter to restart", 335);
    }

    private void drawCentered(Graphics2D g2, String text, int y) {
        int textWidth = g2.getFontMetrics().stringWidth(text);
        g2.drawString(text, (Constants.WIDTH - textWidth) / 2, y);
    }
}
