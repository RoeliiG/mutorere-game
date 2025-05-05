package be.kdg.integration2.mvpglobal.view.graphScreen;

import be.kdg.integration2.mvpglobal.model.MVPModel;
import be.kdg.integration2.mvpglobal.view.UISettings;
import be.kdg.integration2.mvpglobal.view.mainscreen.MainScreenPresenter;
import be.kdg.integration2.mvpglobal.view.mainscreen.MainScreenView;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.MalformedURLException;

public class GraphPresenter {
    private final GraphView view;
    private final MVPModel model;
    private final UISettings uiSettings;

    public GraphPresenter(MVPModel model, GraphView view, UISettings uiSettings) {
        this.model = model;
        this.view = view;
        this.uiSettings = uiSettings;
        eventHandler();
    }

    private void eventHandler() {
        view.getBackToMenu().setOnAction(e-> {
            MainScreenView mainView = new MainScreenView(uiSettings);
            new MainScreenPresenter(model, mainView, uiSettings);
            Scene scene = view.getScene();
            view.getScene().setRoot(mainView);
            if (uiSettings.styleSheetAvailable()) {
                try {
                    mainView.getStylesheets().add(uiSettings.getStyleSheetPath().toUri().toURL().toString());
                } catch (MalformedURLException ex) {
                }
            }
        });
    }
}

