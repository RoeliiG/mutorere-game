package be.kdg.integration2.mvpglobal.view.endgamesummary;

import be.kdg.integration2.mvpglobal.view.UISettings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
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
    private UISettings uiSettings;
    private Stage stage;
    private StackPane stackPane;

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

    }

    private void layoutNodes() {
        // Set the background and border for the entire screen (BorderPane)
        this.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #c4a484, #a3754a); " +
                        "-fx-border-color: #6d4c41; " +
                        "-fx-border-width: 10px; " +
                        "-fx-border-style: solid; " +
                        "-fx-padding: 20px;"
        );

        // Create VBox for the stats labels
        VBox statsVBox = new VBox();
        statsVBox.setSpacing(20);
        statsVBox.setPadding(new Insets(10, 10, 10, 10));

        // Create a Line separator
        Line separatorLine = new Line();
        separatorLine.setStartX(0);
        separatorLine.setEndX(300); // Adjust as needed to suit your layout
        separatorLine.setStrokeWidth(2);
        separatorLine.setStroke(Color.WHITE); // Color of the line

        // Add labels and separator to VBox
        statsVBox.getChildren().addAll(winnerLabel, playTimeLabel, movesLabel, avgDurationLabel, separatorLine);

        // Style labels manually
        for (Label label : new Label[]{winnerLabel, playTimeLabel, movesLabel, avgDurationLabel}) {
            label.setStyle(
                    "-fx-font-size:32px;" +
                            "-fx-text-fill: white;" +
                            "-fx-font-weight: bold;"
            );
        }

        // Create a StackPane to center the VBox (this will ensure the VBox is centered on the screen)
        StackPane centerPane = new StackPane(statsVBox);
        StackPane.setAlignment(statsVBox, Pos.CENTER);  // This ensures it is centered both horizontally and vertically

        // Style the button manually
        viewGraphButton.setStyle(
                "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 12px 30px;" +
                        "-fx-background-radius: 8px;" +
                        "-fx-border-radius: 8px;" +
                        "-fx-text-fill: #3e2723;" +
                        "-fx-background-color: linear-gradient(to bottom, #a3754a, #8b5e3c);" +
                        "-fx-border-color: #6d4c41;" +
                        "-fx-border-width: 2px;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.4), 5, 0.4, 0, 2);"
        );

        // Align the button at the bottom center
        BorderPane.setAlignment(viewGraphButton, Pos.CENTER);

        // Set the VBox (with centered labels) in the center of the BorderPane
        this.setCenter(centerPane);

        // Set the viewGraphButton at the bottom of the BorderPane
        this.setBottom(viewGraphButton);
    }





    public Label getWinnerLabel() { return winnerLabel; }
    public Label getPlayTimeLabel() { return playTimeLabel; }
    public Label getMovesLabel() { return movesLabel; }
    public Label getAvgDurationLabel() { return avgDurationLabel; }
    public Button getViewGraphButton() { return viewGraphButton; }

}