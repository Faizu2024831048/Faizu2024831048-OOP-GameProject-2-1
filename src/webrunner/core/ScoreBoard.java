package webrunner.core;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

public class ScoreBoard {

    private int distance;
    private int best;

    public void reset() {
        distance = 0;
    }

    public void addDistance(int pixels) {
        distance += pixels;
    }

    public int getScore() {
        return distance / 10;
    }

    public void updateBest() {
        best = Math.max(best, getScore());
    }

    public void draw(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 140));
        g.fillRoundRect(14, 14, 170, 58, 12, 12);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Score: " + getScore(), 26, 39);
        g.setFont(new Font("Arial", Font.PLAIN, 15));
        g.drawString("Best: " + best, 26, 61);
    }
}
