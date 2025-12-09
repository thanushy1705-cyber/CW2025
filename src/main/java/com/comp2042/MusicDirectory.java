package com.comp2042;

import javax.sound.sampled.*;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Singleton class managing all game audio.
 * Handles background music, sound effects, volume controls, and master mute.
 */
public class MusicDirectory {
    private static MusicDirectory instance;

    private Clip backgroundMusicClip;
    private String bgSource; // store resource path (e.g. "sounds/backgroundmusic.wav")
    private Map<String, Clip> soundEffectClips;
    // Volume levels (0.0 to 1.0)
    private float backgroundMusicVolume = 0.5f;
    private float upgradeLevelVolume = 0.5f;
    private float highestScoreVolume = 0.5f;
    private float gameOverVolume = 0.5f;
    // Master control - mutes sound effects but NOT background music
    private boolean masterControlEnabled = false;
    private MusicDirectory() {
        soundEffectClips = new HashMap<>();
    }

    /**
     * Gets singleton instance.
     *
     * @return MusicDirectory instance
     */
    public static MusicDirectory getInstance() {
        if (instance == null) {
            instance = new MusicDirectory();
        }
        return instance;
    }

    /**
     * Plays background music in loop.
     */
    public void playBackgroundMusic() {
        playBackgroundResource("sounds/backgroundmusic.wav");
    }

    /**
     * Plays background music from resource path.
     *
     * @param resourcePath Path to audio file
     */
    public void playBackgroundResource(String resourcePath) {
        playSound(resourcePath, true, backgroundMusicVolume, "background");
    }

    /**
     * Stops background music.
     */
    public void stopBackgroundMusic() {
        if (backgroundMusicClip != null) {
            try {
                if (backgroundMusicClip.isRunning()) {
                    backgroundMusicClip.stop();
                }
                backgroundMusicClip.close();
            } catch (Exception ignored) {}
            backgroundMusicClip = null;
            bgSource = null;
        }
    }

    /**
     * Stops and disposes background music.
     */
    public void stopAndDisposeBackground() {
        stopBackgroundMusic();
    }

    /**
     * Plays the game-over sound effect.
     * <p>
     * If Master Control is enabled, the sound is muted and a message is printed instead.
     * Otherwise, the "gameover.wav" sound file is played once at the configured volume.
     * </p>
     */
    public void playGameOver() {
        if (!masterControlEnabled) {
            playSound("sounds/gameover.wav", false, gameOverVolume, "gameover");
        } else {
            System.out.println("🔇 Game Over sound blocked by Master Control");
        }
    }

    /**
     * Stops and disposes background music.
     */
    public void playHighestScore() {
        if (!masterControlEnabled) {
            playSound("sounds/highestscore.wav", false, highestScoreVolume, "highestscore");
        } else {
            System.out.println("🔇 Highest Score sound blocked by Master Control");
        }
    }

    /**
     * Plays upgrade level sound.
     */
    public void playUpgradeLevel() {
        if (!masterControlEnabled) {
            playSound("sounds/upgradelevel.wav", false, upgradeLevelVolume, "upgradelevel");
        } else {
            System.out.println("🔇 Upgrade Level sound blocked by Master Control");
        }
    }

    /**
     * Plays click sound.
     */
    public void playClickSound() {
        if (!masterControlEnabled) {
            playSound("sounds/click.wav", false, 0.5f, "click");
        } else {
            System.out.println("🔇 Click sound blocked by Master Control");
        }
    }

    /**
     * Main method to play sounds with volume control.
     *
     * - If loop == true -> treats as background music; avoids duplicate playback if same resource already playing.
     * - If loop == false -> plays a one-shot sound effect, closes the clip after playback to free resources.
     */
    private synchronized void playSound(String soundFile, boolean loop, float volume, String identifier) {
        try {
            URL soundURL = getClass().getClassLoader().getResource(soundFile);
            if (soundURL == null) {
                System.err.println("Sound file not found: " + soundFile + " (check path; resources should be on classpath)");
                return;
            }

            // If loop (background)
            if (loop) {
                // If same source is already playing, do nothing
                if (bgSource != null && bgSource.equals(soundFile) && backgroundMusicClip != null && backgroundMusicClip.isRunning()) {
                    System.out.println("MusicDirectory: background already playing, skipping duplicate start for: " + soundFile);
                    return;
                }

                // If a different background clip is playing, stop & close it first
                if (backgroundMusicClip != null) {
                    try {
                        if (backgroundMusicClip.isRunning()) backgroundMusicClip.stop();
                        backgroundMusicClip.close();
                    } catch (Exception ignored) {}
                    backgroundMusicClip = null;
                    bgSource = null;
                }

                // Create and start new background clip
                AudioInputStream audioStream = AudioSystem.getAudioInputStream(soundURL);
                Clip clip = AudioSystem.getClip();
                clip.open(audioStream);

                setClipVolume(clip, volume);

                clip.loop(Clip.LOOP_CONTINUOUSLY);
                backgroundMusicClip = clip;
                bgSource = soundFile;

                System.out.println("🎵 Background music playing: " + soundFile + " at " + (int)(volume * 100) + "%");

                return;
            }
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(soundURL);
            Clip clip = AudioSystem.getClip();
            clip.open(audioStream);
            setClipVolume(clip, volume);

            String key = identifier + "_" + System.nanoTime();
            soundEffectClips.put(key, clip);

            // Add listener to close and remove when done
            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    try {
                        clip.close();
                    } catch (Exception ignored) {}
                    soundEffectClips.remove(key);
                    // System.out.println("Sound effect finished and disposed: " + identifier);
                }
            });

            clip.start();
            System.out.println("🔊 Playing SFX: " + identifier + " at " + (int)(volume * 100) + "%");

        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.err.println("Error playing sound: " + soundFile);
            e.printStackTrace();
        }
    }

    /**
     * Set volume for a clip (0.0 to 1.0)
     */
    private void setClipVolume(Clip clip, float volume) {
        if (clip != null) {
            try {
                if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                    FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                    // Convert 0.0-1.0 to decibels
                    float dB = (float) (Math.log(Math.max(volume, 0.0001f)) / Math.log(10.0) * 20.0);
                    // Clamp to device's allowed range
                    dB = Math.max(gainControl.getMinimum(), Math.min(dB, gainControl.getMaximum()));
                    gainControl.setValue(dB);
                }
            } catch (Exception e) {
            }
        }
    }

    // ===== VOLUME SETTERS =====

    /**
     * Set background music volume (0-100)
     */
    public void setBackgroundMusicVolume(double volume) {
        backgroundMusicVolume = (float) (volume / 100.0);
        if (backgroundMusicClip != null) {
            setClipVolume(backgroundMusicClip, backgroundMusicVolume);
        }
        System.out.println("🎵 Background music volume set to: " + (int)volume + "%");
    }

    /**
     * Set upgrade level volume (0-100)
     */
    public void setUpgradeLevelVolume(double volume) {
        upgradeLevelVolume = (float) (volume / 100.0);
        System.out.println("🔊 Upgrade level volume set to: " + (int)volume + "%");
    }

    /**
     * Set highest score volume (0-100)
     */
    public void setHighestScoreVolume(double volume) {
        highestScoreVolume = (float) (volume / 100.0);
        System.out.println("🔊 Highest score volume set to: " + (int)volume + "%");
    }

    /**
     * Set game over volume (0-100)
     */
    public void setGameOverVolume(double volume) {
        gameOverVolume = (float) (volume / 100.0);
        System.out.println("🔊 Game over volume set to: " + (int)volume + "%");
    }

    /**
     * MASTER CONTROL - When enabled, mutes all sound effects EXCEPT background music
     */
    public void setMasterControl(boolean enabled) {
        masterControlEnabled = enabled;

        if (enabled) {
            System.out.println("🔇 Master Control ON - Sound effects muted (background music still plays)");
            // optionally stop any currently playing SFX
            for (Map.Entry<String, Clip> e : soundEffectClips.entrySet()) {
                try {
                    Clip c = e.getValue();
                    if (c != null && c.isRunning()) {
                        c.stop();
                        c.close();
                    }
                } catch (Exception ignored) {}
            }
            soundEffectClips.clear();
        } else {
            System.out.println("🔊 Master Control OFF - Sound effects enabled");
        }
    }

    /**
     * Get master control state
     */
    public boolean isMasterControlEnabled() {
        return masterControlEnabled;
    }
}
