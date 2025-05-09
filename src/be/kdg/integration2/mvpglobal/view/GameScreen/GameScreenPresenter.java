package be.kdg.integration2.mvpglobal.view.GameScreen;

import be.kdg.integration2.mvpglobal.MVPMain;
import be.kdg.integration2.mvpglobal.model.Board;
import be.kdg.integration2.mvpglobal.model.MVPModel;
import be.kdg.integration2.mvpglobal.model.Move;
import be.kdg.integration2.mvpglobal.model.statistics.GameStatisticsDatabase;
import be.kdg.integration2.mvpglobal.view.SoundManager;
import be.kdg.integration2.mvpglobal.view.UISettings;
import be.kdg.integration2.mvpglobal.view.endgamesummary.EndGameSummaryPresenter;
import be.kdg.integration2.mvpglobal.view.endgamesummary.EndGameSummaryView;
import be.kdg.integration2.mvpglobal.view.infoscreen.InfoScreenPresenter;
import be.kdg.integration2.mvpglobal.view.infoscreen.InfoScreenView;
import javafx.application.Platform;
import javafx.event.Event;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.net.MalformedURLException;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;


/**
 * Presenter class for the game screen that handles all game logic and user interactions.
 * Manages the game flow between human and AI turns, validates moves, updates the view,
 * and handles game over conditions.
 */
public class GameScreenPresenter {
    private final GameScreenView boardView;
    private final Board board;
    private final Move moveHandler;
    private final MVPModel model;
    private final UISettings uiSettings;
    private SoundManager soundManager;
    private Random rand;

    private boolean isRestrictedMove = true;  // Tracks if special move restrictions apply
    private final int totalMoves = 0; // Counts total moves in the game

    public GameScreenPresenter(Board board, Move moveHandler, GameScreenView boardView, MVPModel model, UISettings uiSettings, SoundManager soundManager) {
        this.board = board;
        this.moveHandler = moveHandler;
        this.boardView = boardView;
        this.model = model;
        this.uiSettings = uiSettings;
        this.soundManager = MVPMain.getSoundManager();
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
            soundManager.playlosingGameover();
            showEndGameScreen();
        });

        boardView.getRulesButton().setOnAction(event -> {
            InfoScreenView infoScreenView = new InfoScreenView(uiSettings);
            InfoScreenPresenter infoScreenPresenter = new InfoScreenPresenter(model, infoScreenView, uiSettings);
            Stage infoScreenStage = new Stage();
            infoScreenStage.initOwner(boardView.getScene().getWindow());
            infoScreenStage.initModality(Modality.APPLICATION_MODAL);
            Scene scene = new Scene(infoScreenView);
            infoScreenStage.setScene(scene);
            infoScreenStage.setTitle(uiSettings.getApplicationName() + " - Info");
            infoScreenView.getScene().getWindow().setHeight(uiSettings.getResY());
            infoScreenView.getScene().getWindow().setWidth(uiSettings.getResX() / 2);
            if (Files.exists(uiSettings.getApplicationIconPath())) {
                try {
                    infoScreenStage.getIcons().add(new Image(uiSettings.getApplicationIconPath().toUri().toURL().toString()));
                } catch (MalformedURLException ex) {
                    // do nothing, if toURL-conversion fails, program can continue
                }
            } else { // do nothing, if ApplicationIconImage is not available, program can continue
            }

            if (uiSettings.styleSheetAvailable()) {
                infoScreenView.getScene().getStylesheets().removeAll();
                try {
                    infoScreenView.getScene().getStylesheets().add(uiSettings.getStyleSheetPath().toUri().toURL().toString());
                } catch (MalformedURLException ex) {
                    // do nothing, if toURL-conversion fails, program can continue
                }
            }
            infoScreenStage.showAndWait();
        });

        highlightValidMoves();

        // If it's AI's turn first, trigger their move
        if (!model.getGameSession().isHumanTurn()) {
            new Timer().schedule(
                    new TimerTask() {
                        @Override
                        public void run() {
                            Platform.runLater(() -> {
                                handleAITurn();
                            });
                        }
                    },
                    randomNumber()  //"thinking time"
            );
        }
    }


    /**
     * Determines if a position triggers an instant win
     *
     * @param index Position index to check
     * @return True if position triggers instant win
     */
    private boolean isInstantWinPosition(int index) {
        int[] blockedPositions = {1, 2, 5, 6}; // positions that trigger instant win
        return Arrays.stream(blockedPositions).anyMatch(pos -> pos == index); //check if the index matches the values
    }


    private void showInvalidMoveAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.initOwner(boardView.getScene().getWindow());
        alert.setTitle("Invalid Move");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Handles click events on game pieces, validating and executing human player moves.
     *
     * @param event Mouse click event
     * @param index Index of the clicked piece
     */
    private void handlePieceClick(MouseEvent event, int index) {
        if (!model.getGameSession().isHumanTurn()) return;
        //System.out.println(index);

        if (soundManager != null) {
            soundManager.playPieceClick();
        }

        //Move restriction for black
        if (isRestrictedMove &&
                model.getGameSession().getHumanStoneColor() == Board.Stone.BLACK &&
                isInstantWinPosition(index)) {
            showInvalidMoveAlert("First turn restriction, Stone cannot be moved!");
            return;
        }
        // Check for turn 4 restrictions
        if (boardView.getTotalMoves() == 1) {
            Board.Stone humanColor = model.getGameSession().getHumanStoneColor();
            if ((humanColor == Board.Stone.BLACK && isInstantWinPosition(index) ||
                    (humanColor == Board.Stone.WHITE && isInstantWinPosition(index)))) {
                showInvalidMoveAlert("Stone is restricted, wait for next turn!");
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
                if(!model.getHumanPlayer().getplayerName().equals("Guest"))
                    GameStatisticsDatabase.addMove(model.getHumanPlayer(), boardView.getTimeRemaining());
                boardView.increaseMoves();
                boardView.resetTimer();
                updateView();

                if (board.isGameOver()) {
                    soundManager.playWinningGameOver();
                    showEndGameScreen();
                } else {
                    //Switch to AI turn
                    model.getGameSession().setHumanTurn(false);
                    boardView.updateTurnIndicator(false);
                    if (isRestrictedMove)
                        isRestrictedMove = false;

                    //Add delay to AI turn "thinking time"
                    new Timer().schedule(
                            new TimerTask() {
                                @Override
                                public void run() {
                                    Platform.runLater(() -> {
                                        handleAITurn();
                                    });
                                }
                            },
                            randomNumber()  // 2 second delay
                    );
                }
            }
        }

    }

    private long randomNumber() {
        rand = new Random();
        long number = rand.nextLong(1, 4);
        number *= 1000;
        return number;
    }

    /**
     * Manages the AI's turn, including move generation and execution.
     */
    private void handleAITurn() {

        if (soundManager != null) {
            soundManager.playPieceClick();
        }

        boolean applyRestrictions = isRestrictedMove && board.getCurrentMove() == Board.Stone.BLACK;

        // Add turn 4 restriction for AI
        if (boardView.getTotalMoves() == 3 && board.getCurrentMove() == Board.Stone.WHITE) {
            applyRestrictions = true; // Apply restrictions on 4th turn when AI is WHITE
        }

        Move aiMove = model.getComputerPlayer().getMove(board, applyRestrictions);

        if (aiMove != null && aiMove.makeMove(aiMove.getIndex())) {
            if (isRestrictedMove) isRestrictedMove = false;
            boardView.resetTimer();
            updateView();

            if (board.isGameOver()) {
                showEndGameScreen();
            } else {
                //Switch back to human turn
                boardView.updateTurnIndicator(model.getGameSession().isHumanTurn());

            }
        } else {
            //If AI has no valid moves but the game isnt over
            if (!board.isGameOver()) {
                //  model.getGameSession().setHumanTurn(true);
                boardView.updateTurnIndicator(model.getGameSession().isHumanTurn());

            }


        }
    }

    private void highlightValidMoves() {
        List<Integer> validMoves = new ArrayList<>();
        boolean isHumanTurn = model.getGameSession().isHumanTurn();
        int moveCount = boardView.getTotalMoves();
        Board.Stone currentStone = board.getCurrentMove();

        // Special positions that can trigger instant wins
        final int[] restrictedPositions = {1, 2, 5, 6}; // Central star points

        for (int i = 0; i < board.getBoardState().length; i++) {
            Optional<Board.Stone> stone = board.getBoardState()[i];

            // Only consider pieces of the current player's color
            if (stone.isPresent() && stone.get() == currentStone) {
                Move potentialMove = new Move(board, i);

                // Check if basic move is valid
                if (potentialMove.isValidMove(i)) {
                    boolean isRestricted = false;

                    // First move restrictions for BLACK
                    if (moveCount == 0 && currentStone == Board.Stone.BLACK) {
                        isRestricted = isInstantWinPosition(i);
                    }
                    // Fourth move restrictions (turn 3 in zero-based count)
                    else if (moveCount == 3) {
                        isRestricted = isInstantWinPosition(i);
                    }

                    if (!isRestricted) {
                        validMoves.add(i);
                    }
                }
            }
        }

        // Additional validation for special cases
        if (moveCount == 3) {
            // Remove restricted positions for the fourth move
            for (int pos : restrictedPositions) {
                validMoves.remove((Integer) pos);
            }
        }

        // Highlight valid moves in the view
        boardView.highlightMovablePieces(validMoves);

        // Special case: If no valid moves but game isn't over, switch turns
        if (validMoves.isEmpty() && !board.isGameOver()) {
            model.getGameSession().setHumanTurn(!isHumanTurn);
            boardView.updateTurnIndicator(model.getGameSession().isHumanTurn());
        }
    }

    //Returns true if humans Stone color is not the one that lost, meaning human won
    public boolean didHumanWin() {
        Board.Stone humanStoneColor = model.getGameSession().getHumanStoneColor();
        Board.Stone loserStoneColor = board.getCurrentMove();
        return humanStoneColor != loserStoneColor;
    }

    protected void showEndGameScreen() {
        if (soundManager != null && uiSettings.soundAvailable() && model.getGameSession().isHumanTurn()) {
            soundManager.playlosingGameover();
        } else if (soundManager != null && uiSettings.soundAvailable()) {
            soundManager.playWinningGameOver();
        }

        Platform.runLater(() -> {
            Stage currentStage = (Stage) boardView.getScene().getWindow();
            new GameOverAnimator().playGameOverAnimation(currentStage);
            new java.util.Timer().schedule(new java.util.TimerTask() {
                @Override
                public void run() {
                    javafx.application.Platform.runLater(() -> {
                        currentStage.close();
                        model.updatePlayerStats(didHumanWin());
                        Stage endGameStage = new Stage();
                        EndGameSummaryView endGameView = new EndGameSummaryView(uiSettings);
                        EndGameSummaryPresenter presenter = new EndGameSummaryPresenter(endGameView, model, uiSettings);
                        String winner = didHumanWin() ? model.getHumanPlayer().getplayerName() : "AI";
                        endGameView.getWinnerLabel().setText("Winner: " + winner);
                        Scene scene = new Scene(endGameView);
                        endGameStage.setScene(scene);
                        endGameStage.setFullScreenExitHint("");
                        endGameStage.setFullScreen(true);
                        if (uiSettings.styleSheetAvailable()) {
                            endGameStage.getScene().getStylesheets().removeAll();
                            try {
                                endGameStage.getScene().getStylesheets().add(
                                        uiSettings.getStyleSheetPath().toUri().toURL().toString()
                                );
                            } catch (MalformedURLException ex) {
                            }
                        }
                        endGameStage.show();
                        presenter.windowsHandler();
                    });
                }
            }, 2000); // Delay for 2 seconds after animation
        });
    }

    private void updateView() {
        boardView.drawBoard();
        highlightValidMoves();
        attachPieceHandlers();
    }

    private void attachPieceHandlers() {
        List<Circle> pieceCircles = boardView.getPieceCircles();
        for (int i = 0; i < pieceCircles.size(); i++) {
            int index = i;
            pieceCircles.get(index).setOnMouseClicked(event -> handlePieceClick(event, index));
        }
    }

    public void windowsHandler() {
        boardView.getScene().getWindow().setOnCloseRequest(event -> handleCloseEvent(event));
    }

    private void handleCloseEvent(Event event) {
        final Alert stopWindow = new Alert(Alert.AlertType.CONFIRMATION);
        stopWindow.initOwner(boardView.getScene().getWindow());
        stopWindow.setHeaderText("You're closing the application.");
        stopWindow.setContentText("Are you sure? Unsaved data may be lost.");
        stopWindow.setTitle("WARNING!");
        stopWindow.getButtonTypes().clear();
        ButtonType noButton = new ButtonType("No");
        ButtonType yesButton = new ButtonType("Yes");
        stopWindow.getButtonTypes().addAll(yesButton, noButton);
        stopWindow.showAndWait();
        if (stopWindow.getResult() == null || stopWindow.getResult().equals(noButton)) {
            event.consume();
        } else {
            boardView.getScene().getWindow().hide();
        }
    }
}