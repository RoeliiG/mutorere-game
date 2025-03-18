package be.kdg.integration2.mvpglobal.view.LogIn;

import be.kdg.integration2.mvpglobal.MVPMain;
import be.kdg.integration2.mvpglobal.model.MVPModel;
import be.kdg.integration2.mvpglobal.view.UISettings;
import be.kdg.integration2.mvpglobal.view.mainscreen.MainScreenView;
import javafx.event.ActionEvent;
import javafx.stage.Stage;

public class LoginPresenter {
    private LogInScreenView view;
    private MVPModel model;
    private UISettings uiSettings;

    public LoginPresenter(MVPModel model ,LogInScreenView view, UISettings uiSettings) {
        this.view = view;
        this.model = model;
        this.uiSettings = uiSettings;
        eventHandler();
        updateView();
    }


    private void eventHandler(){

    }


    private void updateView(){

    }
}
