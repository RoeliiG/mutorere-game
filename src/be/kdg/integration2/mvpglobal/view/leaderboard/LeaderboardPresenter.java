package be.kdg.integration2.mvpglobal.view.leaderboard;

import be.kdg.integration2.mvpglobal.model.MVPModel;
import be.kdg.integration2.mvpglobal.model.statistics.GameStatisticsDatabase;
import be.kdg.integration2.mvpglobal.view.UISettings;
import be.kdg.integration2.mvpglobal.view.mainscreen.MainScreenPresenter;
import be.kdg.integration2.mvpglobal.view.mainscreen.MainScreenView;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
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
        ObservableList<LeaderboardView.PlayerStats> observableList = FXCollections.observableArrayList(statsList);
        view.getLeaderboardTable().setItems(observableList);
//        view.getLeaderboardTable().getItems().addAll(statsList);
//        System.out.println(statsList.toString());
    }

    private void eventHandler() {
        view.getBackToMenu().setOnAction(e -> {
            try {
                Stage currentStage = (Stage) view.getScene().getWindow();

                MainScreenView mainView = new MainScreenView(uiSettings);
                new MainScreenPresenter(model, mainView, uiSettings); // Pass the model here

                Scene mainScene = new Scene(mainView);

                if (uiSettings.styleSheetAvailable()) {
                    String css = uiSettings.getStyleSheetPath().toUri().toURL().toExternalForm();
                    mainScene.getStylesheets().add(css);
                }

                currentStage.setScene(mainScene);
                currentStage.setTitle(uiSettings.getApplicationName() + " - Main Menu");
                currentStage.setFullScreenExitHint("");
                currentStage.setFullScreen(true);
            } catch (Exception ex) {

            }
        });
    }
}
