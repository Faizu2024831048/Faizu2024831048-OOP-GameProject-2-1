package webrunner.entity;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Stroke;
import java.util.List;

import webrunner.core.Constants;
import webrunner.core.SoundManager;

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

    public Player() {
        this(new SoundManager());
    }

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
            sounds.play(SoundManager.Effect.JUMP);
        }
    }

    private void shootWeb() {
        standUp();
        zipLamp = webTarget;
        Building landing = zipLamp.getLandingBuilding();

        double frames = (landing.getX() + 30 - getX()) / (double) Constants.SPEED;
        double drop = (landing.getY() - getHeight()) - getY();
        velocityY = Math.min(drop / frames - Constants.WEB_GRAVITY * frames / 2, -3);
        state = PlayerState.ZIPPING;
        sounds.play(SoundManager.Effect.WEB);
    }

    public void duck() {
        if (state == PlayerState.RUNNING) {
            state = PlayerState.DUCKING;
            setY(getY() + Constants.PLAYER_HEIGHT - Constants.PLAYER_DUCK_HEIGHT);
            setHeight(Constants.PLAYER_DUCK_HEIGHT);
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
            boolean aboveIt = getRight() > b.getX() && getX() < b.getRight();
            if (!aboveIt) {
                continue;
            }

            int previousBottom = (int) (getBottom() - velocityY);
            if (velocityY >= 0 && getBottom() >= b.getY() && previousBottom <= b.getY() + 1) {
                setY(b.getY() - getHeight());
                velocityY = 0;
                onGround = true;
            } else if (getBottom() > b.getY() + 10) {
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

    public void checkObstacles(List<? extends GameObject> obstacles) {
        for (GameObject obstacle : obstacles) {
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
        int handX = getX() + 16 + (int) (Math.sin(WEB_ARM_ANGLE) * 15);
        int handY = getY() + 19 + (int) (Math.cos(WEB_ARM_ANGLE) * 15);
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
