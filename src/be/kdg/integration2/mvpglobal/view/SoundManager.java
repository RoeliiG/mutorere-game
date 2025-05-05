package be.kdg.integration2.mvpglobal.view;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

public class SoundManager {
    private final UISettings uiSettings;
    private MediaPlayer backgroundPlayer;
    private MediaPlayer pieceClickPlayer;
    private MediaPlayer winningGameOverPlayer;
    private MediaPlayer statsPlayer;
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

            // Piece click sound
            Media pieceClickSound = new Media(uiSettings.getPieceClickSoundPath().toUri().toString());
            pieceClickPlayer = new MediaPlayer(pieceClickSound);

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

    public void playWinningGameOver() {
        winningGameOverPlayer.stop();
        winningGameOverPlayer.play();
    }

    public void playlosingGameover() {
        losingGameOverPlayer.stop();
        losingGameOverPlayer.play();
    }


    public void stopAllMusic() {
        backgroundPlayer.stop();
    }


}
