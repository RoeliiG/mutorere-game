package be.kdg.integration2.mvpglobal.view.mainscreen;

import be.kdg.integration2.mvpglobal.view.UISettings;
import javafx.scene.layout.*;
import javafx.scene.control.*;
import javafx.geometry.Pos;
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
    private Button startButton;
    private Button leaderboardButton;
    private Button rulesButton;
    private Button exitButton;
    private Label name;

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

        // Initialize buttons
        this.exitMI = new Button("Exit");
        this.startButton = new Button("Start");
        this.leaderboardButton = new Button("Leaderboard");
        this.rulesButton = new Button("Rules");
        this.exitButton = new Button("Exit");
        this.testButton.setId("testButton");

        this.name = new Label("Current user: Guest");
    }

    private void layoutNodes() {
        // Create the menu bar
        Menu menuFile = new Menu("File", null, loginButton ,settingsMI, saveMI);
        Menu menuHelp = new Menu("Help", null, aboutMI);
        MenuBar menuBar = new MenuBar(menuFile, menuHelp);
        menuFile.getStyleClass().add("label");
        Label title = new Label("Mū Tōrere ");
        title.getStyleClass().add("title-label");
        setTop(menuBar);


        // Create a button panel
        VBox buttonPanel = new VBox(20);
        buttonPanel.getChildren().addAll(title,startButton, leaderboardButton, rulesButton, exitButton);
        buttonPanel.setAlignment(Pos.CENTER);

        this.setCenter(buttonPanel);
        BorderPane bottomPane = new BorderPane();
        bottomPane.setLeft(testButton);
        bottomPane.setRight(name);
        this.setBottom(bottomPane);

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

    // Getters for the buttons
    Button getRulesButton() { return rulesButton; }
    Button getStartButton() { return startButton; }
    Button getLeaderboardButton() { return leaderboardButton; }
    Button getExitButton() { return exitButton; }
    Label getNameLabel() { return name; }
    public void setName(String name) {
        getNameLabel().setText(name);
    }
}
