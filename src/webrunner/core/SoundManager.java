package webrunner.core;

import java.io.File;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

/**
 * Plays the recorded sound effects in assets/sounds.
 * The recordings come from Oculus Audio Pack 1 (CC BY 4.0), see assets/sounds/CREDITS.md.
 */
public class SoundManager {

    private static final String SOUND_FOLDER = "assets/sounds/";

    private final Clip jumpSound = loadSound("jump.wav");
    private final Clip webSound = loadSound("web.wav");
    private final Clip duckSound = loadSound("duck.wav");

    public void playJump() {
        play(jumpSound);
    }

    public void playWeb() {
        play(webSound);
    }

    public void playDuck() {
        play(duckSound);
    }

    /** Plays a sound from the start. Does nothing if the sound could not be loaded. */
    private void play(Clip sound) {
        if (sound == null) {
            return;
        }
        sound.stop();
        sound.setFramePosition(0);
        sound.start();
    }

    /** Loads a .wav file. Returns null (no sound) if the file or the speakers can't be used. */
    private Clip loadSound(String fileName) {
        try (AudioInputStream stream = AudioSystem.getAudioInputStream(new File(SOUND_FOLDER + fileName))) {
            Clip clip = AudioSystem.getClip();
            clip.open(stream);
            return clip;
        } catch (Exception e) {
            System.err.println("Could not load sound: " + SOUND_FOLDER + fileName);
            return null;
        }
    }
}
