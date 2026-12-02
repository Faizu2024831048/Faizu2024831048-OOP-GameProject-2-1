package webrunner.core;

import java.util.EnumMap;
import java.util.Map;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.Mixer;

public class SoundManager {

    public enum Effect {
        JUMP,
        WEB,
        DUCK,
        CRASH,
        RESTART
    }

    private static final int SAMPLE_RATE = 44100;
    private static final AudioFormat FORMAT =
            new AudioFormat(SAMPLE_RATE, 16, 1, true, false);

    private final Map<Effect, Clip> clips = new EnumMap<>(Effect.class);
    private boolean unavailable;
    private boolean reportedUnavailable;

    public void play(Effect effect) {
        if (unavailable) {
            return;
        }

        Clip clip = clips.computeIfAbsent(effect, this::createClip);
        if (clip == null) {
            unavailable = true;
            if (!reportedUnavailable) {
                System.err.println("Sound unavailable: no compatible audio output device.");
                reportedUnavailable = true;
            }
            return;
        }

        if (clip.isRunning()) {
            clip.stop();
        }
        clip.setFramePosition(0);
        clip.start();
    }

    private Clip createClip(Effect effect) {
        try {
            Mixer.Info[] mixers = AudioSystem.getMixerInfo();
            if (mixers.length == 0) {
                return null;
            }

            Clip clip = AudioSystem.getClip();
            byte[] samples = createSamples(effect);
            clip.open(FORMAT, samples, 0, samples.length);
            return clip;
        } catch (LineUnavailableException ex) {
            return null;
        }
    }

    private byte[] createSamples(Effect effect) {
        switch (effect) {
            case JUMP:
                return sweep(120, 180.0, 320.0, 0.75);
            case WEB:
                return sweep(170, 620.0, 260.0, 0.7);
            case DUCK:
                return tone(70, 150.0, 0.45);
            case CRASH:
                return sweep(260, 220.0, 55.0, 1.0);
            case RESTART:
                return sequence(
                        tone(90, 440.0, 0.55),
                        tone(90, 660.0, 0.55));
            default:
                return tone(100, 300.0, 0.5);
        }
    }

    private byte[] sequence(byte[] first, byte[] second) {
        byte[] result = new byte[first.length + second.length];
        System.arraycopy(first, 0, result, 0, first.length);
        System.arraycopy(second, 0, result, first.length, second.length);
        return result;
    }

    private byte[] tone(int milliseconds, double frequency, double volume) {
        int frameCount = SAMPLE_RATE * milliseconds / 1000;
        byte[] samples = new byte[frameCount * 2];
        for (int i = 0; i < frameCount; i++) {
            double angle = 2.0 * Math.PI * frequency * i / SAMPLE_RATE;
            double envelope = 1.0 - (double) i / frameCount;
            short value = (short) (Math.sin(angle) * 32767 * volume * envelope);
            samples[i * 2] = (byte) (value & 0xff);
            samples[i * 2 + 1] = (byte) ((value >> 8) & 0xff);
        }
        return samples;
    }

    private byte[] sweep(int milliseconds, double startFrequency,
                         double endFrequency, double volume) {
        int frameCount = SAMPLE_RATE * milliseconds / 1000;
        byte[] samples = new byte[frameCount * 2];
        double phase = 0.0;

        for (int i = 0; i < frameCount; i++) {
            double progress = (double) i / frameCount;
            double frequency = startFrequency + (endFrequency - startFrequency) * progress;
            phase += 2.0 * Math.PI * frequency / SAMPLE_RATE;
            double envelope = 1.0 - progress;
            short value = (short) (Math.sin(phase) * 32767 * volume * envelope);
            samples[i * 2] = (byte) (value & 0xff);
            samples[i * 2 + 1] = (byte) ((value >> 8) & 0xff);
        }
        return samples;
    }
}
