package be.kdg.integration2.mvpglobal.view.mainscreen;

import be.kdg.integration2.mvpglobal.view.UISettings;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.layout.*;
import javafx.scene.control.*;
import javafx.scene.canvas.Canvas;
import javafx.geometry.Pos;
import javafx.scene.paint.Color;

import java.nio.file.Files;

public class MainScreenView extends BorderPane {

    private MenuItem exitMI;
    private MenuItem saveMI;
    private MenuItem loadMI;
    private MenuItem settingsMI;
    private MenuItem aboutMI;
    private MenuItem infoMI;
    private Button testButton;
    private UISettings uiSettings;
    private MenuItem loginButton;
    private MenuItem endGameMI;
    private Button startButton;
    private Button leaderboardButton;
    private Button rulesButton;
    private Button exitButton;

    public MainScreenView(UISettings uiSettings) {
        this.uiSettings = uiSettings;
        initialiseNodes();
        layoutNodes();
    }

    private void initialiseNodes() {
        this.exitMI = new MenuItem("Exit");
        this.saveMI = new MenuItem("Save");
        this.loadMI = new MenuItem("Load");
        this.settingsMI = new MenuItem("Settings");
        this.aboutMI = new MenuItem("About");
        this.infoMI = new MenuItem("Info");
        this.testButton = new Button("Test of Rule Based System");
        this.loginButton = new MenuItem("Login");
        this.endGameMI = new MenuItem("End Game Example");

        // Initialize buttons and set their CSS IDs
        this.startButton = new Button("Start");
        this.leaderboardButton = new Button("Leaderboard");
        this.rulesButton = new Button("Rules");
        this.exitButton = new Button("Exit");
        this.testButton.setId("testButton");

        startButton.getStyleClass().add("button");
        leaderboardButton.getStyleClass().add("button");
        rulesButton.getStyleClass().add("button");
        exitButton.getStyleClass().add("button");
    }

    private void layoutNodes() {
        // Create the menu bar
        Menu menuFile = new Menu("Game", null, loginButton, new SeparatorMenuItem(), settingsMI, endGameMI, new SeparatorMenuItem(), saveMI, exitMI);
        Menu menuHelp = new Menu("Help", null, aboutMI, infoMI);
        MenuBar menuBar = new MenuBar(menuFile, menuHelp);
        menuFile.getStyleClass().add("label");
        Label title = new Label("Mū Tōrere ");
        title.getStyleClass().add("title-label");
        setTop(menuBar);


        // Create a button panel
        VBox buttonPanel = new VBox(20); // 10 is the spacing between buttons
        buttonPanel.getChildren().addAll(title,startButton, leaderboardButton, rulesButton, exitButton);
        buttonPanel.setAlignment(Pos.CENTER); // Center the buttons vertically

        // Add the button panel to the center of the BorderPane
        setCenter(buttonPanel);

        // Add the test button to the bottom
        setBottom(testButton);

        if (Files.exists(uiSettings.getStyleSheetPath())) {
            this.getStylesheets().add(uiSettings.getStyleSheetPath().toUri().toString());
        }
    }

    // Getters for menu items and buttons
    MenuItem getExitItem() { return exitMI; }
    MenuItem getSaveItem() { return saveMI; }
    MenuItem getLoadItem() { return loadMI; }
    MenuItem getSettingsItem() { return settingsMI; }
    MenuItem getAboutItem() { return aboutMI; }
    MenuItem getInfoItem() { return infoMI; }
    Button getTestButton() { return testButton; }
    MenuItem getLoginButton() { return loginButton; }
    MenuItem getEndGameItem() { return endGameMI; }

    // Getters for the buttons
    Button getStartButton() { return startButton; }
    Button getLeaderboardButton() { return leaderboardButton; }
    Button getRulesButton() { return rulesButton; }
    Button getExitButton() { return exitButton; }
}
