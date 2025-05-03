package be.kdg.integration2.mvpglobal.model.rulebasedsystem.rules;

import be.kdg.integration2.mvpglobal.model.Board;
import be.kdg.integration2.mvpglobal.model.Move;
import be.kdg.integration2.mvpglobal.model.rulebasedsystem.facts.FactsHandler;
/**
 * Defines the contract for all rule implementations in the rule-based system.
 * Rules consist of a condition check and an action to fire when the condition is met.
 */
public interface Rule {
    /**
     * Checks if the rule's conditions are satisfied based on current facts.
     * @param facts Handler containing current game state facts
     * @return true if conditions are met, false otherwise
     */
    boolean checkCondition(FactsHandler facts);

    /**
     * Executes the rule's action when conditions are met.
     * @param facts Handler containing current game state facts
     * @param board Current game board state
     * @param move Move object to populate with the selected move
     * @return true if action was successfully executed, false otherwise
     */
    boolean fireAction(FactsHandler facts, Board board, Move move);

    /**
     * Gets the name/identifier of the rule.
     * @return Rule name as String
     */
    String getName();
}