package be.kdg.integration2.mvpglobal.model;

import java.util.Optional;
public class BoardRules {
    private Board board;

    public BoardRules(Board board) {
        this.board = board;
    }

    public boolean isGameOver() {
        for (int i = 0; i < board.getBoardState().length; i++) {
            if (board.getBoardState()[i].isPresent() && board.getBoardState()[i].get() == board.getCurrentMove()) {
                if (isValidMove(i)) {
                    return false; // There is at least one valid move, so the game is not over
                }
            }
        }
        return true; // No valid moves left, game is over
    }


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