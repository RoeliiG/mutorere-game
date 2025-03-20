package be.kdg.integration2.mvpglobal.view.GameScreen;

import be.kdg.integration2.mvpglobal.model.Board;
import be.kdg.integration2.mvpglobal.model.MVPModel;
import be.kdg.integration2.mvpglobal.model.Move;
import be.kdg.integration2.mvpglobal.view.LogIn.LogInScreenView;
import be.kdg.integration2.mvpglobal.view.UISettings;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.MouseEvent;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

import java.util.List;
public class GameScreenPresenter {
    private GameScreenView boardView;
    private Board board;
    private Move moveHandler;

    public GameScreenPresenter(Board board, Move moveHandler, GameScreenView boardView) {
        this.board = board;
        this.moveHandler = moveHandler;
        this.boardView = boardView;
        eventHandler();
        updateView();
    }

    private void eventHandler() {
        List<Circle> pieceCircles = boardView.getPieceCircles();
        for (int i = 0; i < pieceCircles.size(); i++) {
            int index = i;
            pieceCircles.get(i).setOnMouseClicked(event -> handlePieceClick(event, index));
        }

        boardView.getQuitButton().setOnAction(event -> boardView.getScene().getWindow().hide());

    }

    private void handlePieceClick(MouseEvent event, int index) {
        if (moveHandler.makeMove(index)) {
            updateView();
        }
    }

    private void updateView() {
        boardView.drawBoard();
        eventHandler();  // Reattach event handlers after redraw
    }
}