package com.blueprinthell.audio;
import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import java.net.URL;

public class SoundManager {
    private static SoundManager instance;
    private MediaPlayer bgPlayer;

    private SoundManager() {}

    public static SoundManager getInstance() {
        if (instance == null) instance = new SoundManager();
        return instance;
    }

public void playBackgroundMusic(String path) {
    try {
        URL resource = getClass().getResource(path);
        if (resource == null) {
            return;
        }
        Media media = new Media(resource.toExternalForm());
        bgPlayer = new MediaPlayer(media);
        bgPlayer.setCycleCount(MediaPlayer.INDEFINITE);
        bgPlayer.setVolume(0.5);
        bgPlayer.play();

    } catch (Exception e) {
    }
}


    public double getVolume() { return bgPlayer != null ? bgPlayer.getVolume() : 0.5; }
    public void setVolume(double v) {  if (bgPlayer != null) {
        bgPlayer.setVolume(v);
    } else {
    } }

    public void stopBackgroundMusic() {
        if (bgPlayer != null) bgPlayer.stop();
    }

    public void playEffect(String path) {
        try {
            URL resource = getClass().getResource(path);
            if (resource == null) return;
            AudioClip clip = new AudioClip(resource.toExternalForm());
            clip.play();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
