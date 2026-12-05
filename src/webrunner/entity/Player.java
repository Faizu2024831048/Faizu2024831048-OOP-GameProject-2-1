package webrunner.entity;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Stroke;
import java.util.List;

import webrunner.core.Constants;
import webrunner.core.SoundManager;
import webrunner.obstacle.Obstacle;

public class Player extends GameObject {

    private static final Color SUIT_RED = new Color(210, 30, 45);
    private static final Color SUIT_BLUE = new Color(30, 70, 190);
    private static final Color DARK_BLUE = new Color(20, 45, 130);
    private static final Color ARM_RED = new Color(150, 15, 30);
    private static final double WEB_ARM_ANGLE = Math.PI - 0.5;

    private double velocityY;
    private PlayerState state;
    private boolean crashed;
    private int stepTimer;
    private LampPost webTarget;
    private LampPost zipLamp;
    private final SoundManager sounds;

    public Player(SoundManager sounds) {
        super(Constants.PLAYER_X, 0, Constants.PLAYER_WIDTH, Constants.PLAYER_HEIGHT);
        this.sounds = sounds;
    }

    public void reset(int groundY) {
        setX(Constants.PLAYER_X);
        setHeight(Constants.PLAYER_HEIGHT);
        setY(groundY - Constants.PLAYER_HEIGHT);
        velocityY = 0;
        state = PlayerState.RUNNING;
        crashed = false;
        stepTimer = 0;
        webTarget = null;
        zipLamp = null;
    }

    public void setWebTarget(LampPost lampPost) {
        webTarget = lampPost;
    }

    public void jump() {
        if (webTarget != null && state != PlayerState.ZIPPING) {
            shootWeb();
        } else if (state == PlayerState.RUNNING) {
            velocityY = -Constants.JUMP_SPEED;
            state = PlayerState.JUMPING;
            sounds.playJump();
        }
    }

    /**
     * Swings the player across the gap to the next building's roof.
     * We work out how many frames the swing takes, then pick a starting
     * upward speed so that WEB_GRAVITY brings the player down onto the roof.
     */
    private void shootWeb() {
        standUp();
        zipLamp = webTarget;
        Building landing = zipLamp.getLandingBuilding();

        // How long the swing lasts: the distance to just past the roof edge, divided by the scroll speed.
        double framesToLand = (landing.getX() + 30 - getX()) / (double) Constants.SPEED;
        // How far down (+) or up (-) the player's feet must move to reach the roof.
        double heightChange = (landing.getY() - getHeight()) - getY();

        // Physics: distance = speed * time + gravity * time * time / 2, solved for speed.
        double startSpeed = heightChange / framesToLand - Constants.WEB_GRAVITY * framesToLand / 2;
        // Always start the swing going up a little (-3) so it looks like a swing.
        velocityY = Math.min(startSpeed, -3);

        state = PlayerState.ZIPPING;
        sounds.playWeb();
    }

    public void duck() {
        if (state == PlayerState.RUNNING) {
            state = PlayerState.DUCKING;
            setY(getY() + Constants.PLAYER_HEIGHT - Constants.PLAYER_DUCK_HEIGHT);
            setHeight(Constants.PLAYER_DUCK_HEIGHT);
            sounds.playDuck();
        }
    }

    public void standUp() {
        if (state == PlayerState.DUCKING) {
            state = PlayerState.RUNNING;
            setY(getY() - Constants.PLAYER_HEIGHT + Constants.PLAYER_DUCK_HEIGHT);
            setHeight(Constants.PLAYER_HEIGHT);
        }
    }

    @Override
    public void update() {
        if (state == PlayerState.ZIPPING) {
            velocityY += Constants.WEB_GRAVITY;
        } else {
            velocityY += Constants.GRAVITY;
        }
        setY((int) (getY() + velocityY));
        stepTimer++;
    }

    public void checkBuildings(List<Building> buildings) {
        boolean onGround = false;

        for (Building b : buildings) {
            boolean isOverBuilding = getRight() > b.getX() && getX() < b.getRight();
            if (!isOverBuilding) {
                continue;
            }

            int roofY = b.getY();
            boolean isFalling = velocityY >= 0;
            boolean feetReachedRoof = getBottom() >= roofY;
            int feetLastFrame = (int) (getBottom() - velocityY);
            boolean wasAboveRoof = feetLastFrame <= roofY + 1;

            if (isFalling && feetReachedRoof && wasAboveRoof) {
                // Land on the roof.
                setY(roofY - getHeight());
                velocityY = 0;
                onGround = true;
            } else if (getBottom() > roofY + 10) {
                // The player is well below the roof, so they ran into the wall.
                crashed = true;
            }
        }

        if (onGround && (state == PlayerState.JUMPING || state == PlayerState.ZIPPING)) {
            state = PlayerState.RUNNING;
            zipLamp = null;
        } else if (!onGround && state == PlayerState.RUNNING) {
            state = PlayerState.JUMPING;
        }

        if (getY() > Constants.HEIGHT) {
            crashed = true;
        }
    }

    public void checkObstacles(List<Obstacle> obstacles) {
        for (Obstacle obstacle : obstacles) {
            if (getBounds().intersects(obstacle.getBounds())) {
                crashed = true;
                return;
            }
        }
    }

    public boolean isCrashed() {
        return crashed;
    }

    @Override
    public void draw(Graphics2D g) {
        Stroke oldStroke = g.getStroke();

        if (state == PlayerState.ZIPPING) {
            drawWeb(g);
        }

        g.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (state == PlayerState.DUCKING) {
            drawDucking(g);
        } else {
            drawStanding(g);
        }

        g.setStroke(oldStroke);
    }

    private void drawWeb(Graphics2D g) {
        // Where the raised hand is while swinging (the end of the arm drawn with WEB_ARM_ANGLE).
        int handX = getX() + 23;
        int handY = getY() + 6;
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(2));
        g.drawLine(handX, handY, zipLamp.getAnchorX(), zipLamp.getAnchorY());
    }

    private void drawStanding(Graphics2D g) {
        int x = getX();
        int y = getY();

        double swing;
        if (state == PlayerState.RUNNING) {
            swing = Math.sin(stepTimer * 0.3) * 0.7;
        } else {
            swing = 0.6;
        }

        double frontArm = -swing * 1.5;
        if (state == PlayerState.ZIPPING) {
            frontArm = WEB_ARM_ANGLE;
        }

        int hipX = x + 14;
        int hipY = y + 33;
        int shoulderX = x + 16;
        int shoulderY = y + 19;

        g.setColor(DARK_BLUE);
        drawLimb(g, hipX, hipY, -swing, 17);
        g.setColor(ARM_RED);
        drawLimb(g, shoulderX, shoulderY, swing * 1.5, 15);

        g.setColor(SUIT_RED);
        g.fillRoundRect(x + 8, y + 15, 14, 21, 8, 8);
        g.setColor(SUIT_BLUE);
        g.fillRect(x + 8, y + 30, 14, 6);

        g.setColor(SUIT_BLUE);
        drawLimb(g, hipX, hipY, swing, 17);
        g.setColor(ARM_RED);
        drawLimb(g, shoulderX, shoulderY, frontArm, 15);

        drawHead(g, x + 8, y);
    }

    private void drawDucking(Graphics2D g) {
        int x = getX();
        int y = getY();

        g.setColor(SUIT_BLUE);
        drawLimb(g, x + 6, y + 20, 0.9, 12);
        drawLimb(g, x + 12, y + 20, -0.4, 10);

        g.setColor(SUIT_RED);
        g.fillRoundRect(x, y + 9, 24, 14, 8, 8);
        g.setColor(ARM_RED);
        drawLimb(g, x + 18, y + 16, 1.4, 12);

        drawHead(g, x + 13, y - 2);
    }

    private void drawHead(Graphics2D g, int headX, int headY) {
        g.setColor(SUIT_RED);
        g.fillOval(headX, headY, 17, 17);
        g.setColor(Color.WHITE);
        g.fillOval(headX + 9, headY + 4, 7, 6);
    }

    private void drawLimb(Graphics2D g, int startX, int startY, double angle, int length) {
        int endX = startX + (int) (Math.sin(angle) * length);
        int endY = startY + (int) (Math.cos(angle) * length);
        g.drawLine(startX, startY, endX, endY);
    }
}
