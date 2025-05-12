package be.kdg.integration2.mvpglobal.view.leaderboard;

import be.kdg.integration2.mvpglobal.view.TransitionUtil.FadeInTransition;
import be.kdg.integration2.mvpglobal.view.UISettings;
import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.util.Duration;

public class LeaderboardView extends BorderPane {
    private final TableView<PlayerStats> leaderboardTable;
    private final Button backToMenu;
    private final Label header;

    public LeaderboardView(UISettings uiSettings) {
        this.getStyleClass().add("leaderboard-root");
        this.setOpacity(0); // Start invisible for fade-in

        // Create table with animation properties
        leaderboardTable = new TableView<>();
        leaderboardTable.getStyleClass().add("leaderboard-table");
        leaderboardTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        leaderboardTable.setOpacity(0); // Start invisible

        // Title label with animation setup
        header = new Label("Leaderboard");
        header.getStyleClass().add("title-label");
        header.setOpacity(0); // Start invisible
        HBox headerBox = new HBox(header);
        headerBox.setAlignment(Pos.CENTER);
        headerBox.setPadding(new Insets(10));
        this.setTop(headerBox);

        // Table columns
        TableColumn<PlayerStats, Integer> rankCol = createColumn("Rank", "rank", 60);
        TableColumn<PlayerStats, String> nameCol = createColumn("Player", "playerName", 150);
        TableColumn<PlayerStats, Integer> gamesCol = createColumn("Games", "gamesPlayed", 80);
        TableColumn<PlayerStats, Integer> winsCol = createColumn("Wins", "wins", 80);
        TableColumn<PlayerStats, Integer> lossesCol = createColumn("Losses", "losses", 80);
        TableColumn<PlayerStats, Double> winPctCol = createColumn("Win %", "winPercentage", 80);
        TableColumn<PlayerStats, Double> avgMovesCol = createColumn("Avg Moves", "averageMoves", 100);
        TableColumn<PlayerStats, Double> avgDurationCol = createColumn("Avg Duration", "averageDuration", 120);

        leaderboardTable.getColumns().addAll(
                rankCol, nameCol, gamesCol, winsCol, lossesCol,
                winPctCol, avgMovesCol, avgDurationCol
        );
        this.setCenter(leaderboardTable);

        // Back button with animation
        backToMenu = new Button("Back to Menu");
        backToMenu.getStyleClass().add("button");
        backToMenu.setOpacity(0); // Start invisible
        HBox bottomBox = new HBox(backToMenu);
        bottomBox.setAlignment(Pos.BOTTOM_LEFT);
        bottomBox.setPadding(new Insets(10));
        this.setBottom(bottomBox);

        this.setPadding(new Insets(20));

        // Apply animations when the view is shown
        initializeAnimations();
    }

    private <T> TableColumn<PlayerStats, T> createColumn(String title, String property, double minWidth) {
        TableColumn<PlayerStats, T> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        column.setMinWidth(minWidth);
        column.setStyle("-fx-alignment: CENTER;");
        return column;
    }

    private void initializeAnimations() {
        // Fade in the entire view first
        FadeInTransition.fadeIn(this, 500);

        // Then animate header
        Timeline headerAnimation = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(header.scaleXProperty(), 0.5),
                        new KeyValue(header.scaleYProperty(), 0.5),
                        new KeyValue(header.opacityProperty(), 0)
                ),
                new KeyFrame(Duration.millis(500),
                        new KeyValue(header.scaleXProperty(), 1.1),
                        new KeyValue(header.scaleYProperty(), 1.1),
                        new KeyValue(header.opacityProperty(), 1)
                ),
                new KeyFrame(Duration.millis(700),
                        new KeyValue(header.scaleXProperty(), 1),
                        new KeyValue(header.scaleYProperty(), 1)
                )
        );
        headerAnimation.play();

        // Animate table rows sequentially
        PauseTransition tableDelay = new PauseTransition(Duration.millis(300));
        tableDelay.setOnFinished(e -> {
            FadeInTransition.fadeIn(leaderboardTable, 800);

            // Row animation (if data is already loaded)
            if (!leaderboardTable.getItems().isEmpty()) {
                for (int i = 0; i < leaderboardTable.getItems().size(); i++) {
                    final int index = i;
                    PauseTransition rowDelay = new PauseTransition(Duration.millis(100 * i));
                    rowDelay.setOnFinished(ev -> {
                        if (index < leaderboardTable.getItems().size()) {
                            leaderboardTable.getSelectionModel().select(index);
                            leaderboardTable.scrollTo(index);
                        }
                    });
                    rowDelay.play();
                }
            }
        });
        tableDelay.play();

        // Animate button last
        PauseTransition buttonDelay = new PauseTransition(Duration.millis(1000));
        buttonDelay.setOnFinished(e -> {
            FadeInTransition.fadeIn(backToMenu, 500);

            // Add hover effect
            backToMenu.setOnMouseEntered(ev -> {
                ScaleTransition st = new ScaleTransition(Duration.millis(200), backToMenu);
                st.setToX(1.05);
                st.setToY(1.05);
                st.play();
            });

            backToMenu.setOnMouseExited(ev -> {
                ScaleTransition st = new ScaleTransition(Duration.millis(200), backToMenu);
                st.setToX(1.0);
                st.setToY(1.0);
                st.play();
            });
        });
        buttonDelay.play();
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
