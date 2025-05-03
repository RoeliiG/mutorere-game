package be.kdg.integration2.mvpglobal.model.rulebasedsystem.rules;

import be.kdg.integration2.mvpglobal.model.Board;
import be.kdg.integration2.mvpglobal.model.Move;
import be.kdg.integration2.mvpglobal.model.rulebasedsystem.facts.FactValues;
import be.kdg.integration2.mvpglobal.model.rulebasedsystem.facts.FactsHandler;
/**
 * Rule that triggers when the player is in a strong winning position.
 * Attempts to disrupt the player's advantageous position.
 */
public class RuleBlockWinningPositionPlayer implements Rule {
    @Override
    public boolean checkCondition(FactsHandler facts) {
        return facts.hasFact(FactValues.WINNINGPOSITIONPLAYER);
    }

    @Override
    public boolean fireAction(FactsHandler facts, Board board, Move move) {
        board.determineBlockWinningPositionMove(move);
        return true;
    }

    @Override
    public String getName() {
        return "BlockWinningPositionPlayer";
    }
}