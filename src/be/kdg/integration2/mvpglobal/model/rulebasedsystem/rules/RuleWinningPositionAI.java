package be.kdg.integration2.mvpglobal.model.rulebasedsystem.rules;

import be.kdg.integration2.mvpglobal.model.Board;
import be.kdg.integration2.mvpglobal.model.Move;
import be.kdg.integration2.mvpglobal.model.rulebasedsystem.facts.FactValues;
import be.kdg.integration2.mvpglobal.model.rulebasedsystem.facts.FactsHandler;
/**
 * Rule that attempts to create a winning position for the AI,
 * either by controlling the center or establishing strategic advantage.
 */
public class RuleWinningPositionAI implements Rule {
    @Override
    public boolean checkCondition(FactsHandler facts) {
        // Only fire if center is unoccupied or we're in early game
        return (!facts.hasFact(FactValues.CENTER_OCCUPIED) &&
                !facts.hasFact(FactValues.WINNINGPOSITIONPLAYER)) ||
                facts.hasFact(FactValues.EARLY_GAME);
    }

    @Override
    public boolean fireAction(FactsHandler facts, Board board, Move move) {
        // First try to occupy center
        if (!facts.hasFact(FactValues.CENTER_OCCUPIED)) {
            if (board.determineCenterControlMove(move)) {
                facts.addFact(FactValues.CENTER_OCCUPIED);
                return true;
            }
        }
        // Then try to create a winning position
        return board.determineWinningPositionMove(move);
    }

    @Override
    public String getName() {
        return "WinningPositionAI";
    }
}