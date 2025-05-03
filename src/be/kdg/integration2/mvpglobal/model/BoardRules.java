package be.kdg.integration2.mvpglobal.model;

import java.util.Optional;

/**
 * Handles game rule validation and enforcement for the Mu Torere board.
 * Works in conjunction with the Board class to determine valid moves and game over conditions.
 */
public class BoardRules {
    private final Board board;

    public BoardRules(Board board) {
        this.board = board;
    }


    /**
     * Checks if the game is over by verifying if current player has any valid moves.
     * @return true if game is over, false otherwise
     */
    public boolean isGameOver() {
        for (int i = 0; i < board.getBoardState().length; i++) {
            if (board.getBoardState()[i].isPresent() && board.getBoardState()[i].get() == board.getCurrentMove()) {
                if (isValidMove(i)) {
                    return false; // There is at least one valid move
                }
            }
        }
        return true; // No valid moves left, game is over
    }


    /**
     * Validates if a move from the given position is allowed by game rules.
     * @param index The position to move from
     * @return true if the move is valid, false otherwise
     */
    private boolean isValidMove(int index) {
        Optional<Board.Stone> stone = board.getBoardState()[index];
        if (stone.isPresent() && stone.get() == board.getCurrentMove()) {
            if (index == 8) {
                return true; // Can always move to the center if it's empty
            } else {
                int prev = (index - 1 + 8) % 8;
                int next = (index + 1) % 8;
                return board.isEmptySpot(8) || board.isEmptySpot(prev) || board.isEmptySpot(next);
            }
        }
        return false;
    }
}