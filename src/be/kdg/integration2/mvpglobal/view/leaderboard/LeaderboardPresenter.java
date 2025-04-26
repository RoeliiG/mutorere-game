package be.kdg.integration2.mvpglobal.view.leaderboard;

import be.kdg.integration2.mvpglobal.model.statistics.GameStatisticsDatabase;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;

public class LeaderboardPresenter {
    private final LeaderboardView view;
    private GameStatisticsDatabase database;

    public LeaderboardPresenter(LeaderboardView view) {
        this.view = view;
        loadLeaderboardData();
    }

    private void loadLeaderboardData() {
        List<LeaderboardView.PlayerStats> statsList = GameStatisticsDatabase.getLeaderboardData();
        ObservableList<LeaderboardView.PlayerStats> observableList = FXCollections.observableArrayList(statsList);
        view.getLeaderboardTable().setItems(observableList);
//        view.getLeaderboardTable().getItems().addAll(statsList);
//        System.out.println(statsList.toString());
    }
}
