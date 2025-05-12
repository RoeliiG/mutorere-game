package be.kdg.integration2.mvpglobal.view.TransitionUtil;

import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.Node;
import javafx.stage.Stage;
import javafx.util.Duration;

    public class FadeInTransition {
        public static void fadeIn(Node node, int durationMillis) {
            FadeTransition ft = new FadeTransition(Duration.millis(durationMillis), node);
            ft.setFromValue(0);
            ft.setToValue(1);
            ft.play();
        }

        public static void fadeOut(Node node, int durationMillis, Runnable onFinished) {
            FadeTransition ft = new FadeTransition(Duration.millis(durationMillis), node);
            ft.setFromValue(1);
            ft.setToValue(0);
            ft.setOnFinished(e -> onFinished.run());
            ft.play();
        }

        public static void fadeInAll(Node... nodes) {
            for (int i = 0; i < nodes.length; i++) {
                Node node = nodes[i];
                node.setOpacity(0);
                FadeTransition ft = new FadeTransition(Duration.millis(300), node);
                ft.setFromValue(0);
                ft.setToValue(1);
                ft.setDelay(Duration.millis(i * 100)); // Staggered delay
                ft.play();
            }
        }
    }
