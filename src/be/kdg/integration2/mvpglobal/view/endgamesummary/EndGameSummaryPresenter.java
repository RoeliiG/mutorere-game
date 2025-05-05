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
import javafx.scene.Scene;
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
    private Stage stage;
    SoundManager soundManager = MVPMain.getSoundManager();

    public EndGameSummaryPresenter(EndGameSummaryView view, MVPModel model,UISettings uiSettings) {
        this.view = view;
        this.model = model;

        this.uiSettings = uiSettings;
        loadGameSummary();
        eventHandler();
        EndGameSummaryAnimator.animateSummary(view.getWinnerLabel(), view.getStatsBox());
        Platform.runLater(() -> {
            if (soundManager != null) {
                soundManager.playStatsMusic();
            }
        });

    }


    /**
     * Loads game statistics from the database and updates the view
     */
    private void loadGameSummary() {
        // Dynamically fetch the latest game ID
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
            Stage graphStage = new Stage();
            GraphView graphView = new GraphView();
            new GraphPresenter(model,graphView,uiSettings);
            graphStage.initOwner(view.getScene().getWindow());
            graphStage.initModality(Modality.APPLICATION_MODAL);
            Scene scene = new Scene(graphView);
            graphStage.setScene(scene);
            graphStage.setTitle(uiSettings.getApplicationName()+ " - Graph");
            graphStage.setFullScreenExitHint("");
            graphStage.setFullScreen(true);

            if (uiSettings.styleSheetAvailable()) {
                graphStage.getScene().getStylesheets().removeAll();
                try{
                    graphStage.getScene().getStylesheets().add(uiSettings.getStyleSheetPath().toUri().toURL().toString());
                } catch (MalformedURLException ex) {
                }
            }
            view.getScene().getWindow().hide();
            graphStage.show();

        });


        view.getBackToMenu().setOnAction(e-> {
            Stage currentStage = (Stage) view.getScene().getWindow();

            MainScreenView mainView = new MainScreenView(uiSettings);
            new MainScreenPresenter(model, mainView, uiSettings);

            currentStage.setScene(new Scene(mainView));
            currentStage.setTitle(uiSettings.getApplicationName()+ " - Main Menu");
            currentStage.setFullScreenExitHint("");
            currentStage.setFullScreen(true);
            soundManager.playBackgroundMusic();
            if (uiSettings.styleSheetAvailable()) {
                try {
                    mainView.getStylesheets().add(uiSettings.getStyleSheetPath().toUri().toURL().toString());
                } catch (MalformedURLException ex) {

                }
            }

        });
    }

}
