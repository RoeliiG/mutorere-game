package be.kdg.integration2.mvpglobal.view.leaderboard;

import be.kdg.integration2.mvpglobal.view.UISettings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

public class LeaderboardView extends BorderPane {
    private final TableView<PlayerStats> leaderboardTable;
    private final Button backToMenu;

    public LeaderboardView(UISettings uiSettings) {
        this.getStyleClass().add("leaderboard-root");

        leaderboardTable = new TableView<>();
        leaderboardTable.getStyleClass().add("leaderboard-table");
        leaderboardTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Title label at the top center
        Label header = new Label("Leaderboard");
        header.getStyleClass().add("title-label");
        HBox headerBox = new HBox(header);
        headerBox.setAlignment(Pos.CENTER);
        headerBox.setPadding(new Insets(10));
        this.setTop(headerBox);

        // Table columns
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

        leaderboardTable.getColumns().addAll(
                rankCol, nameCol, gamesCol, winsCol, lossesCol,
                winPctCol, avgMovesCol, avgDurationCol
        );
        this.setCenter(leaderboardTable);

        // Bottom-left back button
        backToMenu = new Button("Back to Menu");
        backToMenu.getStyleClass().add("button");
        HBox bottomBox = new HBox(backToMenu);
        bottomBox.setAlignment(Pos.BOTTOM_LEFT);
        bottomBox.setPadding(new Insets(10));
        this.setBottom(bottomBox);

        this.setPadding(new Insets(20));
    }

    public Button getBackToMenu() {
        return backToMenu;
    }

    public TableView<PlayerStats> getLeaderboardTable() {
        return leaderboardTable;
    }

    public static class PlayerStats {
        private final int rank;
        private final String playerName;
        private final int gamesPlayed;
        private final int wins;
        private final int losses;
        private final double winPercentage;
        private final double averageMoves;
        private final double averageDuration;

        public PlayerStats(int rank, String playerName, int gamesPlayed, int wins, int losses,
                           double winPercentage, double averageMoves, double averageDuration) {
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
