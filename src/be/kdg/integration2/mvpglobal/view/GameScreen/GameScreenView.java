package be.kdg.integration2.mvpglobal.view.GameScreen;

import be.kdg.integration2.mvpglobal.model.Board;
import be.kdg.integration2.mvpglobal.model.MVPModel;
import be.kdg.integration2.mvpglobal.model.Move;
import be.kdg.integration2.mvpglobal.view.UISettings;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.transform.Rotate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.util.Duration;

public class GameScreenView extends BorderPane {
    private List<Circle> pieceCircles;
    private Board board;
    private UISettings uiSettings;
    private Move moveHandler;
    private MVPModel model;
    private GameScreenView boardView;



    // Board geometry constants
    private static final double WINDOW_WIDTH = 1920 ;
    private static final double WINDOW_HEIGHT = 1080 ;
    private static final double CENTER_X = WINDOW_WIDTH / 3.15;
    private static final double CENTER_Y = WINDOW_HEIGHT / 4;
    private static final double RADIUS = WINDOW_WIDTH * 0.12; // Radius of the board
    private static final double PIECE_SIZE = WINDOW_WIDTH * 0.017; // Size of the pieces

    // Buttons
    private MenuItem quitButton;
    private MenuItem statsButton;
    private Label timerLabel;
    private Label turnLabel;
    private Timeline timer;
    private int timeRemaining = 90; // timer per turn
    private MenuButton settingsButton;
    private MenuItem rulesItem;
    private MenuItem mainMenuItem;
    private Label moveCounterLabel;
    private int moveCount = 0;
    private int totalMoves = 0;

    private Pane boardPane;



    public GameScreenView(Board board, UISettings uiSettings) {
        this.board = board;
        this.uiSettings = uiSettings;
        initializeNodes();
        layoutNodes();
        drawBoard();
        startTimer();
    }

    private void initializeNodes() {
        pieceCircles = new ArrayList<>();
        quitButton = new MenuItem("Quit");
        statsButton = new MenuItem("Stats");
        rulesItem = new MenuItem("Rules");
        mainMenuItem = new MenuItem("Main Menu");
        timerLabel = new Label("Time: 90");
        turnLabel = new Label("Your Turn");
        timerLabel.setStyle("-fx-font-size: 20; -fx-text-fill: white;");
        turnLabel.setStyle("-fx-font-size: 20; -fx-text-fill: white;");
        moveCounterLabel = new Label("Moves: 0");
        moveCounterLabel.setStyle("-fx-font-size: 20; -fx-text-fill: white;");

    }


    private void layoutNodes() {
        // Board Pane (to avoid UI elements blocking interaction)
        boardPane = new Pane();
        boardPane.setPrefSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        boardPane.getTransforms().add(new Rotate(112.5, CENTER_X, CENTER_Y));
        this.setCenter(boardPane);

        // Left side (Timer + Turn Label)
        VBox leftBox = new VBox(10, timerLabel, turnLabel);
        leftBox.setAlignment(Pos.TOP_LEFT);
        leftBox.setPadding(new Insets(10));

        Menu settings = new Menu("☰",null,quitButton,statsButton,mainMenuItem, rulesItem);
        MenuBar menuBar = new MenuBar(settings);

        // Right side (Settings Button)
        HBox rightBox = new HBox(menuBar);
        rightBox.setAlignment(Pos.TOP_RIGHT);
        rightBox.setPadding(new Insets(10));


        // Ensure layout does NOT block piece clicks
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS); // Pushes elements without blocking clicks

        // Top UI Layout
        HBox topBox = new HBox(leftBox, spacer, rightBox);
        topBox.setPadding(new Insets(10));
        topBox.setAlignment(Pos.TOP_LEFT);
        this.setTop(topBox);

        VBox bottomRightBox = new VBox(moveCounterLabel);
        bottomRightBox.setAlignment(Pos.BOTTOM_RIGHT);
        bottomRightBox.setPadding(new Insets(10));
        this.setBottom(bottomRightBox);


    }

    /**
     * Draws the board, including the lines connecting the pieces and the pieces themselves.
     */
    public void drawBoard() {
        Pane boardPane = (Pane) this.getCenter();
        boardPane.getChildren().clear();
        pieceCircles.clear();

        // Draw connecting lines first
        drawConnectingLines(boardPane);

        // Draw pieces
        for (int i = 0; i < board.getBoardState().length; i++) {
            double angle = Math.toRadians(360 / 8.0 * i);
            double x = (i == 8) ? CENTER_X : CENTER_X + RADIUS * Math.cos(angle);
            double y = (i == 8) ? CENTER_Y : CENTER_Y + RADIUS * Math.sin(angle);

            Circle piece = new Circle(x, y, PIECE_SIZE);
            piece.setFill(board.getBoardState()[i].isPresent()
                    ? (board.getBoardState()[i].get() == Board.Stone.BLACK ? Color.BLACK : Color.WHITE)
                    : Color.TRANSPARENT);
            piece.getStyleClass().add("game-piece");


            pieceCircles.add(piece);
            boardPane.getChildren().add(piece);
        }

    }

    /**
     * Draws the lines connecting the pieces to form the star-shaped board.
     */
    private void drawConnectingLines(Pane boardPane) {
        for (int i = 0; i < 8; i++) {
            double angle1 = Math.toRadians(360 / 8.0 * i); // Angle for the current position
            double angle2 = Math.toRadians(360 / 8.0 * ((i + 1) % 8)); // Angle for the next position

            // Coordinates for the current and next positions
            double x1 = CENTER_X + RADIUS * Math.cos(angle1);
            double y1 = CENTER_Y + RADIUS * Math.sin(angle1);
            double x2 = CENTER_X + RADIUS * Math.cos(angle2);
            double y2 = CENTER_Y + RADIUS * Math.sin(angle2);

            // Draw a line connecting the current and next positions
            Line line = new Line(x1, y1, x2, y2);
            line.setStroke(Color.BLACK);
            line.setStrokeWidth(4);
            boardPane.getChildren().add(line);

            // Draw a line from the current position to the center
            Line centerLine = new Line(x1, y1, CENTER_X, CENTER_Y);
            centerLine.setStroke(Color.BLACK);
            centerLine.setStrokeWidth(4);
            boardPane.getChildren().add(centerLine);
        }
    }

    public void highlightMovablePieces(List<Integer> movableIndices) {
        // Clear previous highlights
        for (Circle piece : pieceCircles) {
            piece.getStyleClass().remove("valid-move");
        }

        // Highlight valid moves
        for (int index : movableIndices) {
            if (index >= 0 && index < pieceCircles.size()) {
                Circle piece = pieceCircles.get(index);
                piece.getStyleClass().add("valid-move");


                //Small animation of the highlight
                Timeline pulse = new Timeline(
                        new KeyFrame(Duration.ZERO, new KeyValue(piece.strokeWidthProperty(), 4)),
                        new KeyFrame(Duration.seconds(0.5), new KeyValue(piece.strokeWidthProperty(), 6)),
                        new KeyFrame(Duration.seconds(1), new KeyValue(piece.strokeWidthProperty(), 4))
                );
                pulse.setCycleCount(Timeline.INDEFINITE);
                pulse.play();
            }
        }
    }

    private void startTimer(){
        timer = new Timeline( new KeyFrame(Duration.seconds(1), e -> {
            timeRemaining --;
            timerLabel.setText("Time: "+ timeRemaining);
            if( timeRemaining <= 0 ) {
                timer.stop();
                GameScreenPresenter presenter = new GameScreenPresenter(board,moveHandler,boardView,model,uiSettings);
                presenter.showEndGameScreen();
            }
        }));
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();
    }

    public void resetTimer() {
        timeRemaining = 90;
        timerLabel.setText("Time: " + timeRemaining);
    }

    public int getTimeRemaining(){
        return timeRemaining;
    }

    public void updateTurnIndicator(boolean isHumanTurn) {
        turnLabel.setText(isHumanTurn ? "Your Turn" : "AI Thinking...");
        turnLabel.setTextFill(isHumanTurn ? Color.GREEN : Color.RED);
        updateMoveCounter(totalMoves);
    }

    public void increaseMoves(){
        totalMoves++;
    }


    public void updateMoveCounter(int count) {
        moveCount = count;
        moveCounterLabel.setText("Moves: " + moveCount);
    }

    public List<Circle> getPieceCircles() {
        return pieceCircles;
    }

    public MenuItem getQuitButton() {
        return quitButton;
    }

    public MenuItem getStatsButton() {
        return statsButton;
    }

    public MenuItem getRulesButton() {
        return rulesItem;
    }

    public int getTotalMoves() {
        return totalMoves;
    }
    public Pane getBoardPane() {
        return boardPane;
    }
}