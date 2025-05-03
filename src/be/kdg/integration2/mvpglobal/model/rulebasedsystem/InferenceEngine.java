package be.kdg.integration2.mvpglobal.model.rulebasedsystem;

import be.kdg.integration2.mvpglobal.model.Board;
import be.kdg.integration2.mvpglobal.model.Move;
import be.kdg.integration2.mvpglobal.model.rulebasedsystem.facts.FactValues;
import be.kdg.integration2.mvpglobal.model.rulebasedsystem.facts.FactsHandler;
import be.kdg.integration2.mvpglobal.model.rulebasedsystem.rules.RulesHandler;

/**
 * Implements a rule-based system for AI decision making.
 * Uses facts about the current game state and applies rules to determine optimal moves.
 */
public class InferenceEngine {
    private final FactsHandler currentFacts;
    private final RulesHandler currentRules;
    private final boolean ruleFired;

    public InferenceEngine() {
        currentFacts = new FactsHandler();
        currentRules = new RulesHandler();
        ruleFired = false;
    }

    /**
     * Analyzes the current board state and determines relevant facts.
     * @param board The current game board to analyze
     */
    public void determineFacts(Board board) {
        currentFacts.resetFacts();
        currentFacts.setFactsEvolved(false);

        System.out.println("\n=== Determining Facts ===");

        // Mu Torere specific facts
        if (board.canPlayerWinNext()) {
            System.out.println("Fact: PLAYER_CAN_WIN_NEXT");
            currentFacts.addFact(FactValues.PLAYER_CAN_WIN_NEXT);
            currentFacts.addFact(FactValues.WINNINGPOSITIONPLAYER);
        }
        if (board.canAIWinNext()) {
            System.out.println("Fact: AI_CAN_WIN_NEXT");
            currentFacts.addFact(FactValues.AI_CAN_WIN_NEXT);
            currentFacts.addFact(FactValues.WINNINGPOSITIONAI);
        }
        if (board.isCenterOccupied()) {
            System.out.println("Fact: CENTER_OCCUPIED");
            currentFacts.addFact(FactValues.CENTER_OCCUPIED);
        }
        if (board.isPlayerAdjacentToCenter()) {
            System.out.println("Fact: PLAYER_ADJACENT_TO_CENTER");
            currentFacts.addFact(FactValues.PLAYER_ADJACENT_TO_CENTER);
        }
        if (board.isAIAdjacentToCenter()) {
            System.out.println("Fact: AI_ADJACENT_TO_CENTER");
            currentFacts.addFact(FactValues.AI_ADJACENT_TO_CENTER);
        }
        if (board.getMoveCount() < 3) {
            System.out.println("Fact: EARLY_GAME");
            currentFacts.addFact(FactValues.EARLY_GAME);
        }
        if (board.getRemainingPieces() <= 4) {
            System.out.println("Fact: LATE_GAME");
            currentFacts.addFact(FactValues.LATE_GAME);
        }

        System.out.println("=== Facts Determined ===");
    }

    /**
     * Applies rules in priority order to determine the best move.
     * @param board The current game board
     * @param move The Move object to populate with the selected move
     */
    public void applyRules(Board board, Move move) {
        System.out.println("\n=== Applying Rules ===");

        // 1. Check for immediate AI win
        if (board.canAIWinNext()) {
            System.out.println("AI can win next - attempting winning move");
            if (board.determineWinningMove(move)) {
                System.out.println("Executed winning move");
                return;
            }
        }

        // 2. Check for player win to block
        if (board.canPlayerWinNext()) {
            System.out.println("Player can win next - attempting blocking move");
            if (board.determineBlockingMove(move)) {
                System.out.println("Executed blocking move");
                return;
            }
        }

        // 3. Apply rules in priority order
        for (int i = 0; i < currentRules.numberOfRules(); i++) {
            System.out.println("Checking rule " + i + " - " + currentRules.getRuleName(i));
            if (currentRules.checkConditionRule(i, currentFacts)) {
                System.out.println("Condition matched for rule " + i);
                if (currentRules.fireActionRule(i, currentFacts, board, move)) {
                    System.out.println("Fired rule: " + currentRules.getRuleName(i));
                    return;
                }
            }
        }

        // 4. Final fallback
        System.out.println("No rules fired - using advanced fallback strategy");
        if (!board.determineStrategicFallback(move)) {
            System.out.println("Falling back to random move");
            board.determineRandomMove(move);
        }
    }
}