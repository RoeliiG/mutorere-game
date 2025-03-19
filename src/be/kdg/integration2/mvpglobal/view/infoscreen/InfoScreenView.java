package be.kdg.integration2.mvpglobal.view.infoscreen;

import be.kdg.integration2.mvpglobal.view.UISettings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.text.Font;

public class InfoScreenView extends BorderPane{

    private UISettings uiSettings;
    private TextArea rulesText;
    private Button exitButton;
    private Button mainMenuButton;
    private Button startButton;

    public InfoScreenView(UISettings uiSettings) {
        this.uiSettings = uiSettings;
        initialiseNodes();
        layoutNodes();
    }

    private void initialiseNodes() {
       Label titleLabel = new Label("Rules");
       titleLabel.setFont(Font.font("Arial",20));

       rulesText = new TextArea();
       rulesText.setEditable(false);
       rulesText.setWrapText(true);
       rulesText.setText(
               "Rules to Play Mu Torere: \n" +
            "1. Players take turns moving one piece at a time.\n" +
            "2. Legal Moves:\n" +
                "•\tA piece can move to an adjacent empty outer point (clockwise or counterclockwise).\n" +
                "•\tA piece can move to the center (putahi) only if the moved piece is adjacent to an opponent’s piece." +
                       "•\tA piece cannot jump over another piece." +
                       "•\tA piece cannot move from the center to just any space—only to an adjacent empty outer point." +

            "3. Winning Condition:" +
                "•\tA player loses if they cannot make a legal move." +
                "•\tThe opponent wins the game." +


            "Optional Extra Clarifications\n" +
                 "•\tThe game starts with each player’s four pieces placed on four adjacent outer points.\n" +
                 "•\tThe center (putahi) starts empty.\n" +
                 "•\tThe game continues until one player is completely blocked from making any legal moves."
       );

       exitButton = new Button("Exit");
       mainMenuButton = new Button("Main Menu");
       startButton = new Button("Start");
    }

    private void layoutNodes() {

        setTop(new Label("Rules"));
        setAlignment(getTop(), Pos.TOP_CENTER);


        setCenter(rulesText);
        setMargin(rulesText, new Insets(10));


        HBox buttonBox = new HBox(10);
        buttonBox.getChildren().addAll(exitButton,mainMenuButton,startButton);
        setBottom(buttonBox);
        setMargin(buttonBox, new Insets(10));

    }

    public Button getExitButton() {
        return exitButton;
    }

    public Button getMainMenuButton() {
        return mainMenuButton;
    }

    public Button getStartButton() {
        return startButton;
    }
}
