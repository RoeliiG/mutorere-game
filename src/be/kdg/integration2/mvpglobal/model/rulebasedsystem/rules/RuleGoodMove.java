package be.kdg.integration2.mvpglobal.model.rulebasedsystem.rules;

import be.kdg.integration2.mvpglobal.model.Board;
import be.kdg.integration2.mvpglobal.model.Move;
import be.kdg.integration2.mvpglobal.model.rulebasedsystem.facts.FactValues;
import be.kdg.integration2.mvpglobal.model.rulebasedsystem.facts.FactsHandler;
/**
 * Default strategy rule that triggers when no higher priority rules apply.
 * Attempts to make a strategically good move when no immediate wins/blocks are available.
 */
public class RuleGoodMove implements Rule {
    @Override
    public boolean checkCondition(FactsHandler facts) {
        // Only fire if no higher priority rules matched
        return !facts.hasFact(FactValues.WINNINGPOSITIONAI) &&
                !facts.hasFact(FactValues.WINNINGPOSITIONPLAYER) &&
                !facts.hasFact(FactValues.CENTER_OCCUPIED);
    }

    @Override
    public boolean fireAction(FactsHandler facts, Board board, Move move) {
        // First try to control center
        if (board.determineCenterControlMove(move)) {
            return true;
        }

        // Then try a good strategic move
        return board.determineGoodMove(move);
    }

    @Override
    public String getName() {
        return "GoodMove";
    }
}