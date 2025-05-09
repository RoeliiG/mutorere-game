package be.kdg.integration2.mvpglobal.view.OptionsScreen;

import be.kdg.integration2.mvpglobal.view.TransitionUtil.FadeInTransition;
import be.kdg.integration2.mvpglobal.view.UISettings;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderImage;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.List;

public class OptionsScreenView extends BorderPane {
    private Label difficulty;
    private Label piece;
    private Label startFirst;
    private final UISettings uiSettings;
    private Button blackPiece;
    private Button whitePiece;
    private Button beginnerButton, intermediateButton, advancedButton;
    private Button backButton, startGameButton;


    public OptionsScreenView(UISettings uiSettings) {
        this.uiSettings = uiSettings;
        initializeNodes();
        layoutNodes();
    }

    private void initializeNodes() {
        difficulty = new Label("SELECT DIFFICULTY: ");
        piece = new Label(" PICK YOUR SIDE: ");
        startFirst = new Label("(black starts first)");

        difficulty.getStyleClass().add("title-label");
        piece.getStyleClass().add("title-label");
        startFirst.getStyleClass().add("side-label");

        beginnerButton = new Button("Beginner");
        intermediateButton = new Button("Intermediate");
        advancedButton = new Button("Advanced");

        backButton = new Button("Back");
        startGameButton = new Button("Play");

    }

    private void layoutNodes(){

        if (Files.exists(uiSettings.getBlackPiece())) {
            try{
                blackPiece = new Button();
                Image blackImg = new Image(uiSettings.getBlackPiece().toUri().toURL().toString());
                ImageView img = new ImageView(blackImg);

                img.setFitWidth(120);
                img.setPreserveRatio(true);
                blackPiece.setPrefSize(120, 120);
                blackPiece.setGraphic(img);
                setBottom(blackPiece);
                blackPiece.setStyle("-fx-background-color: transparent; -fx-border-width: 0;");

            } catch (MalformedURLException e) {
                /// //////
            }
        }else{

        }

        if (Files.exists(uiSettings.getWhitePiece())) {
            try{
                whitePiece = new Button();
                Image whiteImg = new Image(uiSettings.getWhitePiece().toUri().toURL().toString());
                ImageView img = new ImageView(whiteImg);

                img.setFitWidth(120);
                img.setPreserveRatio(true);
                whitePiece.setPrefSize(120, 120);
                whitePiece.setGraphic(img);
                setTop(whitePiece);
                whitePiece.setStyle("-fx-background-color: transparent; -fx-border-width: 0;");



            } catch (MalformedURLException e) {
                /// //////
            }
        }else{

        }


        VBox mainLayout = new VBox(20);
        mainLayout.setAlignment(Pos.CENTER);

        difficulty.setPadding(new Insets(0, 0, 50, 0));
        piece.setPadding(new Insets(100, 0, 0, 0));
        startFirst.setPadding(new Insets(0));

        HBox difficultySelection = new HBox(60, beginnerButton, intermediateButton, advancedButton);
        difficultySelection.setAlignment(Pos.CENTER);

        HBox pieceSelection = new HBox(40, blackPiece, whitePiece);
        pieceSelection.setAlignment(Pos.CENTER);

        mainLayout.getChildren().addAll(difficulty, difficultySelection, piece, startFirst, pieceSelection);
        this.setCenter(mainLayout);

        HBox leftBox = new HBox(backButton);
        leftBox.setAlignment(Pos.BOTTOM_LEFT);
        leftBox.setPadding(new Insets(10));

        HBox rightBox = new HBox(startGameButton);
        rightBox.setAlignment(Pos.BOTTOM_RIGHT);
        rightBox.setPadding(new Insets(10));

        BorderPane bottomPane = new BorderPane();
        bottomPane.setLeft(leftBox);
        bottomPane.setRight(rightBox);

        this.setBottom(bottomPane);

        Platform.runLater(() -> {
            FadeInTransition.fadeInAll(
                    difficulty,
                    beginnerButton,
                    intermediateButton,
                    advancedButton,
                    piece,
                    startFirst,
                    pieceSelection,
                    backButton,
                    startGameButton
            );
        });


    }

    public Button getBlackPiece() {
        return blackPiece;
    }

    public Button getWhitePieceButton() {
        return whitePiece;
    }

    public Button getBeginnerButton() {
        return beginnerButton;
    }

    public Button getIntermediateButton() {
        return intermediateButton;
    }

    public Button getAdvancedButton() {
        return advancedButton;
    }

    public Button getBackToMenu() {
        return backButton;
    }

    public Button getStartGameButton() {
        return startGameButton;
    }

    public List<Button> getDifficultyButtons() {
        return Arrays.asList(beginnerButton, intermediateButton, advancedButton);
    }

    public List<Button> getPieceButtons() {
        return Arrays.asList(blackPiece, whitePiece);
    }
}
