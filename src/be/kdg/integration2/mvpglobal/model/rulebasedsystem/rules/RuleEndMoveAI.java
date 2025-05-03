package be.kdg.integration2.mvpglobal.model.rulebasedsystem.rules;

import be.kdg.integration2.mvpglobal.model.Board;
import be.kdg.integration2.mvpglobal.model.Move;
import be.kdg.integration2.mvpglobal.model.rulebasedsystem.facts.FactValues;
import be.kdg.integration2.mvpglobal.model.rulebasedsystem.facts.FactsHandler;
/**
 * Rule that triggers when the AI can win in the next move.
 * Attempts to execute the winning move.
 */
public class RuleEndMoveAI implements Rule {
    @Override
    public boolean checkCondition(FactsHandler facts) {
        return facts.hasFact(FactValues.AI_CAN_WIN_NEXT) ||
                facts.hasFact(FactValues.WINNINGPOSITIONAI);
    }

    @Override
    public boolean fireAction(FactsHandler facts, Board board, Move move) {
        return board.determineWinningMove(move);
    }

    @Override
    public String getName() {
        return "EndMoveAI";
    }
}