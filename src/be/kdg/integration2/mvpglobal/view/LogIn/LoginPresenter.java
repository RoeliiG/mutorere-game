package be.kdg.integration2.mvpglobal.view.LogIn;

import be.kdg.integration2.mvpglobal.model.EventManager;
import be.kdg.integration2.mvpglobal.model.MVPModel;
import be.kdg.integration2.mvpglobal.model.statistics.GameStatisticsDatabase;
import be.kdg.integration2.mvpglobal.view.SoundManager;
import be.kdg.integration2.mvpglobal.view.TransitionUtil.FadeInTransition;
import be.kdg.integration2.mvpglobal.view.UISettings;
import be.kdg.integration2.mvpglobal.view.mainscreen.MainScreenPresenter;
import be.kdg.integration2.mvpglobal.view.mainscreen.MainScreenView;
import javafx.event.Event;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.net.MalformedURLException;

public class LoginPresenter {
    private final LogInScreenView view;
    private final MVPModel model;
    private final UISettings uiSettings;
    private final SoundManager soundManager;
    private MainScreenView mainScreenView;
    private MainScreenPresenter presenter;
    private String player_name;

    public LoginPresenter(MVPModel model ,LogInScreenView view, UISettings uiSettings) {
        this.view = view;
        this.model = model;
        this.uiSettings = uiSettings;
        this.soundManager = model.getSoundManager();
        eventHandler();
        updateView();
    }


    private void eventHandler(){
        view.getExitButton().setOnAction(event -> handleCloseEvent(event));

        view.getGuestButton().setOnAction(event -> {
            model.getHumanPlayer().setUsername("Guest");
            EventManager.trigger();
            showMainScreen();
        });

        view.getSingupButton().setOnAction(event -> {
            if(view.getUsernameField().getText().isEmpty() && view.getPasswordField().getText().isEmpty()){
                showError("Fields cannot be empty!");
            }else if(view.getUsernameField().getText().isEmpty()){
                showError("Username cannot be empty!");
            }else if(view.getPasswordField().getText().isEmpty()){
                showError("Password cannot be empty!");
            }else if(GameStatisticsDatabase.findPlayerByName(view.getUsernameField().getText())){
                showUsernameExists();
            }else if(view.getUsernameField().getText().equals("Guest"))
                showError("Username cannot be 'Guest'!");
            else {
                GameStatisticsDatabase.addPlayer(view.getUsernameField().getText(), view.getPasswordField().getText());
                model.getHumanPlayer().setUsername(view.getUsernameField().getText());
                showLoginAlert();
                EventManager.trigger();
                showMainScreen();

        }});
        view.getLoginButton().setOnAction(event -> {
            if(view.getUsernameField().getText().isEmpty() && view.getPasswordField().getText().isEmpty()){
                showError("Fields cannot be empty!");
            }else if(view.getUsernameField().getText().isEmpty()){
                showError("Username cannot be empty!");
            }else if(view.getPasswordField().getText().isEmpty()) {
                showError("Password cannot be empty!");
            } else if(GameStatisticsDatabase.LogPlayerIn(view.getUsernameField().getText(), view.getPasswordField().getText())){
                model.getHumanPlayer().setUsername(view.getUsernameField().getText());
                showLoginAlert();
                EventManager.trigger();
                showMainScreen();
            } else {
                showInvalidLogin();
            }
        });
    }

    private void updateView(){

    }

    private void showLoginAlert(){
        soundManager.playAlert();
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.initOwner(view.getScene().getWindow());
        alert.setTitle("Welcome!");
        alert.setHeaderText(null);
        alert.setContentText("Player "+model.getHumanPlayer().getplayerName()+" logged in!");
        alert.showAndWait();
    }

    private void showInvalidLogin(){
        soundManager.playAlert();
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.initOwner(view.getScene().getWindow());
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText("Invalid username or password");
        alert.showAndWait();
    }

    private void showUsernameExists(){
        soundManager.playAlert();
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.initOwner(view.getScene().getWindow());
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText("Username already exists!");
        alert.showAndWait();
    }

    private void showError(String message){
        soundManager.playAlert();
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.initOwner(view.getScene().getWindow());
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();

    }


    private void showMainScreen(){
        MainScreenView mainView = new MainScreenView(uiSettings);
        MainScreenPresenter mainScreenPresenter = new MainScreenPresenter(model,mainView,uiSettings);
        view.getScene().setRoot(mainView);
        if (uiSettings.styleSheetAvailable()) {
            mainView.getScene().getStylesheets().removeAll();
            try {
                mainView.getStylesheets().add(uiSettings.getStyleSheetPath().toUri().toURL().toString());
            } catch (MalformedURLException ex) {
            }
            mainScreenPresenter.windowsHandler();
        }
    }

    public void windowsHandler() {
        view.getScene().getWindow().setOnCloseRequest(event -> handleCloseEvent(event));
    }

    private void handleCloseEvent(Event event){
        soundManager.playAlert();
        final Alert stopWindow = new Alert(Alert.AlertType.CONFIRMATION);
        stopWindow.initOwner(view.getScene().getWindow());
        stopWindow.setHeaderText("You're closing the application.");
        stopWindow.setContentText("Are you sure? Unsaved data may be lost.");
        stopWindow.setTitle("WARNING!");
        stopWindow.getButtonTypes().clear();
        ButtonType noButton = new ButtonType("No");
        ButtonType yesButton = new ButtonType("Yes");
        stopWindow.getButtonTypes().addAll(yesButton, noButton);
        stopWindow.showAndWait();
        if (stopWindow.getResult() == null || stopWindow.getResult().equals(noButton)) {
            event.consume();
        } else {
            view.getScene().getWindow().hide();
        }
    }
}
