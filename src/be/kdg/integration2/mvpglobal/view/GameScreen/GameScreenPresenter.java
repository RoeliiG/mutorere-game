package be.kdg.integration2.mvpglobal.view.GameScreen;

import be.kdg.integration2.mvpglobal.model.Board;
import be.kdg.integration2.mvpglobal.model.MVPModel;
import be.kdg.integration2.mvpglobal.model.Move;
import be.kdg.integration2.mvpglobal.view.UISettings;
import be.kdg.integration2.mvpglobal.view.endgamesummary.EndGameSummaryPresenter;
import be.kdg.integration2.mvpglobal.view.endgamesummary.EndGameSummaryView;
import javafx.scene.control.Alert;
import javafx.scene.input.MouseEvent;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

import java.util.Arrays;
import java.util.List;
public class GameScreenPresenter {
    private GameScreenView boardView;
    private Board board;
    private Move moveHandler;
    private MVPModel model;
    private UISettings uiSettings;

    private boolean isFirstMove = true;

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

        boardView.getQuitButton().setOnAction(event -> {
            showEndGameScreen();

        });
    }

    private boolean isInstantWinPosition(int index) {
        int[] blockedPositions = {1, 2, 5, 6}; // positions that trigger instant win
        return Arrays.stream(blockedPositions).anyMatch(pos -> pos == index); //check if the index matches the values
    }

    private void showInvalidMoveAlert() {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Invalid Move");
        alert.setHeaderText("First Move Restriction");
        alert.setContentText("You cannot move middle pieces as your first move. Please select another piece.");
        alert.showAndWait();
    }


    private void handlePieceClick(MouseEvent event, int index) {
       if(!model.getGameSession().isHumanPlayer()) return;
       // System.out.println(index);

        if (isFirstMove && isInstantWinPosition(index)) {
            showInvalidMoveAlert();
            return;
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
                    2000 // 2-second delay for the AI's "thinking" time
            );
        }

    }

    protected void showEndGameScreen() {
        boolean didHumanWin = (board.getCurrentMove() == Board.Stone.BLACK && model.getGameSession().isHumanPlayer()) ||
                (board.getCurrentMove() == Board.Stone.WHITE && !model.getGameSession().isHumanPlayer());

        model.updatePlayerStats(didHumanWin);

        Stage endGameStage = new Stage();
        EndGameSummaryView endGameView = new EndGameSummaryView(uiSettings);

        String winner = didHumanWin ? model.getHumanPlayer().getplayerName() : "AI";
        endGameView.getWinnerLabel().setText("Winner: " + winner);
        new EndGameSummaryPresenter(endGameView, model, endGameStage, uiSettings);

        endGameStage.setFullScreenExitHint("");
        endGameStage.setFullScreen(true);
        endGameStage.show();
    }

    private void updateView() {
        boardView.drawBoard();
        eventHandler();  // Reattach event handlers after redraw
    }
}