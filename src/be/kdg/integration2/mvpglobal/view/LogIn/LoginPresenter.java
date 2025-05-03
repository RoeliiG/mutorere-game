package be.kdg.integration2.mvpglobal.view.LogIn;

import be.kdg.integration2.mvpglobal.model.EventManager;
import be.kdg.integration2.mvpglobal.model.HumanPlayer;
import be.kdg.integration2.mvpglobal.model.MVPModel;
import be.kdg.integration2.mvpglobal.model.statistics.GameStatisticsDatabase;
import be.kdg.integration2.mvpglobal.view.UISettings;
import be.kdg.integration2.mvpglobal.view.mainscreen.MainScreenPresenter;
import be.kdg.integration2.mvpglobal.view.mainscreen.MainScreenView;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class LoginPresenter {
    private final LogInScreenView view;
    private final MVPModel model;
    private final UISettings uiSettings;
    private MainScreenView mainScreenView;
    private MainScreenPresenter presenter;
    private String player_name;

    public LoginPresenter(MVPModel model ,LogInScreenView view, UISettings uiSettings) {
        this.view = view;
        this.model = model;
        this.uiSettings = uiSettings;
        eventHandler();
        updateView();
    }


    private void eventHandler(){
        view.getExitButton().setOnAction(event -> {
            view.getScene().getWindow().hide();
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
            }
            else {
                GameStatisticsDatabase.addPlayer(view.getUsernameField().getText(), view.getPasswordField().getText());
                model.getHumanPlayer().setUsername(view.getUsernameField().getText());
                showLoginAlert();
                EventManager.trigger();
                view.getScene().getWindow().hide();
            }
        });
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
                view.getScene().getWindow().hide();
            } else {
                showInvalidLogin();
            }
        });
    }

    private void updateView(){

    }

    private void showLoginAlert(){
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.initOwner(view.getScene().getWindow());
        alert.setTitle("Welcome!");
        alert.setHeaderText(null);
        alert.setContentText("Player "+model.getHumanPlayer().getplayerName()+" logged in!");
        alert.showAndWait();
    }

    private void showInvalidLogin(){
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.initOwner(view.getScene().getWindow());
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText("Invalid username or password");
        alert.showAndWait();
    }

    private void showUsernameExists(){
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.initOwner(view.getScene().getWindow());
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText("Username already exists!");
        alert.showAndWait();
    }

    private void showError(String message){
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.initOwner(view.getScene().getWindow());
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
