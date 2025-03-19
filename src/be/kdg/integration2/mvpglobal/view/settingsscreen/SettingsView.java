package be.kdg.integration2.mvpglobal.view.settingsscreen;

import be.kdg.integration2.mvpglobal.view.UISettings;
import javafx.geometry.Pos;
import javafx.scene.layout.*;
import javafx.scene.control.*;
import javafx.geometry.Insets;
import javafx.scene.text.Font;

public class SettingsView extends BorderPane  {

    private UISettings uiSettings;
    private ComboBox<String> difficultyComboBox;
    private  ComboBox<String> whoStartsComboBox;
    private Button rulesButton;
    private Button mainMenuButton;
    private Button exitButton;

    public SettingsView(UISettings uiSettings) {
        this.uiSettings = uiSettings;
        initialiseNodes();
        layoutNodes();
    }

    private void initialiseNodes() {

        Label titleLabel = new Label("Options");
        titleLabel.setFont(Font.font("Arial",20));


        Label difficultyLabel = new Label("Difficulty");
        difficultyComboBox = new ComboBox<>();
        difficultyComboBox.getItems().addAll("Easy", "Medium", "Hard");
        difficultyComboBox.setValue("Easy");


        rulesButton = new Button("Rules");
        mainMenuButton = new Button("Main Menu");
        exitButton = new Button("Exit");
    }

    private void layoutNodes() {

        setTop(new Label("Options"));
        setAlignment(getTop(), Pos.TOP_CENTER);

        VBox optionsBox = new VBox(10);
        optionsBox.getChildren().addAll(
                new Label("Difficulty: "), difficultyComboBox,
                new Label("Who Starts: "), whoStartsComboBox
        );

        optionsBox.setAlignment(Pos.CENTER);
        setCenter(optionsBox);
        setMargin(optionsBox, new Insets(10));


        HBox buttonsBox = new HBox(10);
        buttonsBox.getChildren().addAll(rulesButton, mainMenuButton, exitButton);
        buttonsBox.setAlignment(Pos.CENTER);
        setBottom(buttonsBox);
        setMargin(buttonsBox, new Insets(10));
    }

    public ComboBox<String> getDifficultyComboBox() {
        return difficultyComboBox;
    }

    public ComboBox<String> getWhoStartsComboBox() {
        return whoStartsComboBox;
    }

    public Button getRulesButton() {
        return rulesButton;
    }

    public Button getMainMenuButton() {
        return mainMenuButton;
    }

    public Button getExitButton() {
        return exitButton;
    }

}
