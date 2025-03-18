package be.kdg.integration2.mvpglobal.view.endgamesummary;

import be.kdg.integration2.mvpglobal.model.statistics.GameStatisticsDatabase;
import javafx.stage.Stage;


public class EndGameSummaryPresenter {
    private final EndGameSummaryView view;

    public EndGameSummaryPresenter(EndGameSummaryView view) {
        this.view = view;
        loadGameSummary();
        setupGraphButton();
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
