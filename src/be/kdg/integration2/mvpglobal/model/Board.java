package be.kdg.integration2.mvpglobal.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * Represents the game board for Mu Torere, managing the state of the game including stone positions,
 * current player turn, and game rules enforcement. The board consists of 8 outer positions and 1 center position.
 *
 * The class provides methods for:
 * - Initializing and resetting the game state
 * - Validating and executing moves
 * - Determining game over conditions
 * - AI move strategy implementations
 * - Querying board state information
 */

public class Board {
    public enum Stone {BLACK, WHITE}

    private Stone currentMove;
    private List<Optional<Stone>> locations;
    private Stone humanStoneColor = Stone.BLACK;

    public Board() {
        initializeGame();
    }

    public void initializeGame() {
        locations = new ArrayList<>(List.of(
                Optional.of(Stone.WHITE), Optional.of(Stone.WHITE),
                Optional.of(Stone.WHITE), Optional.of(Stone.WHITE),
                Optional.of(Stone.BLACK), Optional.of(Stone.BLACK),
                Optional.of(Stone.BLACK), Optional.of(Stone.BLACK),
                Optional.empty()
        ));
    }

    public void initializeGameWithHumanAsWhite() {
        locations = new ArrayList<>(List.of(
                Optional.of(Stone.BLACK), Optional.of(Stone.BLACK), // AI pieces (positions 0-3)
                Optional.of(Stone.BLACK), Optional.of(Stone.BLACK),
                Optional.of(Stone.WHITE), Optional.of(Stone.WHITE), // Human pieces (positions 4-7)
                Optional.of(Stone.WHITE), Optional.of(Stone.WHITE),
                Optional.empty()  // Center position (8)
        ));
    }

    /**
     * Initializes the game board with stones in starting positions.
     * Human player stones are set based on the isHumanBlack parameter.
     */
    public void initializeForPlayer(boolean isHumanBlack) {
        if (isHumanBlack) {
            initializeGame(); // Human is BLACK Stone, starts first
            currentMove = Stone.BLACK;
            humanStoneColor = Stone.BLACK;
        } else {
            initializeGameWithHumanAsWhite();
            currentMove = Stone.BLACK; // AI (BLACK Stone) starts first
            humanStoneColor = Stone.WHITE;
        }
    }

    /**
     * Checks if the game is over by verifying if the current player has any valid moves left.
     * @return true if the game is over, false otherwise
     */
    public boolean isGameOver() {
        BoardRules rules = new BoardRules(this);
        return rules.isGameOver();
    }

    /**
     * Gets the current state of the board as an array of Optional<Stone>.
     * @return array representing stone positions (empty for unoccupied spots)
     */
    public Optional<Stone>[] getBoardState() {
        return locations.toArray(new Optional[0]);
    }


    private List<Integer> getAdjacentPositions(int position) {
        List<Integer> adjacent = new ArrayList<>();
        if (position == 8) { // Center position
            for (int i = 0; i < 8; i++) {
                adjacent.add(i);
            }
        } else { // Outer positions
            adjacent.add((position - 1 + 8) % 8); // Previous position
            adjacent.add((position + 1) % 8);      // Next position
            adjacent.add(8);                       // Center
        }
        return adjacent;
    }


    // Fix AI stone color determination (should be opposite of human)
    public Stone getAIStoneColor() {
        return (humanStoneColor == Stone.BLACK) ? Stone.WHITE : Stone.BLACK;
    }

    private boolean wouldWinByMovingToCenter(int fromPos, Board.Stone stone) {
        // Check if moving this piece to center would block all opponent moves
        Board.Stone opponent = (stone == Stone.BLACK) ? Stone.WHITE : Stone.BLACK;
        return !hasValidMoves(opponent, fromPos);
    }

    private boolean wouldWinByMovingFromCenter(int toPos, Board.Stone stone) {
        // Check if moving from center to this position would block all opponent moves
        Board.Stone opponent = (stone == Stone.BLACK) ? Stone.WHITE : Stone.BLACK;
        return !hasValidMoves(opponent, 8);
    }

    // Original method with excluded position
    private boolean hasValidMoves(Board.Stone stone, int excludedPos) {
        for (int i = 0; i < 9; i++) {
            if (i == excludedPos) continue;
            if (getBoardState()[i].isPresent() && getBoardState()[i].get() == stone) {
                if (isValidMoveForStone(i, stone)) {
                    return true;
                }
            }
        }
        return false;
    }

    // Add this overloaded version without excluded position
    public boolean hasValidMoves(Board.Stone stone) {
        return hasValidMoves(stone, -1); // -1 means no position is excluded
    }

    private boolean canStoneWinNext(Stone stone) {
        for (int i = 0; i < 9; i++) {
            if (getBoardState()[i].isPresent() && getBoardState()[i].get() == stone) {
                List<Integer> adj = getAdjacentPositions(i);
                for (int pos : adj) {
                    if (isEmptySpot(pos)) {
                        // Simulate move
                        setPiece(pos, getBoardState()[i]);
                        setPiece(i, Optional.empty());

                        boolean wins = !hasValidMoves(getOpponentStone(stone));

                        // Undo move
                        setPiece(i, getBoardState()[pos]);
                        setPiece(pos, Optional.empty());

                        if (wins) return true;
                    }
                }
            }
        }
        return false;
    }

    public boolean canAIWinNext() {
        return canStoneWinNext(getAIStoneColor());
    }

    public boolean canPlayerWinNext() {
        return canStoneWinNext(humanStoneColor);
    }

    public boolean determineStrategicFallback(Move move) {
        Board.Stone aiStone = getAIStoneColor();

        // Try to maintain piece connectivity
        for (int i = 0; i < 8; i++) {
            if (getBoardState()[i].isPresent() && getBoardState()[i].get() == aiStone) {
                int prev = (i - 1 + 8) % 8;
                int next = (i + 1) % 8;

                // Prefer moves that maintain adjacency
                if (isEmptySpot(prev) && isValidMoveForStone(i, aiStone)) {
                    move.makeMove(i);
                    return true;
                }
                if (isEmptySpot(next) && isValidMoveForStone(i, aiStone)) {
                    move.makeMove(i);
                    return true;
                }
            }
        }
        return false;
    }

    private boolean isValidMoveForStone(int pos, Board.Stone stone) {
        if (pos == 8) { // Center
            return true; // Can always move from center if it's occupied by this stone
        } else {
            int prev = (pos - 1 + 8) % 8;
            int next = (pos + 1) % 8;
            return isEmptySpot(8) || isEmptySpot(prev) || isEmptySpot(next);
        }
    }

    // Check if center is occupied
    public boolean isCenterOccupied() {
        return getBoardState()[8].isPresent();
    }

    // Check if player has piece adjacent to center
    public boolean isPlayerAdjacentToCenter() {
        Board.Stone playerStone = humanStoneColor;
        for (int i = 0; i < 8; i++) {
            if (getBoardState()[i].isPresent() && getBoardState()[i].get() == playerStone) {
                return true;
            }
        }
        return false;
    }

    // Check if AI has piece adjacent to center
    public boolean isAIAdjacentToCenter() {
        Board.Stone aiStone = (humanStoneColor == Stone.BLACK) ? Stone.BLACK : Stone.WHITE;
        for (int i = 0; i < 8; i++) {
            if (getBoardState()[i].isPresent() && getBoardState()[i].get() == aiStone) {
                return true;
            }
        }
        return false;
    }

    // Determine a winning move for AI
    public boolean determineWinningMove(Move move) {
        Board.Stone aiStone = (humanStoneColor == Stone.BLACK) ? Stone.BLACK : Stone.WHITE;

        // Check moves to center
        if (isEmptySpot(8)) {
            for (int i = 0; i < 8; i++) {
                if (getBoardState()[i].isPresent() && getBoardState()[i].get() == aiStone) {
                    // Simulate move
                    setPiece(8, getBoardState()[i]);
                    setPiece(i, Optional.empty());
                    boolean wins = !hasValidMoves(getOpponentStone(humanStoneColor));
                    // Undo move
                    setPiece(i, getBoardState()[8]);
                    setPiece(8, Optional.empty());

                    if (wins) {
                        move.makeMove(i);
                        return true;
                    }
                }
            }
        }

        // Check moves from center
        if (getBoardState()[8].isPresent() && getBoardState()[8].get() == aiStone) {
            for (int i = 0; i < 8; i++) {
                if (isEmptySpot(i)) {
                    // Simulate move
                    setPiece(i, getBoardState()[8]);
                    setPiece(8, Optional.empty());
                    boolean wins = !hasValidMoves(getOpponentStone(humanStoneColor));
                    // Undo move
                    setPiece(8, getBoardState()[i]);
                    setPiece(i, Optional.empty());

                    if (wins) {
                        move.makeMove(8);
                        return true;
                    }
                }
            }
        }
        return false;
    }

    // Determine a move that blocks player's win
    public boolean determineBlockingMove(Move move) {
        Board.Stone playerStone = (humanStoneColor == Stone.BLACK) ? Stone.WHITE : Stone.BLACK;
        return findWinningMove(move, playerStone);
    }

    private boolean findWinningMove(Move move, Stone stone) {
        // Check center moves first
        if (isEmptySpot(8)) {
            for (int i = 0; i < 8; i++) {
                if (getBoardState()[i].isPresent() && getBoardState()[i].get() == stone) {
                    if (wouldWinByMovingToCenter(i, stone)) {
                        move.makeMove(i); // From position
                        return true;
                    }
                }
            }
        }

        // Check moves from center
        if (getBoardState()[8].isPresent() && getBoardState()[8].get() == stone) {
            for (int i = 0; i < 8; i++) {
                if (isEmptySpot(i)) {
                    if (wouldWinByMovingFromCenter(i, stone)) {
                        move.makeMove(8); // From center
                        return true;
                    }
                }
            }
        }
        return false;
    }

    // Determine a move that controls center
    public boolean determineCenterControlMove(Move move) {
        Board.Stone aiStone = (humanStoneColor == Stone.BLACK) ? Stone.BLACK : Stone.WHITE;

        // If center is empty, try to move a piece there
        if (isEmptySpot(8)) {
            for (int i = 0; i < 8; i++) {
                if (getBoardState()[i].isPresent() && getBoardState()[i].get() == aiStone) {
                    move.makeMove(i); // Set the move index
                    return true;      // Valid move found
                }
            }
        }
        return false;
    }

    // Determine a good strategic move
    public boolean determineGoodMove(Move move) {
        Board.Stone aiStone = (humanStoneColor == Stone.BLACK) ? Stone.BLACK : Stone.WHITE;

        // Try to maintain control of the center
        if (getBoardState()[8].isPresent() && getBoardState()[8].get() == aiStone) {
            // Move from center to an empty outer position
            for (int i = 0; i < 8; i++) {
                if (isEmptySpot(i)) {
                    move.makeMove(8);  // Set the move's from index
                    return true;       // Valid move found
                }
            }
        } else {
            // Move to center if possible
            for (int i = 0; i < 8; i++) {
                if (getBoardState()[i].isPresent() && getBoardState()[i].get() == aiStone) {
                    if (isEmptySpot(8)) {  // Center is empty
                        move.makeMove(i);  // Set the move's from index
                        return true;       // Valid move found
                    }
                }
            }

            // If center is occupied, find any valid move
            for (int i = 0; i < 8; i++) {
                if (getBoardState()[i].isPresent() && getBoardState()[i].get() == aiStone) {
                    List<Integer> adj = getAdjacentPositions(i);
                    for (int pos : adj) {
                        if (isEmptySpot(pos)) {
                            move.makeMove(i);
                            return true;
                        }
                    }
                }
            }
        }

        // Fallback to random move
        return determineRandomMove(move);
    }

    // Get current move count
    public int getMoveCount() {
        // This would need to be tracked during gameplay
        // For simplicity, we'll return 0 here - should be implemented properly
        return 0;
    }

    // Get remaining pieces count
    public int getRemainingPieces() {
        int count = 0;
        for (Optional<Stone> stone : locations) {
            if (stone.isPresent()) {
                count++;
            }
        }
        return count;
    }



    public Stone getCurrentMove() {
        return currentMove;
    }

    protected void switchTurn() {
        currentMove = (currentMove == Stone.BLACK) ? Stone.WHITE : Stone.BLACK;
    }


    public boolean isEmptySpot(int index) {
        return locations.get(index).isEmpty();
    }

    protected void setPiece(int index, Optional<Stone> stone) {
        locations.set(index, stone);
    }


    public void determineBlockWinningPositionMove(Move move) {
        // Similar to determineBlockEndMove but focuses on immediate winning positions
        Board.Stone aiStone = (humanStoneColor == Stone.BLACK) ? Stone.BLACK : Stone.WHITE;

        // Check if AI can win in next move
        if (canAIWinNext()) {
            for (int i = 0; i < locations.size(); i++) {
                if (getBoardState()[i].isPresent() && getBoardState()[i].get() == aiStone) {
                    List<Integer> adj = getAdjacentPositions(i);
                    for (int pos : adj) {
                        if (isEmptySpot(pos)) {
                            // Simulate move
                            setPiece(pos, Optional.of(aiStone));
                            setPiece(i, Optional.empty());
                            boolean wins = !hasValidMoves((aiStone == Stone.BLACK) ? Stone.WHITE : Stone.BLACK, -1);
                            // Undo move
                            setPiece(i, Optional.of(aiStone));
                            setPiece(pos, Optional.empty());

                            if (wins) {
                                move.makeMove(i);
                                return;
                            }
                        }
                    }
                }
            }
        }
        determineRandomMove(move);
    }


    public boolean determineRandomMove(Move move) {
        List<Integer> validMoves = new ArrayList<>();
        Board.Stone aiStone = (humanStoneColor == Stone.BLACK) ? Stone.BLACK : Stone.WHITE;

        for (int i = 0; i < locations.size(); i++) {
            if (getBoardState()[i].isPresent() && getBoardState()[i].get() == aiStone) {
                List<Integer> adj = getAdjacentPositions(i);
                for (int pos : adj) {
                    if (isEmptySpot(pos)) {
                        validMoves.add(i);
                        break;
                    }
                }
            }
        }

        if (!validMoves.isEmpty()) {
            int randomIndex = new Random().nextInt(validMoves.size());
            move.makeMove(validMoves.get(randomIndex));
            return true;
        }
        return false;
    }

    private Stone getOpponentStone(Stone stone) {
        return stone == Stone.BLACK ? Stone.WHITE : Stone.BLACK;
    }

    public boolean determineWinningPositionMove(Move move) {
        Board.Stone aiStone = (humanStoneColor == Stone.BLACK) ? Stone.BLACK : Stone.WHITE;
        boolean moveFound = false;

        // First check if AI can win immediately
        if (canAIWinNext()) {
            for (int i = 0; i < locations.size(); i++) {
                if (getBoardState()[i].isPresent() && getBoardState()[i].get() == aiStone) {
                    List<Integer> adj = getAdjacentPositions(i);
                    for (int pos : adj) {
                        if (isEmptySpot(pos)) {
                            // Simulate move
                            setPiece(pos, Optional.of(aiStone));
                            setPiece(i, Optional.empty());
                            boolean wins = !hasValidMoves(getOpponentStone(humanStoneColor));
                            // Undo move
                            setPiece(i, Optional.of(aiStone));
                            setPiece(pos, Optional.empty());

                            if (wins) {
                                move.makeMove(i); // Set the move index
                                return true;      // Winning move found
                            }
                        }
                    }
                }
            }
        }

        // If no immediate win, try to control center
        if (isEmptySpot(8)) {
            for (int i = 0; i < 8; i++) {
                if (getBoardState()[i].isPresent() && getBoardState()[i].get() == aiStone) {
                    move.makeMove(i); // Set the move index
                    return true;      // Center control move found
                }
            }
        }

        // Fallback to random move
        return determineRandomMove(move);
    }
}