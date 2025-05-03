package be.kdg.integration2.mvpglobal.model;

import be.kdg.integration2.mvpglobal.model.rulebasedsystem.InferenceEngine;
import java.util.*;

/**
 * Represents the computer opponent in the game, with different difficulty levels.
 * Implements AI strategies based on the selected difficulty.
 */

public class ComputerPlayer extends Player {
    private final Difficulty difficulty;
    private final Random random;
    private final GameSession gameSession;
    private final InferenceEngine inferenceEngine;

    public enum Difficulty {
        EASY, MEDIUM, HARD
    }

    public ComputerPlayer(Difficulty difficulty, GameSession gameSession) {
        super();
        this.difficulty = difficulty;
        this.random = new Random();
        this.gameSession = gameSession;
        this.inferenceEngine = new InferenceEngine();
    }

    /**
     * Generates a move based on the current board state and difficulty level.
     * @param board The current game board
     * @param applyFirstMoveRestrictions Whether to apply first move restrictions
     * @return The generated Move object
     */
    public Move getMove(Board board, boolean applyFirstMoveRestrictions) {
        switch (difficulty) {
            case EASY:
                return makeEasyMove(board, applyFirstMoveRestrictions);
            case MEDIUM:
                return makeMediumMove(board, applyFirstMoveRestrictions);
            case HARD:
                return makeHardMove(board, applyFirstMoveRestrictions);
            default:
                return makeEasyMove(board, applyFirstMoveRestrictions);
        }
    }


    @Override
    public String getplayerName() {
        return "Computer";
    }


    /**
     * Generates a move for easy difficulty (mostly random).
     * @param board The current game board
     * @param applyRestrictions Whether to apply first move restrictions
     * @return The generated Move object
     */
    private Move makeEasyMove(Board board, boolean applyRestrictions) {
        // For easy difficulty, use random moves
        int index = getRandomValidMove(board, applyRestrictions);
        return index != -1 ? new Move(board, index) : null;
    }


    /**
     * Generates a move for medium difficulty (uses some strategy).
     * @param board The current game board
     * @param applyRestrictions Whether to apply first move restrictions
     * @return The generated Move object
     */
    public Move makeMediumMove(Board board, boolean applyRestrictions) {
        // For medium difficulty, use inference engine but with limited rules
        Move move = new Move(board, -1); // Create move with invalid index initially
        inferenceEngine.determineFacts(board);
        inferenceEngine.applyRules(board, move);

        // If no rule fired or move is still invalid, fall back to random
        if (move.getIndex() == -1 || !move.isValidMove(move.getIndex())) {
            int index = getRandomValidMove(board, applyRestrictions);
            if (index != -1) {
                move = new Move(board, index);
            }
        }
        return move;
    }


    /**
     * Generates a move for hard difficulty (uses full strategy).
     * @param board The current game board
     * @param applyRestrictions Whether to apply first move restrictions
     * @return The generated Move object
     */
    private Move makeHardMove(Board board, boolean applyRestrictions) {
        // For hard difficulty, fully use the inference engine
        Move move = new Move(board, -1); // Create move with invalid index initially
        inferenceEngine.determineFacts(board);
        inferenceEngine.applyRules(board, move);

        // If no rule fired or move is still invalid, fall back to blocking/random
        if (move.getIndex() == -1 || !move.isValidMove(move.getIndex())) {
            int index = getWinningMove(board);
            if (index == -1) {
                index = getBlockingMove(board);
            }
            if (index == -1) {
                index = getRandomValidMove(board, applyRestrictions);
            }
            if (index != -1) {
                move = new Move(board, index);
            }
        }
        return move;
    }

    private int getRandomValidMove(Board board, boolean applyRestrictions) {
        List<Integer> validMoves = new ArrayList<>();

        for (int i = 0; i < board.getBoardState().length; i++) {
            if (board.getBoardState()[i].isPresent() &&
                    board.getBoardState()[i].get() == board.getCurrentMove()) {

                // Skip restricted positions if this is first move as BLACK
                if (applyRestrictions && isRestrictedPosition(i)) {
                    continue;
                }

                if (isValidMove(board, i)) {
                    validMoves.add(i);
                }
            }
        }
        return validMoves.isEmpty() ? -1 : validMoves.get(random.nextInt(validMoves.size()));
    }

    // Check if position is restricted (1, 2, 5, 6)
    private boolean isRestrictedPosition(int index) {
        int[] restrictedPositions = {1, 2, 5, 6};
        return Arrays.stream(restrictedPositions).anyMatch(pos -> pos == index);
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

    public InferenceEngine getInferenceEngine() {
        return inferenceEngine;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }
}
