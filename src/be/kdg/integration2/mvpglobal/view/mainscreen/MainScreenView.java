package be.kdg.integration2.mvpglobal.view.mainscreen;

import be.kdg.integration2.mvpglobal.view.UISettings;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.layout.*;
import javafx.scene.control.*;
import javafx.scene.canvas.Canvas;
import javafx.geometry.Pos;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.nio.file.Files;

public class MainScreenView extends BorderPane {

    private Button exitMI;
    private MenuItem saveMI;
    private MenuItem loadMI;
    private MenuItem settingsMI;
    private MenuItem aboutMI;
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
        this.saveMI = new MenuItem("Save");
        this.loadMI = new MenuItem("Load");
        this.settingsMI = new MenuItem("Settings");
        this.aboutMI = new MenuItem("About");
        this.testButton = new Button("Test of Rule Based System");
        this.loginButton = new MenuItem("Login");
        this.endGameMI = new MenuItem("End Game Example");

        // Initialize buttons
        this.exitMI = new Button("Exit");
        this.startButton = new Button("Start");
        this.leaderboardButton = new Button("Leaderboard");
        this.rulesButton = new Button("Rules");
        this.exitButton = new Button("Exit");
        this.testButton.setId("testButton");


    }

    private void layoutNodes() {
        // Create the menu bar
        Menu menuFile = new Menu("Game", null, loginButton ,settingsMI, endGameMI, saveMI);
        Menu menuHelp = new Menu("Help", null, aboutMI);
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
    MenuItem getSaveItem() { return saveMI; }
    MenuItem getLoadItem() { return loadMI; }
    MenuItem getSettingsItem() { return settingsMI; }
    MenuItem getAboutItem() { return aboutMI; }
    Button getTestButton() { return testButton; }
    MenuItem getLoginButton() { return loginButton; }
    MenuItem getEndGameItem() { return endGameMI; }

    // Getters for the buttons
    Button getRulesButton() { return rulesButton; }
    Button getStartButton() { return startButton; }
    Button getLeaderboardButton() { return leaderboardButton; }
    Button getExitButton() { return exitButton; }
}
