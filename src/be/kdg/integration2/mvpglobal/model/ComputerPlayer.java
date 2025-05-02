package be.kdg.integration2.mvpglobal.model;

import java.util.*;

/**
 * Represents the computer player with different difficulty levels.
 * Implements AI move strategies based on difficulty setting.
 */

public class ComputerPlayer extends Player {
    private Difficulty difficulty;
    private Random random;
    private GameSession gameSession;

    /**
     * Difficulty levels for the computer AI:
     * EASY - Makes random valid moves
     * MEDIUM - Blocks opponent when possible
     * HARD - Looks for winning moves first
     */
    public enum Difficulty {
        EASY, MEDIUM, HARD
    }

    /**
     * Constructs a ComputerPlayer with specified difficulty.
     * @param difficulty the difficulty level
     * @param gameSession the current game session
     */
    public ComputerPlayer(Difficulty difficulty, GameSession gameSession) {
        super();
        this.difficulty = difficulty;
        this.random = new Random();
        this.gameSession = gameSession;
    }


    /**
     * Gets the computer's name.
     * @return "Computer"
     */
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


    /**
     * Gets the computer's move based on current difficulty level.
     * @param board current game board state
     * @param applyFirstMoveRestrictions whether to restrict first move positions
     * @return Move object representing selected move, or null if no valid moves
     */

    public Move getMove(Board board,  boolean applyFirstMoveRestrictions) {
        switch (difficulty) {
            case EASY:
                return makeEasyMove(board, applyFirstMoveRestrictions);
            case MEDIUM:
                return makeMediumMove(board, applyFirstMoveRestrictions);
            case HARD:
                return makeHardMove(board,  applyFirstMoveRestrictions);
            default:
                return makeEasyMove(board,  applyFirstMoveRestrictions);
        }
    }

    private Move makeEasyMove(Board board, boolean applyRestrictions) {
        int index = getRandomValidMove(board, applyRestrictions);
        return index != -1 ? new Move (board,index) : null;
    }

    private Move makeMediumMove(Board board,  boolean applyRestrictions) {
        //Try to block the player or make random move
        int index = getBlockingMove(board);
        if (index == -1) {
            index = getRandomValidMove(board, applyRestrictions);
        }
        return index != -1 ? new Move(board, index) : null;
    }

    private Move makeHardMove(Board board, boolean applyRestrictions) {
        int index = getWinningMove(board);
        if (index == -1) {
            index = getBlockingMove(board);
        }
        if (index == -1) {
            index = getRandomValidMove(board, applyRestrictions);
        }
        return index != -1 ? new Move(board, index) : null;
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

    public Difficulty getDifficulty() {
        return difficulty;
    }
}
