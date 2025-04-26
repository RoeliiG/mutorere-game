package be.kdg.integration2.mvpglobal.view.LogIn;

import be.kdg.integration2.mvpglobal.model.HumanPlayer;
import be.kdg.integration2.mvpglobal.model.MVPModel;
import be.kdg.integration2.mvpglobal.model.statistics.GameStatisticsDatabase;
import be.kdg.integration2.mvpglobal.view.UISettings;
import be.kdg.integration2.mvpglobal.view.mainscreen.MainScreenPresenter;
import be.kdg.integration2.mvpglobal.view.mainscreen.MainScreenView;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class LoginPresenter {
    private LogInScreenView view;
    private MVPModel model;
    private UISettings uiSettings;
    private MainScreenView mainScreenView;
    private MainScreenPresenter presenter;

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
            GameStatisticsDatabase.addPlayer(view.getUsernameField().getText(), view.getPasswordField().getText());
        });
        view.getLoginButton().setOnAction(event -> {
            if(GameStatisticsDatabase.LogPlayerIn(view.getUsernameField().getText(), view.getPasswordField().getText())){
                System.out.println("Logged in");
                model.getHumanPlayer().setUsername(view.getUsernameField().getText());
                System.out.println(model.getHumanPlayer().getplayerName());
            } else {
                System.out.println("Not logged in");
            }
        });
    }


    private void updateView(){

    }
}
