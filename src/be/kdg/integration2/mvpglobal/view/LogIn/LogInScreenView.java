package be.kdg.integration2.mvpglobal.view.LogIn;

import be.kdg.integration2.mvpglobal.view.UISettings;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public class LogInScreenView  extends BorderPane {
    private TextField usernameField;
    private PasswordField passwordField;
    private Button singupButton;
    private Button loginButton;

    public LogInScreenView(UISettings uiSettings) {
            intitialiseNodes();
            layoutNodes();
    }

    private void intitialiseNodes(){
        this.usernameField = new TextField();
        this.singupButton = new Button("SignUp");
        this.loginButton = new Button("LogIn");
    }

    private void layoutNodes() {
        VBox vbox = new VBox(10);
        vbox.setStyle("-fx-padding:20;-fx-alignment:center;");
        Label title = new Label("Mu Torere");
        title.setStyle("-fx-font-size: 60; -fx-font-weight: bold; -fx-text-fill: #B82200;");
        title.setEffect(new DropShadow(15, 5, 5, Color.BLACK) {{setInput(new Glow(1.0)); }});
        Label usernameLabel = new Label("Username:");
        usernameField = new TextField();
        usernameField.setPromptText("Enter your Username");
        Label passwordLabel = new Label("Password:");
        passwordField = new PasswordField();
        passwordField.setPromptText("Enter your Password");
        this.loginButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold;");
        this.singupButton.setStyle("-fx-background-color: #008CBA; -fx-text-fill: white; -fx-font-weight: bold;");
        vbox.getChildren().addAll(title, usernameLabel, usernameField, passwordLabel, passwordField, loginButton, singupButton);
        this.setCenter(vbox);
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

    public PasswordField getPasswordField() {
        return passwordField;
    }
}
