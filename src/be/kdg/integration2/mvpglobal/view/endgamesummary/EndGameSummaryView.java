package be.kdg.integration2.mvpglobal.view.endgamesummary;

import be.kdg.integration2.mvpglobal.view.UISettings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.stage.Stage;

public class EndGameSummaryView extends BorderPane {
    private Label winnerLabel;
    private Label playTimeLabel;
    private Label movesLabel;
    private Label avgDurationLabel;
    private Button viewGraphButton;
    private final UISettings uiSettings;
    private Stage stage;
    private StackPane stackPane;
    private Button backToMenu;
    private VBox statsBox;


    public EndGameSummaryView( UISettings uiSettings) {
        this.uiSettings = uiSettings;
        initializeNodes();
        layoutNodes();
    }

    private void initializeNodes() {
        winnerLabel = new Label("Winner: ");
        winnerLabel.getStyleClass().add("title-label");
        playTimeLabel = new Label("Total Play Time: ");
        movesLabel = new Label("Total Moves per Player: ");
        avgDurationLabel = new Label("Average Duration per Turn: ");
        viewGraphButton = new Button("View Move Duration Graph");
        backToMenu = new Button("Back to Menu");
    }

    private void layoutNodes() {

        winnerLabel.setAlignment(Pos.CENTER);
        BorderPane.setAlignment(winnerLabel, Pos.CENTER);
        this.setTop(winnerLabel);
        BorderPane.setMargin(winnerLabel, new Insets(30, 0, 10, 0));

        Line separatorLine = new Line();
        separatorLine.setStartX(0);
        separatorLine.setEndX(300);
        separatorLine.setStrokeWidth(2);
        separatorLine.setStroke(Color.WHITE);

        Line separatorLine2 = new Line();
        separatorLine2.setStartX(0);
        separatorLine2.setEndX(300);
        separatorLine2.setStrokeWidth(2);
        separatorLine2.setStroke(Color.WHITE);

        statsBox = new VBox(15);
        statsBox.getChildren().addAll(playTimeLabel,separatorLine, movesLabel, separatorLine2, avgDurationLabel);
        statsBox.setAlignment(Pos.CENTER);
        statsBox.setPadding(new Insets(30));
        statsBox.setStyle("-fx-background-color: rgba(255,255,255,0.1); " +
                "-fx-border-color: white; " +
                "-fx-border-radius: 10; " +
                "-fx-background-radius: 10;");

        StackPane centerPane = new StackPane(statsBox);
        centerPane.setPadding(new Insets(20));
        centerPane.setAlignment(Pos.CENTER);
        this.setCenter(centerPane);

        HBox leftBox = new HBox(backToMenu);
        leftBox.setAlignment(Pos.BOTTOM_LEFT);
        leftBox.setPadding(new Insets(10));

        HBox rightBox = new HBox(viewGraphButton);
        rightBox.setAlignment(Pos.BOTTOM_RIGHT);
        rightBox.setPadding(new Insets(10));

        BorderPane bottomPane = new BorderPane();
        bottomPane.setLeft(leftBox);
        bottomPane.setRight(rightBox);

        this.setBottom(bottomPane);
    }





    public Label getWinnerLabel() { return winnerLabel; }
    public Label getPlayTimeLabel() { return playTimeLabel; }
    public Label getMovesLabel() { return movesLabel; }
    public Label getAvgDurationLabel() { return avgDurationLabel; }
    public Button getViewGraphButton() { return viewGraphButton; }

    public VBox getStatsBox() {
        return statsBox;
    }
    public Button getBackToMenu() { return backToMenu; }

}