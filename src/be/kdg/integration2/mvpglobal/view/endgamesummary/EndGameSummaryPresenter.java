package be.kdg.integration2.mvpglobal.view.endgamesummary;

import be.kdg.integration2.mvpglobal.model.MVPModel;
import be.kdg.integration2.mvpglobal.model.statistics.GameStatisticsDatabase;
import be.kdg.integration2.mvpglobal.view.UISettings;
import javafx.scene.Scene;
import javafx.stage.Stage;


public class EndGameSummaryPresenter {
    private EndGameSummaryView view;
    private MVPModel model;
    private UISettings uiSettings;
    private Stage stage;


    public EndGameSummaryPresenter(EndGameSummaryView view, MVPModel model, Stage stage,UISettings uiSettings) {
        this.view = view;
        this.model = model;
        this.uiSettings = uiSettings;
        this.stage = stage;
        setupStage();
        loadGameSummary();
        setupGraphButton();


    }
    private void setupStage() {
        Scene scene = new Scene(view, 500, 300);
        stage.setTitle("End Game Summary");
        stage.setScene(scene);
        stage.setFullScreen(true);
        stage.setFullScreenExitHint("");
        stage.show();
    }


    private void loadGameSummary() {
        // Dynamically fetch the latest game ID
        int latestGameId = GameStatisticsDatabase.getLatestGameId();

        String winner = GameStatisticsDatabase.getGameWinner(latestGameId);
        view.getWinnerLabel().setText("Winner: " + winner);

        String playTime = GameStatisticsDatabase.getTotalPlayTime(latestGameId);
        view.getPlayTimeLabel().setText("Total Play Time: " + playTime);

        String moves = GameStatisticsDatabase.getTotalMovesPerPlayer(latestGameId);
        view.getMovesLabel().setText("Total Moves per Player: " + moves);

        String avgDuration = GameStatisticsDatabase.getAverageDurationPerPlayer(latestGameId);
        view.getAvgDurationLabel().setText("Average Duration per Turn: " + avgDuration);
    }


    private void setupGraphButton() {
        view.getViewGraphButton().setOnAction(e -> {
            Stage graphStage = new Stage();
            new MoveDurationGraphView(graphStage);  // Open the graph screen
        });
    }

}
