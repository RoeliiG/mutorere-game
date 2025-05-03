package be.kdg.integration2.mvpglobal.model;

import java.util.Optional;

/**
 * Represents a move in the game, containing logic for move validation and execution.
 */
public class Move {
    private final Board board;
    private final int index;

    public Move(Board board, int index) {
        this.board = board;
        this.index = index;
    }

    /**
     * Attempts to execute the move from the specified position.
     * @param fromIndex The position to move from
     * @return true if move was valid and executed, false otherwise
     */
    public boolean makeMove(int fromIndex) {
        if (!isValidMove(fromIndex)) {
            return false;
        }

        int emptyIndex = findEmptySpot();
        if (emptyIndex == -1) {
            return false;
        }

        // Perform the move
        board.setPiece(emptyIndex, board.getBoardState()[fromIndex]);
        board.setPiece(fromIndex, Optional.empty());

        // Switch turns
        board.switchTurn();
        return true;
    }

    // Original version that uses the stored index
    public boolean makeMove() {
        return makeMove(this.index);
    }


    /**
     * Validates if a move from the given position is allowed.
     * @param index The position to move from
     * @return true if move is valid, false otherwise
     */
    public boolean isValidMove(int index) {
        Optional<Board.Stone> stone = board.getBoardState()[index];
        if (stone.isPresent() && stone.get() == board.getCurrentMove()) {
            if (index == 8) {
                return true; // Can always move to the center if it's empty
            } else {
                int prev = (index - 1 + 8) % 8;
                int next = (index + 1) % 8;
                return board.isEmptySpot(8) || board.isEmptySpot(next) || board.isEmptySpot(prev);
            }
        }
        return false;
    }

    private int findEmptySpot() {
        for (int i = 0; i < board.getBoardState().length; i++) {
            if (board.isEmptySpot(i)) {
                return i;
            }
        }
        return -1;
    }

    public int getIndex() {
        return index;
    }


}