package be.kdg.integration2.mvpglobal.model;

import java.util.Optional;

/**
 * Contains the rules and validation logic for the game board.
 * Determines valid moves and game over conditions.
 */

public class BoardRules {
    private Board board;

    public BoardRules(Board board) {
        this.board = board;
    }

    /**
     * Determines if the game is over by checking for valid moves.
     * @return true if current player has no valid moves, false otherwise
     */
    public boolean isGameOver() {
        for (int i = 0; i < board.getBoardState().length; i++) {
            if (board.getBoardState()[i].isPresent() && board.getBoardState()[i].get() == board.getCurrentMove()) {
                if (isValidMove(i)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Checks if a move from the given position is valid.
     * @param index position to move from
     * @return true if move is valid, false otherwise
     */
    private boolean isValidMove(int index) {
        Optional<Board.Stone> stone = board.getBoardState()[index];
        if (stone.isPresent() && stone.get() == board.getCurrentMove()) {
            if (index == 8) {
                return true;
            } else {
                int prev = (index - 1 + 8) % 8;
                int next = (index + 1) % 8;
                return board.isEmptySpot(8) || board.isEmptySpot(prev) || board.isEmptySpot(next);
            }
        }
        return false;
    }
}