package be.kdg.integration2.mvpglobal.view.OptionsScreen;

import be.kdg.integration2.mvpglobal.model.Board;
import be.kdg.integration2.mvpglobal.model.ComputerPlayer;
import be.kdg.integration2.mvpglobal.model.MVPModel;
import be.kdg.integration2.mvpglobal.model.Move;
import be.kdg.integration2.mvpglobal.model.statistics.GameStatisticsDatabase;
import be.kdg.integration2.mvpglobal.view.GameScreen.GameScreenPresenter;
import be.kdg.integration2.mvpglobal.view.GameScreen.GameScreenView;
import be.kdg.integration2.mvpglobal.view.SoundManager;
import be.kdg.integration2.mvpglobal.view.UISettings;
import be.kdg.integration2.mvpglobal.view.mainscreen.MainScreenPresenter;
import be.kdg.integration2.mvpglobal.view.mainscreen.MainScreenView;
import javafx.event.Event;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.net.MalformedURLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
/**
 * Presenter for the game options screen that handles player selections before starting a game.
 * Manages difficulty selection, piece color choice, and game initialization.
 */
public class OptionsScreenPresenter {
    private final MVPModel model;
    private final OptionsScreenView view;
    private final UISettings uiSettings;
    private  SoundManager soundManager;
    private Button selectedDifficultyButton = null;
    private Button selectedPieceButton = null;
    private ComputerPlayer.Difficulty selectedDifficulty = null;
    private boolean isHumanStoneBlack = true; // Deafult : Human plays as black
    private int index;
    private static String start_time;



    public OptionsScreenPresenter(MVPModel model, OptionsScreenView view, UISettings uiSettings) {
        this.model = model;
        this.view = view;
        this.uiSettings = uiSettings;
        eventHandler();
    }

    public static String getCurrentTimestamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSS"));
    }


    private void eventHandler() {
        view.getBackToMenu().setOnAction(e-> {
            Stage currentStage = (Stage) view.getScene().getWindow();

            MainScreenView mainView = new MainScreenView(uiSettings);
            new MainScreenPresenter(model, mainView, uiSettings);
            Scene scene = view.getScene();
            view.getScene().setRoot(mainView);
            if (uiSettings.styleSheetAvailable()) {
                try {
                    mainView.getStylesheets().add(uiSettings.getStyleSheetPath().toUri().toURL().toString());
                } catch (MalformedURLException ex) {

                }
            }
        });

        view.getStartGameButton().setOnAction(e -> {
            if(!model.getHumanPlayer().getplayerName().equals("Guest")) {
                start_time = getCurrentTimestamp();
                GameStatisticsDatabase.startGame(model.getHumanPlayer());
            }
            model.startNewGame(model.getHumanPlayer().getplayerName(),
                    selectedDifficulty,
                    isHumanStoneBlack
            );

            Board board = model.getGameSession().getBoard();
            Move moveHandler = new Move(board, index);
            GameScreenView boardView = new GameScreenView(board, uiSettings);
            GameScreenPresenter presenter = new GameScreenPresenter(board, new Move(board, 0), boardView,model,uiSettings,soundManager);
            Scene scene = view.getScene();
            view.getScene().setRoot(boardView);
            if (uiSettings.styleSheetAvailable()) {
                boardView.getScene().getStylesheets().removeAll();
                try {
                    boardView.getScene().getStylesheets().add(uiSettings.getStyleSheetPath().toUri().toURL().toString());
                } catch (MalformedURLException ex) {
                }
            }
            presenter.windowsHandler();
        });

        // Difficulty buttons: Allow only one selection
        setupSelection(view.getDifficultyButtons(), true);
        // Piece selection buttons
        setupSelection(view.getPieceButtons(), false);
        //Turns the button off
        view.getStartGameButton().setDisable(true);
    }

    public static String getStartTime() {
        return start_time;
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
                    //set the selected diff
                    if (button == view.getBeginnerButton()){
                        selectedDifficulty = ComputerPlayer.Difficulty.EASY;
                    } else if (button == view.getIntermediateButton()){
                        selectedDifficulty = ComputerPlayer.Difficulty.MEDIUM;
                    }else if (button == view.getAdvancedButton()){
                        selectedDifficulty = ComputerPlayer.Difficulty.HARD;
                    }
                } else {
                    selectedPieceButton = button;
                    //Set the piece color for the player
                    isHumanStoneBlack = (button == view.getBlackPiece());
                }

                // Enable or disable the button based on selections
                view.getStartGameButton().setDisable(selectedDifficultyButton == null || selectedPieceButton == null);

                // Check if both difficulty and piece buttons are selected
                if (selectedDifficultyButton != null && selectedPieceButton != null) {

                    view.getStartGameButton().setStyle(
                                    "-fx-font-size: 24px; " +
                                    "-fx-font-weight: bold; " +
                                    "-fx-background-color:#E59900; " );
                } else {
                    view.getStartGameButton().setStyle("");// Reset if not both are selected
                }

            });
        }
    }
    public void windowsHandler() {
        view.getScene().getWindow().setOnCloseRequest(event -> handleCloseEvent(event));
    }

    private void handleCloseEvent(Event event){
        final Alert stopWindow = new Alert(Alert.AlertType.CONFIRMATION);
        stopWindow.initOwner(view.getScene().getWindow());
        stopWindow.setHeaderText("You're closing the application.");
        stopWindow.setContentText("Are you sure? Unsaved data may be lost.");
        stopWindow.setTitle("WARNING!");
        stopWindow.getButtonTypes().clear();
        ButtonType noButton = new ButtonType("No");
        ButtonType yesButton = new ButtonType("Yes");
        stopWindow.getButtonTypes().addAll(yesButton, noButton);
        stopWindow.showAndWait();
        if (stopWindow.getResult() == null || stopWindow.getResult().equals(noButton)) {
            event.consume();
        } else {
            view.getScene().getWindow().hide();
        }
    }
}
