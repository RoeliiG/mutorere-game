package be.kdg.integration2.mvpglobal.model;

import java.util.Optional;

public class Move {
    private Board board;

    public Move(Board board) {
        this.board = board;
    }

    public boolean makeMove(int index) {
        if (!isValidMove(index)) {
            return false;
        }

        int emptyIndex = findEmptySpot();
        board.setPiece(emptyIndex, board.getBoardState()[index]);
        board.setPiece(index, Optional.empty());
        board.switchTurn();
        return true;
    }

    private boolean isValidMove(int index) {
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
}