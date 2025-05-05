package be.kdg.integration2.mvpglobal.view;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

public class SoundManager {
    private final UISettings uiSettings;
    private MediaPlayer backgroundPlayer;
    private MediaPlayer pieceClickPlayer;
    private MediaPlayer gameOverPlayer;
    private MediaPlayer statsPlayer;
    private boolean isBackgroundPlaying = false;

    public SoundManager(UISettings uiSettings) {
        this.uiSettings = uiSettings;
        initializeSounds();
    }

    private void initializeSounds() {
        try {
            // Background music (looping)
            Media backgroundSound = new Media(uiSettings.getBackgroundMusicPath().toUri().toString());
            backgroundPlayer = new MediaPlayer(backgroundSound);
            backgroundPlayer.setCycleCount(MediaPlayer.INDEFINITE);

            // Piece click sound
            Media pieceClickSound = new Media(uiSettings.getPieceClickSoundPath().toUri().toString());
            pieceClickPlayer = new MediaPlayer(pieceClickSound);

            // Game over sound
            Media gameOverSound = new Media(uiSettings.getGameOverSoundPath().toUri().toString());
            gameOverPlayer = new MediaPlayer(gameOverSound);

            // Stats screen music
            Media statsSound = new Media(uiSettings.getStatsMusicPath().toUri().toString());
            statsPlayer = new MediaPlayer(statsSound);

        } catch (Exception e) {

        }
    }

    public void playPieceClick() {
        pieceClickPlayer.stop();
        pieceClickPlayer.play();
    }

    public void playBackgroundMusic() {
        if (!isBackgroundPlaying) {
            stopAllMusic();
            backgroundPlayer.play();
            isBackgroundPlaying = true;
        }
    }


    public void playStatsMusic() {
        stopAllMusic();
        statsPlayer.play();
        isBackgroundPlaying = false;
    }

    public void playGameOver() {
        gameOverPlayer.stop();
        gameOverPlayer.play();
    }


    public void stopAllMusic() {
        backgroundPlayer.stop();
        statsPlayer.stop();
    }


}
