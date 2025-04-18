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

    private boolean isRestrictedMove = true;
    private int totalMoves = 0;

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


        // If it's AI's turn first, trigger their move
        if (!model.getGameSession().isHumanTurn()) {
            new java.util.Timer().schedule(
                    new java.util.TimerTask() {
                        @Override
                        public void run() {
                            javafx.application.Platform.runLater(() -> {
                                handleAITurn();
                            });
                        }
                    },
                    500  //"thinking time"
            );
        }
    }

    private boolean isInstantWinPosition(int index) {
        int[] blockedPositions = {1, 2, 5, 6}; // positions that trigger instant win
        return Arrays.stream(blockedPositions).anyMatch(pos -> pos == index); //check if the index matches the values
    }


    private void showInvalidMoveAlert() {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Invalid Move");
        alert.setHeaderText("Invalid Move Restriction");
        alert.setContentText("You cannot move this piece in this turn. Please select another piece.");
        alert.showAndWait();
    }


    private void handlePieceClick(MouseEvent event, int index) {
        if (!model.getGameSession().isHumanTurn()) return;
        //System.out.println(index);

        if (isRestrictedMove &&
                model.getGameSession().getHumanStoneColor() == Board.Stone.BLACK &&
                isInstantWinPosition(index)) {
            showInvalidMoveAlert();
            return;
        }
        // Check for turn 4 restrictions
        if (boardView.getTotalMoves() == 3) { // 0-based, so 3 means 4th turn
            Board.Stone humanColor = model.getGameSession().getHumanStoneColor();
            if ((humanColor == Board.Stone.BLACK && (index == 1 || index == 2 || index == 5 || index == 6)) ||
                    (humanColor == Board.Stone.WHITE && (index == 1 || index == 2 || index == 5 || index == 6))) {
                showInvalidMoveAlert();
                return;
            }
        }

        //Check if the clicked piece belongs to human player
        Optional<Board.Stone> clickedStone = board.getBoardState()[index];
        Board.Stone humanColor = model.getGameSession().getHumanStoneColor();

        if (clickedStone.isPresent() && clickedStone.get() == humanColor) {
            //Create fresh move handler for each move
            Move moveHandler = new Move(board, index);
            if (isRestrictedMove)
                isRestrictedMove = false;

            if (moveHandler.makeMove(index)) {
                totalMoves++;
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
                    if (isRestrictedMove)
                        isRestrictedMove = false;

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
                            500  // 2 second delay
                    );
                }
            }
        }

    }

    private void handleAITurn () {
        // Get the AI's move

        boolean applyRestrictions = isRestrictedMove && board.getCurrentMove() == Board.Stone.BLACK;

        // Add turn 4 restriction for AI
        if (boardView.getTotalMoves() == 3 && board.getCurrentMove() == Board.Stone.WHITE) {
            applyRestrictions = true; // Apply restrictions on 4th turn when AI is WHITE
        }

        Move aiMove = model.getComputerPlayer().getMove(board, applyRestrictions);

        if (aiMove != null && aiMove.makeMove(aiMove.getIndex())) {
            if (isRestrictedMove) isRestrictedMove = false;
            totalMoves++;
            boardView.resetTimer();
            updateView();

            if(board.isGameOver()){
                showEndGameScreen();
                boardView.getScene().getWindow().hide();
            }else {
                //Switch back to human turn
                boardView.updateTurnIndicator(model.getGameSession().isHumanTurn());
                highlightValidMoves();
            }
        }else {
            //If AI has no valid moves but the game isnt over
            if (!board.isGameOver()){
              //  model.getGameSession().setHumanTurn(true);
                boardView.updateTurnIndicator(model.getGameSession().isHumanTurn());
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

