package be.kdg.integration2.mvpglobal.view.endgamesummary;

import be.kdg.integration2.mvpglobal.MVPMain;
import be.kdg.integration2.mvpglobal.model.MVPModel;
import be.kdg.integration2.mvpglobal.model.statistics.GameStatisticsDatabase;
import be.kdg.integration2.mvpglobal.view.SoundManager;
import be.kdg.integration2.mvpglobal.view.UISettings;
import be.kdg.integration2.mvpglobal.view.graphScreen.GraphPresenter;
import be.kdg.integration2.mvpglobal.view.graphScreen.GraphView;
import be.kdg.integration2.mvpglobal.view.mainscreen.MainScreenPresenter;
import be.kdg.integration2.mvpglobal.view.mainscreen.MainScreenView;
import javafx.application.Platform;
import javafx.event.Event;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.awt.event.ActionEvent;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.MalformedURLException;

/**
 * Presenter for the end game summary screen that displays game results and statistics
 */
public class EndGameSummaryPresenter {
    private final EndGameSummaryView view;
    private final MVPModel model;
    private final UISettings uiSettings;
    SoundManager soundManager = MVPMain.getSoundManager();

    public EndGameSummaryPresenter(EndGameSummaryView view, MVPModel model,UISettings uiSettings) {
        this.view = view;
        this.model = model;
        this.uiSettings = uiSettings;
        loadGameSummary();
        eventHandler();
        EndGameSummaryAnimator.animateSummary(view.getWinnerLabel(), view.getStatsBox());


    }


    /**
     * Loads game statistics from the database and updates the view
     */
    private void loadGameSummary() {
        if (model.getHumanPlayer().getplayerName().equals("Guest")) {
            if (!model.getGameSession().isHumanTurn()) {
                view.getWinnerLabel().setText("Winner: Guest");
            } else {
                view.getWinnerLabel().setText("Winner: AI");
            }
            view.getPlayTimeLabel().setText("Total Play Time: 00:00:00");
            view.getMovesLabel().setText("Total Moves per Player: 0");
            view.getAvgDurationLabel().setText("Average Duration per Turn: 00:00:00");
            return;
        }

        int latestGameId = GameStatisticsDatabase.getLatestGameId();

        String winner = GameStatisticsDatabase.getGameWinner(latestGameId);
        view.getWinnerLabel().setText("Winner: " + winner);

        String playTime = GameStatisticsDatabase.getTrimmedPlayTime(latestGameId);
        view.getPlayTimeLabel().setText("Total Play Time: " + playTime);

        String moves = GameStatisticsDatabase.getTotalMovesPerPlayer(latestGameId);
        view.getMovesLabel().setText("Total Moves per Player: " + moves);

        String avgDuration = GameStatisticsDatabase.getTrimmedAverageDurationPerPlayer(latestGameId);
        view.getAvgDurationLabel().setText("Average Duration per Turn: " + avgDuration);
    }


    private void eventHandler() {


        view.getViewGraphButton().setOnAction(e -> {
            GraphView graphView = new GraphView();
            GraphPresenter presenter=new GraphPresenter(model,graphView,uiSettings);
            Scene scene = graphView.getScene();
            view.getScene().setRoot(graphView);
            if (uiSettings.styleSheetAvailable()) {
                graphView.getScene().getStylesheets().removeAll();
                try{
                    graphView.getScene().getStylesheets().add(uiSettings.getStyleSheetPath().toUri().toURL().toString());
                } catch (MalformedURLException ex) {
                }
            }
            presenter.windowsHandler();
        });


        view.getBackToMenu().setOnAction(e-> {
            MainScreenView mainView = new MainScreenView(uiSettings);
            MainScreenPresenter presenter = new MainScreenPresenter(model, mainView, uiSettings);
            Scene scene = view.getScene();
            view.getScene().setRoot(mainView);
            soundManager.playBackgroundMusic();
            if (uiSettings.styleSheetAvailable()) {
                try {
                    mainView.getStylesheets().add(uiSettings.getStyleSheetPath().toUri().toURL().toString());
                } catch (MalformedURLException ex) {

                }
            }
            presenter.windowsHandler();
        });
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
