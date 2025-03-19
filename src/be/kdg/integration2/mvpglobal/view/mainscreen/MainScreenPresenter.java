package be.kdg.integration2.mvpglobal.view.mainscreen;

import be.kdg.integration2.mvpglobal.model.*;
import be.kdg.integration2.mvpglobal.view.GameScreen.GameScreenPresenter;
import be.kdg.integration2.mvpglobal.view.GameScreen.GameScreenView;
import be.kdg.integration2.mvpglobal.view.endgamesummary.*;
import be.kdg.integration2.mvpglobal.view.leaderboard.*;
import be.kdg.integration2.mvpglobal.view.LogIn.LogInScreenView;
import be.kdg.integration2.mvpglobal.view.LogIn.LoginPresenter;
import be.kdg.integration2.mvpglobal.view.aboutscreen.*;
import be.kdg.integration2.mvpglobal.view.infoscreen.*;
import be.kdg.integration2.mvpglobal.view.settingsscreen.*;
import be.kdg.integration2.mvpglobal.view.UISettings;
import javafx.event.*;
import javafx.scene.*;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.image.Image;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

import javax.security.auth.login.LoginContext;
import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Formatter;
import java.util.List;

public class MainScreenPresenter {

    private MVPModel model;
    private MainScreenView view;
    private UISettings uiSettings;

    public MainScreenPresenter(MVPModel model, MainScreenView view, UISettings uiSettings) {
        this.model = model;
        this.view = view;
        this.uiSettings = uiSettings;
        updateView();
        EventHandlers();
    }

    private void updateView() {
     }

    private void EventHandlers() {
        view.getTestButton().setOnAction (event -> {
            GameSession gameSession = new GameSession();
            gameSession.play();
        }); // just test code, needs another proper place in your code!!
        view.getSettingsItem().setOnAction(event -> {
                SettingsView settingsView = new SettingsView(uiSettings);
                SettingsPresenter presenter = new SettingsPresenter(this.model, settingsView, uiSettings);
                Stage settingsStage = new Stage();
                settingsStage.setTitle("Settings");
                settingsStage.initOwner(view.getScene().getWindow());
                settingsStage.initModality(Modality.APPLICATION_MODAL);
                Scene scene = new Scene(settingsView);
                settingsStage.setScene(scene);
                settingsStage.setTitle(uiSettings.getApplicationName() + " - Settings");
                settingsStage.setX(view.getScene().getWindow().getX() + uiSettings.getResX() / 10);
                settingsStage.setY(view.getScene().getWindow().getY() + uiSettings.getResY() / 10);
                if (Files.exists(uiSettings.getApplicationIconPath())) {
                    try {
                        settingsStage.getIcons().add(new Image(uiSettings.getApplicationIconPath().toUri().toURL().toString()));
                    } catch (MalformedURLException ex) {
                        // do nothing, if toURL-conversion fails, program can continue
                    }
                } else { // do nothing, if ApplicationIconImage is not available, program can continue
                }
                settingsView.getScene().getWindow().setHeight(7 * uiSettings.getResY() / 10);
                settingsView.getScene().getWindow().setWidth(7 * uiSettings.getResX() / 10);
                if (uiSettings.styleSheetAvailable()) {
                    settingsStage.getScene().getStylesheets().removeAll();
                    try {
                        settingsStage.getScene().getStylesheets().add(uiSettings.getStyleSheetPath().toUri().toURL().toString());
                    } catch (MalformedURLException ex) {
                        // do nothing, if toURL-conversion fails, program can continue
                    }
                }
                settingsStage.showAndWait();
                if (uiSettings.styleSheetAvailable()) {
                    view.getScene().getStylesheets().removeAll();
                    try {
                        view.getScene().getStylesheets().add(uiSettings.getStyleSheetPath().toUri().toURL().toString());
                    } catch (MalformedURLException ex) {
                        // do nothing, if toURL-conversion fails, program can continue
                    }
                }
        });
        view.getLoadItem().setOnAction(event -> {
                FileChooser fileChooser = new FileChooser();
                fileChooser.setTitle("Load Data File");
                fileChooser.getExtensionFilters().addAll(
                        new FileChooser.ExtensionFilter("Textfiles", "*.txt"),
                        new FileChooser.ExtensionFilter("All Files", "*.*"));
                File selectedFile = fileChooser.showOpenDialog(view.getScene().getWindow());
                if ((selectedFile != null) ){ //^ (Files.isReadable(Paths.get(selectedFile.toURI())))) {
                    try {
                        List<String> input = Files.readAllLines(Paths.get(selectedFile.toURI()));
                        // Start implementation read data to be transfered to model
                        for (int i = 0; i < input.size(); i++) {
                            String inputline = input.get(i);
                            String[] elementen = inputline.split(" ");
                        }
                        // End implementation read data to be transfered to model
                    } catch (IOException e) {
                        //
                    }
                } else {
                    Alert errorWindow = new Alert(Alert.AlertType.ERROR);
                    errorWindow.setHeaderText("Problem with the selected input file:");
                    errorWindow.setContentText("File is not readable");
                    errorWindow.showAndWait();
                }
        });
        view.getSaveItem().setOnAction(event -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Save Data File");
            fileChooser.getExtensionFilters().addAll(
                    new FileChooser.ExtensionFilter("Textfiles", "*.txt"),
                    new FileChooser.ExtensionFilter("All Files", "*.*"));
            File selectedFile = fileChooser.showSaveDialog(view.getScene().getWindow());
            if ((selectedFile != null) ^ (Files.isWritable(Paths.get(selectedFile.toURI())))) {
                try {
                    Files.deleteIfExists(Paths.get(selectedFile.toURI()));
                } catch (IOException e) {
                    //
                }
                try (Formatter output = new Formatter(selectedFile)) {
                    // Start implementation write data coming from the model
                    output.format("%s%n", "Here comes the data!");
                    output.format("%s%n", "First record");
                    output.format("%s%n", "...");
                    output.format("%s%n", "Last record");
                    // End implementation write data coming from the model
                } catch (IOException e) {
                    //
                }
            } else {
                Alert errorWindow = new Alert(Alert.AlertType.ERROR);
                errorWindow.setHeaderText("Problem with the selected output file:");
                errorWindow.setContentText("File is not writable");
                errorWindow.showAndWait();
            }

                });
        view.getExitItem().setOnAction(event -> handleCloseEvent(event));

        view.getAboutItem().setOnAction(event -> {
                AboutScreenView aboutScreenView = new AboutScreenView(uiSettings);
                AboutScreenPresenter aboutScreenPresenter = new AboutScreenPresenter(model, aboutScreenView, uiSettings);
                Stage aboutScreenStage = new Stage();
                aboutScreenStage.initOwner(view.getScene().getWindow());
                aboutScreenStage.initModality(Modality.APPLICATION_MODAL);
                Scene scene = new Scene(aboutScreenView);
                aboutScreenStage.setScene(scene);
                aboutScreenStage.setTitle(uiSettings.getApplicationName() + " - About");
                aboutScreenStage.setX(view.getScene().getWindow().getX() + uiSettings.getResX() / 10);
                aboutScreenStage.setY(view.getScene().getWindow().getY() + uiSettings.getResY() / 10);
                if (Files.exists(uiSettings.getApplicationIconPath())) {
                    try {
                        aboutScreenStage.getIcons().add(new Image(uiSettings.getApplicationIconPath().toUri().toURL().toString()));
                    } catch (MalformedURLException ex) {
                        // do nothing, if toURL-conversion fails, program can continue
                    }
                } else { // do nothing, if ApplicationIconImage is not available, program can continue
                }
                aboutScreenView.getScene().getWindow().setHeight(uiSettings.getResY() / 2);
                aboutScreenView.getScene().getWindow().setWidth(uiSettings.getResX() / 2);
                if (uiSettings.styleSheetAvailable()) {
                    aboutScreenView.getScene().getStylesheets().removeAll();
                    try {
                        aboutScreenView.getScene().getStylesheets().add(uiSettings.getStyleSheetPath().toUri().toURL().toString());
                    } catch (MalformedURLException ex) {
                        // do nothing, if toURL-conversion fails, program can continue
                    }
                }
                aboutScreenStage.showAndWait();
        });
        view.getInfoItem().setOnAction(event -> {
                InfoScreenView infoScreenView = new InfoScreenView(uiSettings);
                InfoScreenPresenter infoScreenPresenter = new InfoScreenPresenter(model, infoScreenView, uiSettings);
                Stage infoScreenStage = new Stage();
                infoScreenStage.initOwner(view.getScene().getWindow());
                infoScreenStage.initModality(Modality.APPLICATION_MODAL);
                Scene scene = new Scene(infoScreenView);
                infoScreenStage.setScene(scene);
                infoScreenStage.setTitle(uiSettings.getApplicationName()+ " - Info");
                infoScreenStage.setX(view.getScene().getWindow().getX() + uiSettings.getResX() / 10);
                infoScreenStage.setY(view.getScene().getWindow().getY() + uiSettings.getResY() / 10);
                if (Files.exists(uiSettings.getApplicationIconPath())) {
                    try {
                        infoScreenStage.getIcons().add(new Image(uiSettings.getApplicationIconPath().toUri().toURL().toString()));
                    }
                    catch (MalformedURLException ex) {
                        // do nothing, if toURL-conversion fails, program can continue
                    }
                } else { // do nothing, if ApplicationIconImage is not available, program can continue
                }
                infoScreenView.getScene().getWindow().setHeight(uiSettings.getResY()/2);
                infoScreenView.getScene().getWindow().setWidth(uiSettings.getResX()/2);
                if (uiSettings.styleSheetAvailable()){
                    infoScreenView.getScene().getStylesheets().removeAll();
                    try {
                        infoScreenView.getScene().getStylesheets().add(uiSettings.getStyleSheetPath().toUri().toURL().toString());
                    }
                    catch (MalformedURLException ex) {
                        // do nothing, if toURL-conversion fails, program can continue
                    }
                }
                infoScreenStage.showAndWait();
        });

        view.getEndGameItem().setOnAction(event -> {
            Stage endGameStage = new Stage();
            EndGameSummaryView statsView = new EndGameSummaryView(endGameStage);
            new EndGameSummaryPresenter(statsView);
        });

        view.getLeaderboardButton().setOnAction(event -> {
            Stage leaderboardStage = new Stage();
            LeaderboardView leaderboardView = new LeaderboardView(leaderboardStage);
            new LeaderboardPresenter(leaderboardView);
        });


        view.getLoginButton().setOnAction(event -> {
            LogInScreenView loginView = new LogInScreenView(uiSettings);
            LoginPresenter loginPresenter = new LoginPresenter(model,loginView,uiSettings);
            Stage loginStage = new Stage();
            loginStage.initOwner(view.getScene().getWindow());
            loginStage.initModality(Modality.APPLICATION_MODAL);
            Scene scene = new Scene (loginView);
            loginStage.setScene(scene);
            loginStage.setTitle(uiSettings.getApplicationName()+ " - Login");
            loginStage.setX(view.getScene().getWindow().getX() + uiSettings.getResX() / 10);
            loginStage.setY(view.getScene().getWindow().getY() + uiSettings.getResY() / 10);
            if (uiSettings.styleSheetAvailable()) {
                loginStage.getScene().getStylesheets().removeAll();
                try {
                    loginStage.getScene().getStylesheets().add(uiSettings.getStyleSheetPath().toUri().toURL().toString());
                } catch (MalformedURLException ex) {
                    // do nothing, if toURL-conversion fails, program can continue
                }
            }
            loginStage.showAndWait();
        });

        view.getStartButton().setOnAction(event -> {
            GameScreenView gameView = new GameScreenView(uiSettings);
            GameScreenPresenter gamePresenter  = new GameScreenPresenter(model,gameView,uiSettings);
            Stage gameStage = new Stage();
            gameStage.initOwner(view.getScene().getWindow());
            gameStage.initModality(Modality.APPLICATION_MODAL);
            Scene scene = new Scene(gameView);
            gameStage.setScene(scene);
            gameStage.setTitle(uiSettings.getApplicationName()+ " - Start Game");
            gameStage.setX(view.getScene().getWindow().getX() + uiSettings.getResX() / 10);
            gameStage.setY(view.getScene().getWindow().getY() + uiSettings.getResY() / 10);
            if (uiSettings.styleSheetAvailable()) {
                gameStage.getScene().getStylesheets().removeAll();
                try{
                    gameStage.getScene().getStylesheets().add(uiSettings.getStyleSheetPath().toUri().toURL().toString());
                } catch (MalformedURLException ex) {
                }
            }
            gameStage.showAndWait();
        });

    }

    public void windowsHandler() {
        view.getScene().getWindow().setOnCloseRequest(event -> handleCloseEvent(event));
    }

    private void handleCloseEvent(Event event){
        final Alert stopWindow = new Alert(Alert.AlertType.CONFIRMATION);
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
