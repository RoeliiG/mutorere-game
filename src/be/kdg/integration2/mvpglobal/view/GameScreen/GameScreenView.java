package be.kdg.integration2.mvpglobal.view.GameScreen;

import be.kdg.integration2.mvpglobal.model.Board;
import be.kdg.integration2.mvpglobal.view.UISettings;
import javafx.scene.control.Button;
import javafx.scene.layout.Priority;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.transform.Rotate;
import javafx.scene.layout.Pane;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.geometry.Insets;
import javafx.geometry.Pos;

public class GameScreenView extends BorderPane {
    private List<Circle> pieceCircles;
    private Board board;
    private UISettings uiSettings;

    // Board geometry constants
    private static final double WINDOW_WIDTH = 1920 ;
    private static final double WINDOW_HEIGHT = 1080 ;
    private static final double CENTER_X = WINDOW_WIDTH / 3;
    private static final double CENTER_Y = WINDOW_HEIGHT / 3;
    private static final double RADIUS = WINDOW_WIDTH * 0.1; // Radius of the board
    private static final double PIECE_SIZE = WINDOW_WIDTH * 0.015; // Size of the pieces

    // Buttons
    private Button quitButton;
    private Button statsButton;

    public GameScreenView(Board board, UISettings uiSettings) {
        this.board = board;
        this.uiSettings = uiSettings;
        initializeNodes();
        layoutNodes();
        drawBoard();
    }

    private void initializeNodes() {
        pieceCircles = new ArrayList<>();
        quitButton = new Button("Quit");
        statsButton = new Button("Stats");
    }

    private void layoutNodes() {
        // Create a Pane to hold the board
        BorderPane bottomPane = new BorderPane();
        Pane boardPane = new Pane();
        boardPane.setPrefSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        boardPane.getTransforms().add(new Rotate(292.5, CENTER_X, CENTER_Y));

        // Add the board to the center of the BorderPane
        this.setCenter(boardPane);

        // Create a bottom HBox for the buttons
        HBox leftBox = new HBox(quitButton);
        leftBox.setAlignment(Pos.BOTTOM_LEFT);
        leftBox.setPadding(new Insets(10));

        HBox rightBox = new HBox(statsButton);
        rightBox.setAlignment(Pos.BOTTOM_RIGHT);
        rightBox.setPadding(new Insets(10));


        bottomPane.setLeft(leftBox);
        bottomPane.setRight(rightBox);

        this.setBottom(bottomPane);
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
            line.setStrokeWidth(2);
            boardPane.getChildren().add(line);

            // Draw a line from the current position to the center
            Line centerLine = new Line(x1, y1, CENTER_X, CENTER_Y);
            centerLine.setStroke(Color.BLACK);
            centerLine.setStrokeWidth(2);
            boardPane.getChildren().add(centerLine);
        }
    }

    public List<Circle> getPieceCircles() {
        return pieceCircles;
    }

    public Button getQuitButton() {
        return quitButton;
    }

    public Button getStatsButton() {
        return statsButton;
    }
}