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

import java.util.*;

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
            boardView.getScene().getWindow().hide();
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
        if (!model.getGameSession().isHumanTurn()) return;
        // System.out.println(index);

        if (isFirstMove && isInstantWinPosition(index)) {
            showInvalidMoveAlert();
            return;
        }

        //Check if the clicked piece belongs to human player
        Optional<Board.Stone> clickedStone = board.getBoardState()[index];
        Board.Stone humanColor = model.getGameSession().getHumanStoneColor();

        if (clickedStone.isPresent() && clickedStone.get() == humanColor) {
            //Create fresh move handler for each move
            Move moveHandler = new Move(board, index);
            if (isFirstMove)
                isFirstMove = false;

            if (moveHandler.makeMove(index)) {
                boardView.resetTimer();
                updateView();
                highlightValidMoves();

                if (board.isGameOver()) {
                    boardView.getScene().getWindow().hide();
                    showEndGameScreen();
                } else {
                    //Switch to AI turn
                    model.getGameSession().setHumanTurn(false);
                    boardView.updateTurnIndicator(false);
                    if (isFirstMove)
                        isFirstMove = false;

                    //Add delay to AI turn "thinking time"
                    new java.util.Timer().schedule(
                            new java.util.TimerTask() {
                                @Override
                                public void run() {
                                    javafx.application.Platform.runLater(() -> {
                                        handleAITurn();
                                    });
                                }
                            },
                            2000  // 2 second delay
                    );
                }
            }
        }
    }

    private void handleAITurn () {
        // Get the AI's move
        Move aiMove = model.getComputerPlayer().getMove(board);
        if (aiMove != null && aiMove.makeMove(aiMove.getIndex())) {
            boardView.resetTimer();
            updateView();

            if(board.isGameOver()){
                showEndGameScreen();
                boardView.getScene().getWindow().hide();
            }else {
                //Switch back to human turn
                model.getGameSession().setHumanTurn(true);
                boardView.updateTurnIndicator(true);
                highlightValidMoves();
            }
        }else {
            //If AI has no valid moves but the game isnt over
            if (!board.isGameOver()){
                model.getGameSession().setHumanTurn(true);
                boardView.updateTurnIndicator(true);
                highlightValidMoves();
            }
        }
    }

    private void highlightValidMoves() {
        if (model.getGameSession().isHumanTurn()) {
            List<Integer> validIndices = new ArrayList<>();
            Board.Stone humanColor = model.getGameSession().getHumanStoneColor();

            for (int i = 0; i < board.getBoardState().length; i++) {
                Optional<Board.Stone> stone = board.getBoardState()[i];
                if (stone.isPresent() && stone.get() == humanColor && isValidMove(i)) {
                    validIndices.add(i);
                }
            }

            boardView.highlightPieces(validIndices);

        }else {
            // Clear highlights during AI's turn

            boardView.highlightPieces(Collections.emptyList());
        }
    }

    private boolean isValidMove(int index) {
        // Human can only move their own pieces
        Optional<Board.Stone> stone = board.getBoardState()[index];
        if (!stone.isPresent() || stone.get() != model.getGameSession().getHumanStoneColor()) {
            return false;
        }

        // Check adjacency rules
        if (index == 8) {
            return true; // Can always move to center
        }

        int prev = (index - 1 + 8) % 8;
        int next = (index + 1) % 8;
        return board.isEmptySpot(8) || board.isEmptySpot(prev) || board.isEmptySpot(next);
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
        highlightValidMoves();
        attachPieceHandlers();
    }

    private void attachPieceHandlers() {
        List<Circle> pieceCircles = boardView.getPieceCircles();
        for( int i =0 ; i < pieceCircles.size() ; i++ ) {
            int index = i;
            pieceCircles.get(index).setOnMouseClicked(event -> handlePieceClick(event, index));
        }
    }
}

