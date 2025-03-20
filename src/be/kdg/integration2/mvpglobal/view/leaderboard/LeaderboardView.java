package be.kdg.integration2.mvpglobal.view.leaderboard;

import be.kdg.integration2.mvpglobal.view.UISettings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class LeaderboardView extends VBox {
    private final TableView<PlayerStats> leaderboardTable;
    private UISettings uiSettings;

    public LeaderboardView(UISettings uiSettings, Stage stage) {
        this.uiSettings = uiSettings;
        leaderboardTable = new TableView<>();

        TableColumn<PlayerStats, Integer> rankCol = new TableColumn<>("Rank");
        rankCol.setCellValueFactory(new PropertyValueFactory<>("rank"));

        TableColumn<PlayerStats, String> nameCol = new TableColumn<>("Player");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("playerName"));

        TableColumn<PlayerStats, Integer> gamesCol = new TableColumn<>("Games");
        gamesCol.setCellValueFactory(new PropertyValueFactory<>("gamesPlayed"));

        TableColumn<PlayerStats, Integer> winsCol = new TableColumn<>("Wins");
        winsCol.setCellValueFactory(new PropertyValueFactory<>("wins"));

        TableColumn<PlayerStats, Integer> lossesCol = new TableColumn<>("Losses");
        lossesCol.setCellValueFactory(new PropertyValueFactory<>("losses"));

        TableColumn<PlayerStats, Double> winPctCol = new TableColumn<>("Win %");
        winPctCol.setCellValueFactory(new PropertyValueFactory<>("winPercentage"));

        TableColumn<PlayerStats, Double> avgMovesCol = new TableColumn<>("Avg Moves");
        avgMovesCol.setCellValueFactory(new PropertyValueFactory<>("averageMoves"));

        TableColumn<PlayerStats, Double> avgDurationCol = new TableColumn<>("Avg Duration per Move");
        avgDurationCol.setCellValueFactory(new PropertyValueFactory<>("averageDuration"));

        leaderboardTable.getColumns().addAll(rankCol, nameCol, gamesCol, winsCol, lossesCol, winPctCol, avgMovesCol, avgDurationCol);

        this.getChildren().add(leaderboardTable);
        stage.setTitle("Leaderboard");
        stage.setScene(new Scene(this, 1000, 500));
        stage.show();
    }

    public TableView<PlayerStats> getLeaderboardTable() { return leaderboardTable; }

    public static class PlayerStats {
        private int rank;
        private String playerName;
        private int gamesPlayed;
        private int wins;
        private int losses;
        private double winPercentage;
        private double averageMoves;
        private double averageDuration;

        public PlayerStats(int rank, String playerName, int gamesPlayed, int wins, int losses, double winPercentage, double averageMoves, double averageDuration) {
            this.rank = rank;
            this.playerName = playerName;
            this.gamesPlayed = gamesPlayed;
            this.wins = wins;
            this.losses = losses;
            this.winPercentage = winPercentage;
            this.averageMoves = averageMoves;
            this.averageDuration = averageDuration;
        }

        public int getRank() { return rank; }
        public String getPlayerName() { return playerName; }
        public int getGamesPlayed() { return gamesPlayed; }
        public int getWins() { return wins; }
        public int getLosses() { return losses; }
        public double getWinPercentage() { return winPercentage; }
        public double getAverageMoves() { return averageMoves; }
        public double getAverageDuration() { return averageDuration; }
    }
}
