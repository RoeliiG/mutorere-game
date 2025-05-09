package be.kdg.integration2.mvpglobal.view.startscreen;
import javafx.animation.*;
import javafx.scene.Node;
import javafx.util.Duration;

public class StartScreenTransition extends Transition {
    private final StartScreenView view;
    private final int maxDuration;

    public StartScreenTransition(StartScreenView view, int maxDuration) {
        this.view = view;
        this.maxDuration = maxDuration;
        setCycleDuration(Duration.seconds(maxDuration));
        setCycleCount(1);
        setInterpolator(Interpolator.EASE_BOTH);

        // Initial state
        view.setOpacity(0);
        view.setScaleX(0.9);
        view.setScaleY(0.9);
    }

    @Override
    protected void interpolate(double frac) {
        // Update progress display
        view.getTimeDisplay().setText(String.format("Loading: %.1f%%", frac * 100));
        view.getTimeProgress().setProgress(frac);

        // Main view animation
        view.setOpacity(frac);
        view.setScaleX(0.9 + frac * 0.1);
        view.setScaleY(0.9 + frac * 0.1);

        // Add pulse animation to progress bar when loading is halfway
        if (frac > 0.5) {
            view.getTimeProgress().setScaleX(1 + 0.05 * Math.sin(frac * Math.PI * 10));
            view.getTimeProgress().setScaleY(1 + 0.05 * Math.sin(frac * Math.PI * 10));
        }
    }
}