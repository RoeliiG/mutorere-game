package be.kdg.integration2.mvpglobal.view.OptionsScreen;

import be.kdg.integration2.mvpglobal.model.MVPModel;
import be.kdg.integration2.mvpglobal.view.GameScreen.GameScreenPresenter;
import be.kdg.integration2.mvpglobal.view.GameScreen.GameScreenView;
import be.kdg.integration2.mvpglobal.view.UISettings;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.Pane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.net.MalformedURLException;
import java.util.List;

public class OptionsScreenPresenter {
    private MVPModel model;
    private OptionsScreenView view;
    private UISettings uiSettings;
    private Button selectedDifficultyButton = null;
    private Button selectedPieceButton = null;

    public OptionsScreenPresenter(MVPModel model, OptionsScreenView view, UISettings uiSettings) {
        this.model = model;
        this.view = view;
        this.uiSettings = uiSettings;
        eventHandler();
    }

    private void eventHandler() {
        view.getBackToMenuButton().setOnAction(e -> {
            ((Stage) view.getScene().getWindow()).hide();
        });

        view.getStartGameButton().setOnAction(e -> {
            GameScreenView gameView = new GameScreenView(uiSettings);
            GameScreenPresenter presenter = new GameScreenPresenter(model, gameView, uiSettings);
            Stage gameStage = new Stage();
            gameStage.initOwner(view.getScene().getWindow());
            gameStage.initModality(Modality.APPLICATION_MODAL);
            Scene gameScene = new Scene(gameView);
            gameStage.setScene(gameScene);
            gameStage.setTitle(uiSettings.getApplicationName() + " - Game Play");
            gameStage.setFullScreenExitHint("");
            gameStage.setFullScreen(true);

            if (uiSettings.styleSheetAvailable()) {
                gameStage.getScene().getStylesheets().removeAll();
                try {
                    gameStage.getScene().getStylesheets().add(uiSettings.getStyleSheetPath().toUri().toURL().toString());
                } catch (MalformedURLException ex) {
                }
            }
            gameStage.showAndWait();
        });

        // Difficulty buttons: Allow only one selection
        setupSelection(view.getDifficultyButtons(), true);
        // Piece selection buttons
        setupSelection(view.getPieceButtons(), false);
    }

    //Method to select onlu one button
    private void setupSelection(List<Button> buttons, boolean isDifficultyGroup) {
        for (Button button : buttons) {
            button.setOnAction(e -> {
                // Reset all buttons in the group
                for (Button b : buttons) {
                    b.setStyle(""); // Remove highlight from all buttons
                }
                // Highlight selected button
                button.setStyle("-fx-border-color: gold; -fx-border-width: 3px;");

                // Update selected button reference
                if (isDifficultyGroup) {
                    selectedDifficultyButton = button;
                } else {
                    selectedPieceButton = button;
                }

                // Check if both difficulty and piece buttons are selected
                if (selectedDifficultyButton != null && selectedPieceButton != null) {
                    view.getStartGameButton().setStyle(
                                    "-fx-font-size: 24px; " + // Larger font size
                                    "-fx-font-weight: bold; " + // Bold font
                                    "-fx-background-color:#E59900; " );
                } else {
                    view.getStartGameButton().setStyle(""); // Reset if not both are selected
                }
            });
        }
    }

    private void updateView(){

    }

}
