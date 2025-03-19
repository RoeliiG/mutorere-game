package be.kdg.integration2.mvpglobal.view.GameScreen;

import be.kdg.integration2.mvpglobal.view.UISettings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import java.util.ArrayList;
import java.util.List;

public class GameScreenView extends BorderPane {
    private static final double SPOT_RADIUS_RATIO = 0.04;
    private static final double BOARD_RADIUS_RATIO = 0.18;

    private Canvas canvas;
    private List<Circle> spots;
    private List<Line> lines;
    private Circle selectedPiece = null;
    private Circle centerPiece;
    private UISettings uiSettings;
    private Button statsButton;
    private Button quitButton;

    public GameScreenView(UISettings uiSettings) {
        this.uiSettings = uiSettings;
        initializeNodes();
        layoutNodes();
        drawBoard();

    }

    private void initializeNodes() {
        canvas = new Canvas(600,600);
        canvas.widthProperty().bind(this.widthProperty());
        canvas.heightProperty().bind(this.heightProperty());
        spots = new ArrayList<>();
        lines = new ArrayList<>();
        statsButton = new Button("Game Stats");
        quitButton = new Button("Quit");

        statsButton.setStyle("-fx-padding:4px 8px");
        quitButton.setStyle("-fx-padding: 4px 8px;");
    }

    private void layoutNodes() {

        HBox buttonPanel = new HBox(20);
        buttonPanel.setAlignment(Pos.BOTTOM_LEFT);
        buttonPanel.getChildren().add(quitButton);
        buttonPanel.getChildren().add(statsButton);

        this.setBottom(buttonPanel);
        this.setCenter(canvas);

        this.widthProperty().addListener((obs, oldVal, newVal) -> drawBoard());
        this.heightProperty().addListener((obs, oldVal, newVal) -> drawBoard());
    }



    public void resize(double width, double height) {
        setWidth(width);
        setHeight(height);
        drawBoard();
    }

    public void drawBoard() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        double width = canvas.getWidth();  // Use the canvas' width
        double height = canvas.getHeight(); // Use the canvas' height
        double SPOT_RADIUS = width * SPOT_RADIUS_RATIO;
        double BOARD_RADIUS = width * BOARD_RADIUS_RATIO;


        gc.setFill(Color.TRANSPARENT);
        gc.fillRect(0, 0, width, height);
        gc.clearRect(0, 0, width, height);

        double centerX = width / 2;
        double centerY = height / 2;
        spots = new ArrayList<>();
        lines = new ArrayList<>();

        for (int i = 0; i < 8; i++) {
            double angle = Math.toRadians(360 / 8.0 * i);
            double x1 = centerX + BOARD_RADIUS * Math.cos(angle);
            double y1 = centerY + BOARD_RADIUS * Math.sin(angle);

            double nextAngle = Math.toRadians(360 / 8.0 * ((i + 1) % 8));
            double x2 = centerX + BOARD_RADIUS * Math.cos(nextAngle);
            double y2 = centerY + BOARD_RADIUS * Math.sin(nextAngle);

            lines.add(new Line(x1, y1, x2, y2));
            Circle piece = new Circle(x1, y1, SPOT_RADIUS, i % 2 == 0 ? Color.BLACK : Color.WHITE);
            piece.getStyleClass().add("game-piece");
            piece.setStroke(Color.BLACK);
            piece.setStrokeWidth(2);
            piece.setOnMouseClicked(this::onPieceClicked);
            spots.add(piece);
        }

        for (Circle spot : spots) {
            lines.add(new Line(centerX, centerY, spot.getCenterX(), spot.getCenterY()));
        }

        gc.setStroke(Color.DARKGRAY);
        gc.setLineWidth(6);
        for (Line line : lines) {
            gc.strokeLine(line.getStartX(), line.getStartY(), line.getEndX(), line.getEndY());
        }

        for (Circle spot : spots) {
            gc.setFill(spot.getFill());
            gc.fillOval(spot.getCenterX() - SPOT_RADIUS, spot.getCenterY() - SPOT_RADIUS, SPOT_RADIUS * 2, SPOT_RADIUS * 2);
            gc.setStroke(spot.getStroke());
            gc.setLineWidth(2);
            gc.strokeOval(spot.getCenterX() - SPOT_RADIUS, spot.getCenterY() - SPOT_RADIUS, SPOT_RADIUS * 2, SPOT_RADIUS * 2);
        }

        // Center Piece - Only Border
        centerPiece = new Circle(centerX, centerY, SPOT_RADIUS);
        centerPiece.getStyleClass().add("center-piece");
        centerPiece.setFill(Color.TRANSPARENT);
        centerPiece.setStroke(Color.GRAY);
        centerPiece.setStrokeWidth(2);
        centerPiece.setOnMouseClicked(this::onPieceClicked);

        gc.setFill(centerPiece.getFill());
        gc.fillOval(centerX - SPOT_RADIUS, centerY - SPOT_RADIUS, SPOT_RADIUS * 2, SPOT_RADIUS * 2);
        gc.setStroke(centerPiece.getStroke());
        gc.setLineWidth(2);
        gc.strokeOval(centerX - SPOT_RADIUS, centerY - SPOT_RADIUS, SPOT_RADIUS * 2, SPOT_RADIUS * 2);
    }

    private void onPieceClicked(MouseEvent event) {
        Circle clickedPiece = (Circle) event.getSource();
        if (selectedPiece != null) {
            selectedPiece.getStyleClass().remove("selected-piece");
        }
        clickedPiece.getStyleClass().add("selected-piece");
        selectedPiece = clickedPiece;
    }
}