package be.kdg.integration2.mvpglobal.model;

import be.kdg.integration2.mvpglobal.model.rulebasedsystem.InferenceEngine;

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
        // random valid move
        int index = getRandomValidMove(board);
        return new Move(board, index);
    }

    private Move makeMediumMove(Board board) {
        //Try to block the player or make random move
        int index = getBlockingMove(board);
        if (index == -1) {
            index = getRandomValidMove(board);
        }
        return new Move(board, index);
    }

    private Move makeHardMove(Board board) {
        int index = getWinningMove(board);
        if (index == -1) {
            index = getBlockingMove(board);
        }
        if (index == -1) {
            index = getRandomValidMove(board);
        }
        return new Move(board, index);
    }

    private int getRandomValidMove(Board board) {
        //Find a random move
        List<Integer> validMoves = new ArrayList<>();
        for (int i = 0; i < board.getBoardState().length; i++) {
            if (board.getBoardState()[i].isPresent() && board.getBoardState()[1].get() == board.getCurrentMove()) {
                if (board.isEmptySpot(8) || board.isEmptySpot((i + 1) % 8) || board.isEmptySpot((i - 1 + 8) % 8)) {
                    validMoves.add(i);
                }
            }
        }
        if (validMoves.isEmpty()) {
            return validMoves.get(random.nextInt(validMoves.size()));
        }
        return -1; //no valid moves
    }


    private int getBlockingMove(Board board) {
        // Try to block the player's move
        for (int i = 0; i < board.getBoardState().length; i++) {
            if (board.getBoardState()[i].isPresent() && board.getBoardState()[i].get() != board.getCurrentMove()) {
                if (board.isEmptySpot(8) || board.isEmptySpot((i + 1) % 8) || board.isEmptySpot((i - 1 + 8) % 8)) {
                    return i;
                }
            }
        }
        return -1; //no blocking move found
    }


    private int getWinningMove(Board board) {
        // Try to make a winning move
        for (int i = 0; i < board.getBoardState().length; i++) {
            if (board.getBoardState()[i].isPresent() && board.getBoardState()[i].get() == board.getCurrentMove()) {
                if (board.isEmptySpot(8) || board.isEmptySpot((i + 1) % 8) || board.isEmptySpot((i - 1 + 8) % 8)) {
                    return i;
                }
            }
        }
        return -1; //no winnig move
    }

    private boolean isValidMove(Board board, int index) {
        // Check if the move is valid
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
