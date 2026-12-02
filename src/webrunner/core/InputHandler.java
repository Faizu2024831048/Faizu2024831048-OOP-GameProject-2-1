package webrunner.core;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

import webrunner.entity.Player;

public class InputHandler extends KeyAdapter {

    private final Player player;
    private final GamePanel panel;
    private final SoundManager sounds;

    public InputHandler(Player player, GamePanel panel, SoundManager sounds) {
        this.player = player;
        this.panel = panel;
        this.sounds = sounds;
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_ENTER) {
            panel.restart();
            return;
        }
        if (!panel.isPlaying()) {
            return;
        }
        if (key == KeyEvent.VK_SPACE || key == KeyEvent.VK_UP || key == KeyEvent.VK_W) {
            player.jump();
        } else if (key == KeyEvent.VK_DOWN) {
            player.duck();
            sounds.play(SoundManager.Effect.DUCK);
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_DOWN) {
            player.standUp();
        }
    }
}
