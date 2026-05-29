package org.timeloop.game;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;

public class SoundEngine {

    /**
     * Plays a .wav sound effect from the specified file path.
     * 
     * @param filePath The path to the sound file.
     */
    public static void playSound(String filePath) {
        try {
            File soundFile = new File(filePath);
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(soundFile);
            Clip clip = AudioSystem.getClip();
            clip.open(audioStream);
            clip.start();
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.err.println("Error: Failed to play sound at " + filePath);
            e.printStackTrace();
        }
    }
}
