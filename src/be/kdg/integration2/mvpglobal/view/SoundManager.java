package be.kdg.integration2.mvpglobal.view;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

public class SoundManager {
    private final UISettings uiSettings;
    private MediaPlayer backgroundPlayer;
    private MediaPlayer pieceClickPlayer;
    private MediaPlayer winningGameOverPlayer;
    private MediaPlayer alertPlayer;
    private MediaPlayer losingGameOverPlayer;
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
            backgroundPlayer.setVolume(0.25);

            // Piece click sound
            Media pieceClickSound = new Media(uiSettings.getPieceClickSoundPath().toUri().toString());
            pieceClickPlayer = new MediaPlayer(pieceClickSound);
            pieceClickPlayer.setVolume(1);

            Media alertSound = new Media(uiSettings.getAlertPath().toUri().toString());
            alertPlayer = new MediaPlayer(alertSound);

            // Game over sound for when you win
            Media gameOverSound = new Media(uiSettings.getWinningGameOverPath().toUri().toString());
            winningGameOverPlayer = new MediaPlayer(gameOverSound);

            //Game over sound for when you lose
            Media losingGameOver = new Media(uiSettings.getLosingGameOverPath().toUri().toString());
            losingGameOverPlayer = new MediaPlayer(losingGameOver);

        } catch (Exception e) {

        }
    }

    public void playPieceClick() {
        pieceClickPlayer.seek(Duration.ZERO); // Rewind to start
        pieceClickPlayer.play();
    }

    public void playAlert() {
        alertPlayer.seek(Duration.ZERO);
        alertPlayer.play();
    }

    public void playBackgroundMusic() {
        if (!isBackgroundPlaying) {
            stopAllMusic();
            backgroundPlayer.play();
            isBackgroundPlaying = true;
        }
    }

    public void playWinningGameOver() {
        winningGameOverPlayer.seek(Duration.ZERO);
        winningGameOverPlayer.play();
    }

    public void playLosingGameOver() {
        losingGameOverPlayer.seek(Duration.ZERO);
        losingGameOverPlayer.play();
    }


    public void stopAllMusic() {
        backgroundPlayer.seek(Duration.ZERO);
    }


}
