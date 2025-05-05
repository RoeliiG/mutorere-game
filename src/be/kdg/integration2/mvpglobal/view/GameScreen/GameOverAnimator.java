package be.kdg.integration2.mvpglobal.view.GameScreen;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;
import javafx.util.Duration;

public class GameOverAnimator {
    private GameScreenView gameScreenView;


    public void playGameOverAnimation(Window ownerWindow) {
        Label gameOverLabel = new Label("GAME OVER");
        gameOverLabel.setStyle("-fx-font-size: 100px; -fx-font-weight: bold; -fx-text-fill: red; -fx-effect: dropshadow(one-pass-box, black, 10, 0.5, 2, 2);");

        StackPane root = new StackPane(gameOverLabel);
        root.setStyle("-fx-background-color: rgba(0, 0, 0, 0.6);"); // dark transparent overlay

        Scene scene = new Scene(root, 1920, 1080, Color.TRANSPARENT);

        Stage overlayStage = new Stage();
        overlayStage.initOwner(ownerWindow);
        overlayStage.initStyle(StageStyle.TRANSPARENT);
        overlayStage.setScene(scene);
        overlayStage.setAlwaysOnTop(true);
        overlayStage.show();

        // Animations
        ScaleTransition scale = new ScaleTransition(Duration.seconds(1.5), gameOverLabel);
        scale.setFromX(0.2);
        scale.setFromY(0.2);
        scale.setToX(1.2);
        scale.setToY(1.2);

        FadeTransition fade = new FadeTransition(Duration.seconds(2.5), gameOverLabel);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);

        scale.play();
        fade.play();

        // Close the animation after a delay
        fade.setOnFinished(e -> {
            PauseTransition pause = new PauseTransition(Duration.seconds(2));
            pause.setOnFinished(ev -> overlayStage.close());
            pause.play();
        });
    }
}
