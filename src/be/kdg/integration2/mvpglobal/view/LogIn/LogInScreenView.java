package be.kdg.integration2.mvpglobal.view.LogIn;

import be.kdg.integration2.mvpglobal.view.TransitionUtil.FadeInTransition;
import be.kdg.integration2.mvpglobal.view.UISettings;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public class LogInScreenView  extends BorderPane {
    private TextField usernameField;
    private PasswordField passwordField;
    private Button singupButton;
    private Button loginButton;
    private Button guestButton;
    private Button exitButton;

    public LogInScreenView(UISettings uiSettings) {
            intitialiseNodes();
            layoutNodes();
    }

    private void intitialiseNodes(){
        this.usernameField = new TextField();
        this.singupButton = new Button("SignUp");
        this.loginButton = new Button("LogIn");
        this.guestButton = new Button("Play as Guest");
        this.exitButton = new Button("Exit");
    }

    private void layoutNodes() {
        VBox vbox = new VBox(10);
        vbox.getStyleClass().add("vbox-container"); // Add a style class for the VBox

        Label title = new Label("Welcome!");
        title.getStyleClass().add("title-label"); // Add a style class for the title

        Label usernameLabel = new Label("Username:");
        usernameField = new TextField();
        usernameField.setMaxWidth(200);
        usernameField.setPromptText("Enter your Username");


        Label passwordLabel = new Label("Password:");
        passwordField = new PasswordField();
        passwordField.setMaxWidth(200);
        passwordField.setPromptText("Enter your Password");



        vbox.getChildren().addAll(title, usernameLabel, usernameField, passwordLabel, passwordField, loginButton,singupButton, guestButton,exitButton);
        vbox.setAlignment(Pos.CENTER);
        vbox.setSpacing(20);
        this.setCenter(vbox);

        Platform.runLater(() -> {
            FadeInTransition.fadeInAll(
                    title,
                    usernameLabel, usernameField,
                    passwordLabel, passwordField,
                    loginButton, singupButton, guestButton,exitButton
            );
        });
    }

    public Button getSingupButton() {
        return singupButton;
    }

    public Button getLoginButton() {
        return loginButton;
    }

    public TextField getUsernameField() {
        return usernameField;
    }

    public Button getGuestButton() {
        return guestButton;
    }

    public PasswordField getPasswordField() {
        return passwordField;
    }
    public Button getExitButton() {
        return exitButton;
    }

}
