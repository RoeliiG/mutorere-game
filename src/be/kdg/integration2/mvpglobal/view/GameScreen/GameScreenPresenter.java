package be.kdg.integration2.mvpglobal.view.GameScreen;

import be.kdg.integration2.mvpglobal.model.Board;
import be.kdg.integration2.mvpglobal.model.MVPModel;
import be.kdg.integration2.mvpglobal.model.Move;
import be.kdg.integration2.mvpglobal.view.LogIn.LogInScreenView;
import be.kdg.integration2.mvpglobal.view.UISettings;
import be.kdg.integration2.mvpglobal.view.endgamesummary.EndGameSummaryPresenter;
import be.kdg.integration2.mvpglobal.view.endgamesummary.EndGameSummaryView;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.MouseEvent;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

import java.util.List;
public class GameScreenPresenter {
    private GameScreenView boardView;
    private Board board;
    private Move moveHandler;
    private MVPModel model;

    public GameScreenPresenter(Board board, Move moveHandler, GameScreenView boardView, MVPModel model) {
        this.board = board;
        this.moveHandler = moveHandler;
        this.boardView = boardView;
        this.model = model;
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
        // Ensure the player can only move their own pieces
        if (model.getGameSession().isHumanPlayer() && board.getBoardState()[index].isPresent() && board.getBoardState()[index].get() == board.getCurrentMove()) {

            if (moveHandler.makeMove(index)) {
                boardView.resetTimer(); // Reset the timer after a move
                model.getGameSession().setHumanTurn(false);//switch to AI
                boardView.updateTurnIndicator(model.getGameSession().isHumanPlayer()); // Update the turn indicator
                updateView();
                //Check if the game is over after the player's move
                if (board.isGameOver()) {
                    showEndGameScreen();
                } else {
                    handleAITurn(); //let ai make the move
                }
            }
        }
    }

    private void handleAITurn() {
        // Get the AI's move
        Move aiMove = model.getComputerPlayer().getMove(board);
        if (aiMove != null) {
            // Simulate a delay for the AI's "thinking" time
            new java.util.Timer().schedule(
                    new java.util.TimerTask() {
                        @Override
                        public void run() {
                            javafx.application.Platform.runLater(() -> {
                                aiMove.makeMove(aiMove.getIndex()); // Make the AI's move
                                boardView.drawBoard();
                                boardView.resetTimer(); // Reset the timer after the AI's move
                                model.getGameSession().setHumanTurn(true); //switch to humans turn
                                boardView.updateTurnIndicator(model.getGameSession().isHumanPlayer());
                                updateView();

                                // Check if the game is over after the AI's move
                                if (board.isGameOver()) {
                                    showEndGameScreen();
                                }
                            });
                        }
                    },
                    5000 // 5-second delay for the AI's "thinking" time
            );
        }

    }

    private void showEndGameScreen() {
        // Determine the winner
        boolean didHumanWin = (board.getCurrentMove() == Board.Stone.BLACK && model.getGameSession().isHumanPlayer()) ||
                (board.getCurrentMove() == Board.Stone.WHITE && !model.getGameSession().isHumanPlayer());

        // Update player stats
        model.updatePlayerStats(didHumanWin);

        // Show the endgame screen
        Stage endGameStage = new Stage();
        new EndGameSummaryView(endGameStage);
    }

    private void updateView() {
        boardView.drawBoard();
        eventHandler();  // Reattach event handlers after redraw
    }
}