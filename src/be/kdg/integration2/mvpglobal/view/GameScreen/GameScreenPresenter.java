package be.kdg.integration2.mvpglobal.view.GameScreen;

import be.kdg.integration2.mvpglobal.model.MVPModel;
import be.kdg.integration2.mvpglobal.view.LogIn.LogInScreenView;
import be.kdg.integration2.mvpglobal.view.UISettings;

public class GameScreenPresenter {
    private GameScreenView gameView;
    private MVPModel model;
    private UISettings uiSettings;

    public GameScreenPresenter(MVPModel model ,GameScreenView gameView, UISettings uiSettings) {
        this.model = model;
        this.gameView = gameView;
        this.uiSettings = uiSettings;
        eventHandler();
        updateView();
    }


    private void eventHandler(){

    }


    private void updateView(){

    }
}

