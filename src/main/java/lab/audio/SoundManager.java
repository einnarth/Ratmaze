package lab.audio;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class SoundManager {
    private static final Map<String, Clip> EFFECTS = new HashMap<>();
    private static Clip musicClip;
    private static boolean muted = false;

    private static float musicVolume = 0.20f;   // cca o 80 % tichšie než plná hlasitosť
    private static float effectsVolume = 1.00f; // plná hlasitosť efektov


    private SoundManager() {
    }

    public static void init() {
        loadEffect("collect", "/lab/collect.wav");
        loadEffect("death", "/lab/death.wav");
        loadEffect("gameOver", "/lab/gameOver.wav");
        applyEffectsVolume();
    }

    public static void loadEffect(String key, String resourcePath) {
        Clip clip = loadClip(resourcePath);
        if (clip != null) {
            EFFECTS.put(key, clip);
        }
    }

    public static void playEffect(String key) {
        if (muted || effectsVolume <= 0.0f) {
            return;
        }
        Clip clip = EFFECTS.get(key);
        if (clip != null) {
            if (clip.isRunning()) {
                clip.stop();
            }
            clip.setFramePosition(0);
            applyClipVolume(clip, effectsVolume);
            clip.start();
        }
    }

    public static void playMusic() {
        if (musicClip == null) {
            musicClip = loadClip("/lab/music.wav");
        }
        if (musicClip == null) {
            return;
        }
        applyClipVolume(musicClip, musicVolume);
        if (muted || musicVolume <= 0.0f) {
            return;
        }
        if (!musicClip.isRunning()) {
            musicClip.loop(Clip.LOOP_CONTINUOUSLY);
            musicClip.start();
        }
    }

    public static void stopMusic() {
        if (musicClip != null && musicClip.isRunning()) {
            musicClip.stop();
        }
    }

    public static void setMusicVolume(float volume) {
        musicVolume = clamp01(volume);
        if (musicClip != null) {
            applyClipVolume(musicClip, musicVolume);
        }
    }

    public static float getMusicVolume() {
        return musicVolume;
    }

    public static void setEffectsVolume(float volume) {
        effectsVolume = clamp01(volume);
        applyEffectsVolume();
    }

    public static float getEffectsVolume() {
        return effectsVolume;
    }

    public static void setMasterVolume(float volume) {
        float clamped = clamp01(volume);
        setMusicVolume(clamped);
        setEffectsVolume(clamped);
    }

    public static void setMuted(boolean value) {
        muted = value;
        if (muted) {
            stopMusic();
        } else {
            playMusic();
        }
    }

    public static boolean isMuted() {
        return muted;
    }

    private static void applyEffectsVolume() {
        for (Clip clip : EFFECTS.values()) {
            applyClipVolume(clip, effectsVolume);
        }
    }

    private static void applyClipVolume(Clip clip, float linearVolume) {
        if (clip == null || !clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            return;
        }
        FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
        float min = gainControl.getMinimum();
        float max = gainControl.getMaximum();

        if (linearVolume <= 0.0001f) {
            gainControl.setValue(min);
            return;
        }

        // Prevod lineárnej hlasitosti (0..1) na decibely
        float dB = (float) (20.0 * Math.log10(linearVolume));
        gainControl.setValue(Math.max(min, Math.min(max, dB)));
    }

    private static float clamp01(float value) {
        return Math.max(0.0f, Math.min(1.0f, value));
    }

    private static Clip loadClip(String resourcePath) {
        URL url = SoundManager.class.getResource(resourcePath);
        if (url == null) {
            System.err.println("Zvuk sa nenašiel: " + resourcePath);
            return null;
        }
        try (AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(url)) {
            Clip clip = AudioSystem.getClip();
            clip.open(audioInputStream);
            return clip;
        } catch (Exception e) {
            System.err.println("Nepodarilo sa načítať zvuk " + resourcePath + ": " + e.getMessage());
            return null;
        }
    }
}
