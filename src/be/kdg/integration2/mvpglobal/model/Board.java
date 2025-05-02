package be.kdg.integration2.mvpglobal.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
/**
 * Represents the game board for the MVP game, managing stone positions and game state.
 * The board consists of 8 positions around a circle (indices 0-7) and 1 center position (index 8).
 */
public class Board {
    /**
     * Enum representing the two types of stones in the game.
     * BLACK stones typically start at positions 4-7, WHITE at 0-3.
     */
    public enum Stone { BLACK, WHITE }

    private Stone currentMove;
    private List<Optional<Stone>> locations;

    /**
     * Constructs a new Board and initializes the game.
     */
    public Board() {
        initializeGame();
    }

    /**
     * Initializes the game with default stone positions (WHITE at top, BLACK at bottom).
     * Positions 0-3: WHITE stones
     * Positions 4-7: BLACK stones
     * Position 8: Empty center
     */
    public void initializeGame() {
        locations = new ArrayList<>(List.of(
                Optional.of(Stone.WHITE), Optional.of(Stone.WHITE),
                Optional.of(Stone.WHITE), Optional.of(Stone.WHITE),
                Optional.of(Stone.BLACK), Optional.of(Stone.BLACK),
                Optional.of(Stone.BLACK), Optional.of(Stone.BLACK),
                Optional.empty()
        ));
    }

    /**
     * Initializes the game with human player as WHITE (flipped stone positions).
     * Used when human chooses to play as WHITE stones.
     */
    public void initializeGameWithHumanAsWhite() {
        locations = new ArrayList<>(List.of(
                Optional.of(Stone.BLACK), Optional.of(Stone.BLACK),
                Optional.of(Stone.BLACK), Optional.of(Stone.BLACK),
                Optional.of(Stone.WHITE), Optional.of(Stone.WHITE),
                Optional.of(Stone.WHITE), Optional.of(Stone.WHITE),
                Optional.empty()
        ));
    }

    /**
     * Initializes the game based on whether the human player is BLACK or WHITE.
     * @param isHumanBlack true if human plays as BLACK, false if as WHITE
     */
    public void initializeForPlayer(boolean isHumanBlack) {
        if (isHumanBlack) {
            initializeGame();
            currentMove = Stone.BLACK;
        } else {
            initializeGameWithHumanAsWhite();
            currentMove = Stone.BLACK;
        }
    }

    /**
     * Checks if the game is over by verifying if current player has any valid moves.
     * @return true if game is over, false otherwise
     */
    public boolean isGameOver() {
        BoardRules rules = new BoardRules(this);
        return rules.isGameOver();
    }

    /**
     * Gets the current state of the board.
     * @return array of Optional<Stone> representing the board state
     */
    public Optional<Stone>[] getBoardState() {
        return locations.toArray(new Optional[0]);
    }

    /**
     * Gets the current player's turn.
     * @return current Stone (BLACK or WHITE)
     */
    public Stone getCurrentMove() {
        return currentMove;
    }

    /**
     * Switches the current player's turn.
     */
    protected void switchTurn() {
        currentMove = (currentMove == Stone.BLACK) ? Stone.WHITE : Stone.BLACK;
    }

    /**
     * Checks if a spot on the board is empty.
     * @param index position to check
     * @return true if spot is empty, false otherwise
     */
    public boolean isEmptySpot(int index) {
        return locations.get(index).isEmpty();
    }

    /**
     * Sets a stone at a specific position on the board.
     * @param index position to set
     * @param stone stone to place (can be empty)
     */
    protected void setPiece(int index, Optional<Stone> stone) {
        locations.set(index, stone);
    }


    public boolean endMoveAIPossible() {
        return false;
    }
    public boolean endMovePlayerPossible() {
        return false;
    }
    public boolean otherFactPossible() { return false;}
    public boolean endWinningPositionAIPossible() {
        return false;
    }
    public boolean endWinningPositionPlayerPossible() {
        return false;
    }
    public void determineBlockEndMove (Move move) {
        // change attributes of move
    }
    public void determineBlockWinningPositionMove (Move move) {
        // change attributes of move
    }
    public void determineEndMove (Move move) {
        // change attributes of move
    }
    public void determineGoodMove (Move move) {
        // change attributes of move
    }
    public void determineRandomMove (Move move) {
        // change attributes of move
    }
    public void determineWinningPositionMove (Move move) {
        // change attributes of move
    }

}