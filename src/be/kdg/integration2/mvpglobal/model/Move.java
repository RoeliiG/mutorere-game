package be.kdg.integration2.mvpglobal.model;

import java.util.Optional;

/**
 * Represents a potential game move with validation and execution logic.
 * Handles the rules for moving stones on the board.
 */
public class Move {
    private Board board;
    private int index;


    /**
     * Creates a new Move for the given board and position.
     * @param board the game board
     * @param index the position to move from
     */
    public Move(Board board, int index) {
        this.board = board;
        this.index = index;
    }

    /**
     * Attempts to execute the move.
     * @param index the position to move from
     * @return true if move was successful, false otherwise
     */
    public boolean makeMove(int index) {
        if (!isValidMove(index)) {
            return false;
        }

        int emptyIndex = findEmptySpot();
        if (emptyIndex == -1) {
            return false; // no empty spot
        }

        // Perform the move
        board.setPiece(emptyIndex, board.getBoardState()[index]);
        board.setPiece(index, Optional.empty());

        // Switch turns
        board.switchTurn();
        return true;
    }


    /**
     * Validates if the move is legal.
     * @param index the position to move from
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


    /**
     * Finds the empty spot on the board.
     * @return index of empty spot, or -1 if none found
     */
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