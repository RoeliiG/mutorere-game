package be.kdg.integration2.mvpglobal.view.leaderboard;

import be.kdg.integration2.mvpglobal.view.UISettings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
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

        // Styling matching the main screen (brownish theme, borders, shadows, gradient look)
        leaderboardTable.setStyle(
                "-fx-background-color: transparent;" +  // Make the background transparent to inherit VBox background
                        "-fx-control-inner-background: #D2A679;" +  // Table background (light brown)
                        "-fx-table-cell-border-color: #8B5C2C;" +  // Cell border color
                        "-fx-font-size: 14px;" +
                        "-fx-selection-bar: #A0522D;" +  // Selection bar color
                        "-fx-selection-bar-non-focused: #CD853F;" +
                        "-fx-border-radius: 15;"
        );
        leaderboardTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        this.setPadding(new Insets(30));
        this.setSpacing(20);
        this.setStyle("-fx-background-color: linear-gradient(#c69c6d, #8b5c2c); " +
                "-fx-border-color: #5c3a1e; -fx-border-width: 5; -fx-border-radius: 15; " +
                "-fx-background-radius: 15; -fx-effect: dropshadow(gaussian, #3e2723, 10, 0.5, 0, 0);");

        this.getChildren().add(leaderboardTable);
        stage.setTitle("Leaderboard");
        Scene scene = new Scene(this, 1000, 500);

        stage.setScene(scene);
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
