package be.kdg.integration2.mvpglobal.view.GameScreen;

import be.kdg.integration2.mvpglobal.model.Board;
import be.kdg.integration2.mvpglobal.model.GameSession;
import be.kdg.integration2.mvpglobal.model.MVPModel;
import be.kdg.integration2.mvpglobal.model.Move;
import be.kdg.integration2.mvpglobal.view.UISettings;
import be.kdg.integration2.mvpglobal.view.endgamesummary.EndGameSummaryView;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.control.*;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.effect.Glow;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.transform.Rotate;

import java.util.ArrayList;
import java.util.List;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.stage.Stage;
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
        boardPane.getChildren().clear(); // Clear the board before redrawing
        pieceCircles.clear();

        // Draw the connecting lines (star-shaped board)
        drawConnectingLines(boardPane);

        // Draw the pieces
        for (int i = 0; i < board.getBoardState().length; i++) {
            double angle = Math.toRadians(360 / 8.0 * i); // Calculate the angle for each position
            double x = (i == 8) ? CENTER_X : CENTER_X + RADIUS * Math.cos(angle); // Center position for index 8
            double y = (i == 8) ? CENTER_Y : CENTER_Y + RADIUS * Math.sin(angle);

            Circle piece = new Circle(x, y, PIECE_SIZE);
            piece.setFill(board.getBoardState()[i].isPresent()
                    ? (board.getBoardState()[i].get() == Board.Stone.BLACK ? Color.BLACK : Color.WHITE)
                    : Color.TRANSPARENT);
            piece.setStroke(Color.BLACK);
            piece.setStrokeWidth(2);
            piece.getStyleClass().add("game-piece");
            piece.setOnMouseEntered(e -> piece.setEffect(new Glow(1.0)));
            piece.setOnMouseExited(e -> piece.setEffect(null));
            pieceCircles.add(piece);
            boardPane.getChildren().add(piece);
        }
        highlightValidMoves();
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
            line.getStyleClass().add("line");
            boardPane.getChildren().add(line);

            // Draw a line from the current position to the center
            Line centerLine = new Line(x1, y1, CENTER_X, CENTER_Y);
            centerLine.setStroke(Color.BLACK);
            centerLine.setStrokeWidth(4);
            line.getStyleClass().add("line");
            boardPane.getChildren().add(centerLine);
        }
    }

    private void highlightValidMoves() {
        for (int i = 0; i < board.getBoardState().length; i++) {
            if( board.getBoardState()[i].isPresent()&& board.getBoardState()[i].get() == board.getCurrentMove() ) {
                if( board.isEmptySpot(8) || board.isEmptySpot((i+1)%8) || board.isEmptySpot((i - 1 + 8) % 8) ) {
                    pieceCircles.get(i).setEffect(new Glow(1.0)); //Highlight valid moves
                }
            }
        }
    }

    public void highlightPieces(List<Integer> validMoveIndices) {
        // First reset all glow effects
        for (Circle piece : pieceCircles) {
            piece.setEffect(null);
        }

        // Apply glow to valid pieces
        for (int index : validMoveIndices) {
            if (index >= 0 && index < pieceCircles.size()) {
                Glow glow = new Glow(0.8);
                glow.setInput(new ColorAdjust(0, 0.8, 0.8, 0));
                pieceCircles.get(index).setEffect(glow);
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

    public void updateTurnIndicator(boolean isHumanTurn) {
        turnLabel.setText(isHumanTurn ? "Your Turn" : "AI Thinking...");
        turnLabel.setTextFill(isHumanTurn ? Color.GREEN : Color.RED);
        totalMoves++;
        updateMoveCounter(totalMoves);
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