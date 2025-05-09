package be.kdg.integration2.mvpglobal.view.infoscreen;

import be.kdg.integration2.mvpglobal.view.TransitionUtil.FadeInTransition;
import be.kdg.integration2.mvpglobal.view.UISettings;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.CornerRadii;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.text.Font;

public class InfoScreenView extends BorderPane{

    private final UISettings uiSettings;
    private TextArea InfoText;
    private Button okButton;
    private Label rulesLabel;

    public InfoScreenView(UISettings uiSettings) {
        this.uiSettings = uiSettings;
        initialiseNodes();
        layoutNodes();
    }

    private void initialiseNodes() {
        InfoText = new TextArea("test");
        okButton = new Button("OK");
        rulesLabel = new Label("Rules");
    }

    private void layoutNodes() {
        BorderPane.setAlignment(rulesLabel, Pos.CENTER);
        rulesLabel.getStyleClass().add("title-label");
        setTop(rulesLabel);
        InfoText.setPrefWidth(Double.MAX_VALUE);
        InfoText.setPrefHeight(Double.MAX_VALUE);
        InfoText.setWrapText(true);
        InfoText.setEditable(false);
        InfoText.setStyle("-fx-control-inner-background: #f5e3c3; " +
                "-fx-background-color: #f5e3c3; " +  // Light beige background
                "-fx-border-color: #8b5a2b; " +       // Brown border
                "-fx-border-width: 2px; " +
                "-fx-border-radius: 8px; " +          // Rounded corners
                "-fx-padding: 10px;"+
                "-fx-text-fill: #4b3b30;"+
                "-fx-font-family: 'Georgia'; " +  // Change font
                "-fx-font-size: 16px; "+
                "-fx-font-weight: bold;");
        setPadding(new Insets(uiSettings.getInsetsMargin()));
        setCenter(InfoText);
        BorderPane.setAlignment(okButton, Pos.CENTER_RIGHT);
        BorderPane.setMargin(okButton, new Insets(uiSettings.getInsetsMargin(), 0, 0, 0));
        setBottom(okButton);
        setPrefWidth(uiSettings.getLowestRes() / 3);
        setPrefHeight(uiSettings.getLowestRes() / 3);


        Platform.runLater(() -> {
            FadeInTransition.fadeInAll(
                    rulesLabel,
                    InfoText,
                    okButton
            );
        });
    }

    TextArea getInfoText () {return InfoText;}

    Button getBtnOk() {
        return okButton;
    }
}
