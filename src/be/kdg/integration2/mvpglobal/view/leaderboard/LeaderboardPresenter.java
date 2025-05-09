package be.kdg.integration2.mvpglobal.view.leaderboard;

import be.kdg.integration2.mvpglobal.model.MVPModel;
import be.kdg.integration2.mvpglobal.model.statistics.GameStatisticsDatabase;
import be.kdg.integration2.mvpglobal.view.UISettings;
import be.kdg.integration2.mvpglobal.view.mainscreen.MainScreenPresenter;
import be.kdg.integration2.mvpglobal.view.mainscreen.MainScreenView;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.Event;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

import java.net.MalformedURLException;
import java.util.List;

public class LeaderboardPresenter {
    private final LeaderboardView view;
    private GameStatisticsDatabase database;
    private final UISettings uiSettings;
    private final MVPModel model;

    public LeaderboardPresenter(MVPModel model,LeaderboardView view, UISettings uiSettings) {
        this.model = model;
        this.view = view;
        this.uiSettings = uiSettings;
        loadLeaderboardData();
        eventHandler();
    }

    private void loadLeaderboardData() {
        List<LeaderboardView.PlayerStats> statsList = GameStatisticsDatabase.getLeaderboardData();
        if(statsList!=null) {
            ObservableList<LeaderboardView.PlayerStats> observableList = FXCollections.observableArrayList(statsList);
            view.getLeaderboardTable().setItems(observableList);
        }
//        view.getLeaderboardTable().getItems().addAll(statsList);
//        System.out.println(statsList.toString());
    }

    private void eventHandler() {
        view.getBackToMenu().setOnAction(e -> {
            try {
                MainScreenView mainView = new MainScreenView(uiSettings);
                new MainScreenPresenter(model, mainView, uiSettings); // Pass the model here
                Scene mainScene =view.getScene();
                view.getScene().setRoot(mainView);
                if (uiSettings.styleSheetAvailable()) {
                    String css = uiSettings.getStyleSheetPath().toUri().toURL().toExternalForm();
                    mainScene.getStylesheets().add(css);
                }
            } catch (Exception ex) {

            }
        });
    }

    public void windowsHandler() {
        view.getScene().getWindow().setOnCloseRequest(event -> handleCloseEvent(event));
    }

    private void handleCloseEvent(Event event){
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
