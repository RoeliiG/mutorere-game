package be.kdg.integration2.mvpglobal.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

public class ComputerPlayer extends Player {
    private Difficulty difficulty;
    private Random random;


    public ComputerPlayer(Difficulty difficulty) {
        super();
        this.difficulty = difficulty;
        this.random = new Random();
    }


    public enum Difficulty {
        EASY, MEDIUM, HARD
    }

    @Override
    public String getplayerName() {
        return "Computer";
    }


//    public Move getMove (GameSession gameSession){ // method to be completed

    /// /        InferenceEngine engine = new InferenceEngine();
    /// /        Move move = new Move(board);
    /// /        Board board = gameSession.getBoard();
    /// /        engine.determineFacts(board);
    /// /        engine.applyRules(board, move);
    /// /        return move;
//    }

    public Move getMove(Board board) {
        switch (difficulty) {
            case EASY:
                return makeEasyMove(board);
            case MEDIUM:
                return makeMediumMove(board);
            case HARD:
                return makeHardMove(board);
            default:
                return makeEasyMove(board);
        }
    }

    private Move makeEasyMove(Board board) {
        int index = getRandomValidMove(board);
        return index != -1 ? new Move (board,index) : null;
    }

    private Move makeMediumMove(Board board) {
        //Try to block the player or make random move
        int index = getBlockingMove(board);
        if (index == -1) {
            index = getRandomValidMove(board);
        }
        return index != -1 ? new Move(board, index) : null;
    }

    private Move makeHardMove(Board board) {
        int index = getWinningMove(board);
        if (index == -1) {
            index = getBlockingMove(board);
        }
        if (index == -1) {
            index = getRandomValidMove(board);
        }
        return index != -1 ? new Move(board, index) : null;
    }

    private int getRandomValidMove(Board board) {
        List<Integer> validMoves = new ArrayList<>();
        for (int i = 0; i < board.getBoardState().length; i++) {
            if (board.getBoardState()[i].isPresent() &&
                    board.getBoardState()[i].get() == board.getCurrentMove()) {
                if (isValidMove(board, i)) {
                    validMoves.add(i);
                }
            }
        }
        return validMoves.isEmpty() ? -1 : validMoves.get(random.nextInt(validMoves.size()));
    }


    private int getBlockingMove(Board board) {
       Board.Stone opponentStone = board.getCurrentMove() == Board.Stone.BLACK ? Board.Stone.WHITE : Board.Stone.BLACK;

       for (int i = 0; i < board.getBoardState().length; i++) {
           if (board.getBoardState()[i].isPresent() && board.getBoardState()[i].get() == opponentStone) {
               if ( isValidMove(board,i)){
                   return i;
               }
           }
       }
       return -1;
    }


    private int getWinningMove(Board board) {
        for (int i = 0; i < board.getBoardState().length; i++) {
            if (board.getBoardState()[i].isPresent() &&
                    board.getBoardState()[i].get() == board.getCurrentMove()) {
                if (isValidMove(board, i)) {
                    return i;
                }
            }
        }
        return -1; //no winnig move
    }

    private boolean isValidMove(Board board, int index) {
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

    public Difficulty getDifficulty() {
        return difficulty;
    }
}
