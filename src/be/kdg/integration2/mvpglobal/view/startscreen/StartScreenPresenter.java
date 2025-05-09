package be.kdg.integration2.mvpglobal.view.startscreen;

import be.kdg.integration2.mvpglobal.MVPMain;
import be.kdg.integration2.mvpglobal.model.*;
import be.kdg.integration2.mvpglobal.view.*;
import be.kdg.integration2.mvpglobal.view.LogIn.LogInScreenTransition;
import be.kdg.integration2.mvpglobal.view.LogIn.LogInScreenView;
import be.kdg.integration2.mvpglobal.view.LogIn.LoginPresenter;
import be.kdg.integration2.mvpglobal.view.mainscreen.MainScreenPresenter;
import be.kdg.integration2.mvpglobal.view.mainscreen.MainScreenView;
import javafx.event.*;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import java.net.MalformedURLException;

public class StartScreenPresenter {

    private final MVPModel model;
    private final StartScreenView view;
    private final UISettings uiSettings;
    private final SoundManager soundManager;

    public StartScreenPresenter(MVPModel model, StartScreenView view, UISettings uiSettings, SoundManager soundManager) {
        this.model = model;
        this.view = view;
        this.uiSettings = uiSettings;
        this.soundManager = soundManager;
        updateView();
        EventHandlers();
    }

    private void updateView() {
    }

    private void EventHandlers() {
        SoundManager soundManager = MVPMain.getSoundManager();
        soundManager.playBackgroundMusic();

        view.getTransition().setOnFinished(event -> {
            LogInScreenView loginView = new LogInScreenView(uiSettings);
            LoginPresenter loginPresenter = new LoginPresenter(model,loginView,uiSettings);
            LogInScreenTransition transition = new LogInScreenTransition(loginView, true);
            transition.play();
            view.getScene().setRoot(loginView);
            try {
                loginView.getScene().getStylesheets().add(uiSettings.getStyleSheetPath().toUri().toURL().toString());
            } catch (MalformedURLException ex) {
                // // do nothing, if toURL-conversion fails, program can continue
            }
            Stage stage = (Stage) loginView.getScene().getWindow();
            stage.setFullScreenExitHint("");
            stage.setFullScreen(true);


            loginPresenter.windowsHandler();
        });
    }

    public void windowsHandler() {
        view.getScene().getWindow().setOnCloseRequest(event -> {
                 final Alert stopWindow = new Alert(Alert.AlertType.ERROR);
                 stopWindow.setHeaderText("You can not yet close the application.");
                 stopWindow.setContentText("Try again after the program has started");
                 stopWindow.showAndWait();
                 event.consume(); } );
    }
}
