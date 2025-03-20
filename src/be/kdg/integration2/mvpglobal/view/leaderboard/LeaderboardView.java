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

        leaderboardTable.getColumns().addAll(nameCol, gamesCol, winsCol, lossesCol, winPctCol);

        this.getChildren().add(leaderboardTable);
        stage.setTitle("Leaderboard");
        stage.setScene(new Scene(this, 700, 400));
        stage.show();
    }

    public TableView<PlayerStats> getLeaderboardTable() { return leaderboardTable; }

    public static class PlayerStats {
        private String playerName;
        private int gamesPlayed;
        private int wins;
        private int losses;
        private double winPercentage;

        public PlayerStats(String playerName, int gamesPlayed, int wins, int losses, double winPercentage) {
            this.playerName = playerName;
            this.gamesPlayed = gamesPlayed;
            this.wins = wins;
            this.losses = losses;
            this.winPercentage = winPercentage;
        }

        public String getPlayerName() { return playerName; }
        public int getGamesPlayed() { return gamesPlayed; }
        public int getWins() { return wins; }
        public int getLosses() { return losses; }
        public double getWinPercentage() { return winPercentage; }
    }
}
