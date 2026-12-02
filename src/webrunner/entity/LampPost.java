package webrunner.entity;

import java.awt.Color;
import java.awt.Graphics2D;

import webrunner.core.Constants;

public class LampPost extends GameObject {

    private static final Color POLE_COLOR = new Color(70, 75, 90);
    private static final Color LIGHT_COLOR = new Color(255, 225, 130);
    private static final Color GLOW_COLOR = new Color(255, 200, 90, 90);

    private final Building landingBuilding;

    public LampPost(int centerX, Building landingBuilding) {
        super(centerX - 4, Constants.LAMP_TOP_Y, 8, Constants.HEIGHT - Constants.LAMP_TOP_Y);
        this.landingBuilding = landingBuilding;
    }

    @Override
    public void update() {
        scrollLeft();
    }

    public int getAnchorX() {
        return getX() + getWidth() / 2;
    }

    public int getAnchorY() {
        return getY();
    }

    public Building getLandingBuilding() {
        return landingBuilding;
    }

    @Override
    public void draw(Graphics2D g) {
        int x = getX();
        int y = getY();

        g.setColor(POLE_COLOR);
        g.fillRect(x, y, getWidth(), getHeight());
        g.fillRect(x - 26, y, 30, 5);
        g.fillRect(x - 30, y + 3, 14, 8);

        g.setColor(GLOW_COLOR);
        g.fillOval(x - 35, y + 5, 24, 18);
        g.setColor(LIGHT_COLOR);
        g.fillOval(x - 29, y + 9, 12, 9);
    }
}
