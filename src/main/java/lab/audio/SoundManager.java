package lab.audio;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class SoundManager {
    private final Map<String, Clip> effects = new HashMap<>();
    private Clip musicClip;
    private boolean muted = false;

    private float musicVolume = 0.20f;   // cca o 80 % tichšie než plná hlasitosť
    private float effectsVolume = 1.00f; // plná hlasitosť efektov


    public void init() {
        loadEffect("collect", "/lab/collect.wav");
        loadEffect("death", "/lab/death.wav");
        loadEffect("gameOver", "/lab/gameOver.wav");
        applyEffectsVolume();
    }

    public void loadEffect(String key, String resourcePath) {
        Clip clip = loadClip(resourcePath);
        if (clip != null) {
            effects.put(key, clip);
        }
    }

    public void playEffect(String key) {
        if (muted || effectsVolume <= 0.0f) {
            return;
        }
        Clip clip = effects.get(key);
        if (clip != null) {
            if (clip.isRunning()) {
                clip.stop();
            }
            clip.setFramePosition(0);
            applyClipVolume(clip, effectsVolume);
            clip.start();
        }
    }

    // Prehrávanie hudby v slučke
    public void playMusic() {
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

    public void stopMusic() {
        if (musicClip != null && musicClip.isRunning()) {
            musicClip.stop();
        }
    }

    public void setMusicVolume(float volume) {
        musicVolume = clamp01(volume);
        if (musicClip != null) {
            applyClipVolume(musicClip, musicVolume);
        }
    }

    public float getMusicVolume() {
        return musicVolume;
    }

    public void setEffectsVolume(float volume) {
        effectsVolume = clamp01(volume);
        applyEffectsVolume();
    }

    public float getEffectsVolume() {
        return effectsVolume;
    }

    public void setMasterVolume(float volume) {
        float clamped = clamp01(volume);
        setMusicVolume(clamped);
        setEffectsVolume(clamped);
    }

    public void setMuted(boolean value) {
        muted = value;
        if (muted) {
            stopMusic();
        } else {
            playMusic();
        }
    }

    public boolean isMuted() {
        return muted;
    }

    private void applyEffectsVolume() {
        for (Clip clip : effects.values()) {
            applyClipVolume(clip, effectsVolume);
        }
    }

    // Prevod hlasitosti do decibelov
    private void applyClipVolume(Clip clip, float linearVolume) {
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

    private float clamp01(float value) {
        return Math.max(0.0f, Math.min(1.0f, value));
    }

    // Načítanie zvukového súboru
    private Clip loadClip(String resourcePath) {
        URL url = SoundManager.class.getResource(resourcePath);
        if (url == null) {
            System.err.println("Sound file not found: " + resourcePath);
            return null;
        }
        try (AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(url)) {
            Clip clip = AudioSystem.getClip();
            clip.open(audioInputStream);
            return clip;
        } catch (Exception e) {
            System.err.println("Failed to load sound " + resourcePath + ": " + e.getMessage());
            return null;
        }
    }
}
