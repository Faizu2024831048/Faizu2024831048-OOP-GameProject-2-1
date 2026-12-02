package webrunner.core;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

import webrunner.entity.Player;

public class InputHandler extends KeyAdapter {

    private final Player player;
    private final GamePanel panel;

    public InputHandler(Player player, GamePanel panel) {
        this.player = player;
        this.panel = panel;
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_R || key == KeyEvent.VK_ENTER) {
            panel.restart();
            return;
        }
        if (!panel.isPlaying()) {
            return;
        }
        if (key == KeyEvent.VK_SPACE || key == KeyEvent.VK_UP) {
            player.jump();
        } else if (key == KeyEvent.VK_DOWN) {
            player.duck();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_DOWN) {
            player.standUp();
        }
    }
}
