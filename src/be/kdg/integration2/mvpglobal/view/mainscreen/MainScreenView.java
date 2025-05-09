package be.kdg.integration2.mvpglobal.view.mainscreen;

import be.kdg.integration2.mvpglobal.view.TransitionUtil.FadeInTransition;
import be.kdg.integration2.mvpglobal.view.UISettings;
import javafx.application.Platform;
import javafx.scene.layout.*;
import javafx.scene.control.*;
import javafx.geometry.Pos;
import javafx.stage.Stage;

import java.nio.file.Files;

public class MainScreenView extends BorderPane {

    private Button exitMI;
    private MenuItem saveMI;
    private MenuItem loadMI;
    private MenuItem settingsMI;
    private MenuItem aboutMI;
    private final UISettings uiSettings;
    private Button loginButton;
    private Button startButton;
    private Button leaderboardButton;
    private MenuItem rulesButton;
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
        this.loginButton = new Button("Login");

        // Initialize buttons
        this.exitMI = new Button("Exit");
        this.startButton = new Button("Start");
        this.leaderboardButton = new Button("Leaderboard");
        this.rulesButton = new MenuItem("Rules");
        this.exitButton = new Button("Exit");


        this.name = new Label("Current user: Guest");
    }

    private void layoutNodes() {
        // Create the menu bar
        Menu menuFile = new Menu("File", null, rulesButton ,settingsMI, saveMI);
        Menu menuHelp = new Menu("Help", null, aboutMI);
        MenuBar menuBar = new MenuBar(menuFile, menuHelp);
        menuFile.getStyleClass().add("label");
        Label title = new Label("Mū Tōrere ");
        title.getStyleClass().add("title-label");
        setTop(menuBar);


        // Create a button panel
        VBox buttonPanel = new VBox(20);
        buttonPanel.getChildren().addAll(title,startButton, leaderboardButton, loginButton, exitButton);
        buttonPanel.setAlignment(Pos.CENTER);

        this.setCenter(buttonPanel);
        BorderPane bottomPane = new BorderPane();
        bottomPane.setRight(name);
        this.setBottom(bottomPane);


        Platform.runLater(() -> {
            FadeInTransition.fadeInAll(
                    menuBar,
                    title,
                    startButton,
                    leaderboardButton,
                    loginButton,
                    exitButton
            );
        });

    }

    // Getters for menu items and buttons
    MenuItem getSaveItem() { return saveMI; }
    MenuItem getLoadItem() { return loadMI; }
    MenuItem getSettingsItem() { return settingsMI; }
    MenuItem getAboutItem() { return aboutMI; }
    Button getLoginButton() { return loginButton; }

    // Getters for the buttons
    MenuItem getRulesButton() { return rulesButton; }
    Button getStartButton() { return startButton; }
    Button getLeaderboardButton() { return leaderboardButton; }
    Button getExitButton() { return exitButton; }
    Label getNameLabel() { return name; }
    public void setName(String name) {
        getNameLabel().setText(name);
    }
}
