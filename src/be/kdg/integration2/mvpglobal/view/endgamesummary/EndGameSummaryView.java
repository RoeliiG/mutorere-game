package be.kdg.integration2.mvpglobal.view.endgamesummary;

import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class EndGameSummaryView extends VBox {
    private final Label winnerLabel;
    private final Label playTimeLabel;
    private final Label movesLabel;
    private final Label avgDurationLabel;
    private final Button viewGraphButton;

    public EndGameSummaryView(Stage stage) {
        winnerLabel = new Label("Winner: TBD");
        playTimeLabel = new Label("Total Play Time: TBD");
        movesLabel = new Label("Total Moves per Player: TBD");
        avgDurationLabel = new Label("Average Duration per Turn: TBD");
        viewGraphButton = new Button("View Move Duration Graph");

        this.setSpacing(15);
        this.getChildren().addAll(winnerLabel, playTimeLabel, movesLabel, avgDurationLabel, viewGraphButton);

        stage.setTitle("End Game Summary");
        stage.setScene(new Scene(this, 500, 300));
        stage.show();
    }

    public Label getWinnerLabel() { return winnerLabel; }
    public Label getPlayTimeLabel() { return playTimeLabel; }
    public Label getMovesLabel() { return movesLabel; }
    public Label getAvgDurationLabel() { return avgDurationLabel; }
    public Button getViewGraphButton() { return viewGraphButton; }
}
