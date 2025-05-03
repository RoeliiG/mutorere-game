package be.kdg.integration2.mvpglobal.model.rulebasedsystem.rules;

import be.kdg.integration2.mvpglobal.model.Board;
import be.kdg.integration2.mvpglobal.model.Move;
import be.kdg.integration2.mvpglobal.model.rulebasedsystem.facts.FactValues;
import be.kdg.integration2.mvpglobal.model.rulebasedsystem.facts.FactsHandler;
/**
 * Rule that triggers when the player can win in the next move.
 * Attempts to block the player's winning move.
 */
public class RuleBlockEndMovePlayer implements Rule {  // Changed from 'extends' to 'implements'

    @Override
    public boolean checkCondition(FactsHandler facts) {  // Changed from conditionRule
        return facts.hasFact(FactValues.PLAYER_CAN_WIN_NEXT) ||
                facts.hasFact(FactValues.WINNINGPOSITIONPLAYER);
    }

    @Override
    public boolean fireAction(FactsHandler facts, Board board, Move move) {  // Changed from actionRule
        return board.determineBlockingMove(move);
    }

    @Override
    public String getName() {  // Added missing method from interface
        return "BlockEndMovePlayer";
    }
}