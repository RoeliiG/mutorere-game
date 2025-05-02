package be.kdg.integration2.mvpglobal.view.endgamesummary;

import javafx.animation.*;
import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class EndGameSummaryAnimator {

    public static void animateSummary(Label winnerLabel, VBox statsBox) {
        // Set initial styles
        winnerLabel.setOpacity(0);
        winnerLabel.setScaleX(0.8);
        winnerLabel.setScaleY(0.8);
        statsBox.setOpacity(0);
        statsBox.setTranslateY(50);

        // Winner Label Animation (scale + fade)
        ScaleTransition scaleTransition = new ScaleTransition(Duration.seconds(1), winnerLabel);
        scaleTransition.setFromX(0.8);
        scaleTransition.setFromY(0.8);
        scaleTransition.setToX(1);
        scaleTransition.setToY(1);
        scaleTransition.setInterpolator(Interpolator.EASE_OUT);

        FadeTransition fadeTransition = new FadeTransition(Duration.seconds(1), winnerLabel);
        fadeTransition.setFromValue(0);
        fadeTransition.setToValue(1);

        ParallelTransition winnerAnimation = new ParallelTransition(scaleTransition, fadeTransition);

        // Stats Box Animation (slide up + fade)
        TranslateTransition slideUp = new TranslateTransition(Duration.seconds(1), statsBox);
        slideUp.setFromY(50);
        slideUp.setToY(0);
        slideUp.setInterpolator(Interpolator.EASE_OUT);

        FadeTransition statsFade = new FadeTransition(Duration.seconds(1), statsBox);
        statsFade.setFromValue(0);
        statsFade.setToValue(1);

        ParallelTransition statsAnimation = new ParallelTransition(slideUp, statsFade);
        statsAnimation.setDelay(Duration.seconds(0.5));

        // Play both
        Platform.runLater(() -> {
            SequentialTransition totalAnimation = new SequentialTransition(winnerAnimation, statsAnimation);
            totalAnimation.play();});
    }
}
