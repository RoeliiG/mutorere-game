package be.kdg.integration2.mvpglobal.model.rulebasedsystem.rules;

import be.kdg.integration2.mvpglobal.model.Board;
import be.kdg.integration2.mvpglobal.model.Move;
import be.kdg.integration2.mvpglobal.model.rulebasedsystem.facts.FactsHandler;

import java.util.ArrayList;
import java.util.List;
/**
 * Manages the collection of game rules and their execution order.
 * Maintains rules in priority order and provides methods to check and fire them.
 */
public class RulesHandler {
    private final List<Rule> rules = new ArrayList<>();

    /**
     * Initializes the rule handler with all game rules in priority order.
     */
    public RulesHandler() {
        // Ordered by priority for Mu Torere
        rules.add(new RuleEndMoveAI());          // Rule 0: AI winning move
        rules.add(new RuleBlockEndMovePlayer()); // Rule 1: Block player win

        // Medium priority - strategic positions
        rules.add(new RuleWinningPositionAI());  // Rule 2: Control center
        rules.add(new RuleBlockWinningPositionPlayer()); // Rule 3: Block player

        // Lowest priority - default strategy
        rules.add(new RuleGoodMove());          // Rule 5: Default strategy
    }

    public boolean checkConditionRule(int index, FactsHandler facts) {
        return rules.get(index).checkCondition(facts);
    }

    public boolean fireActionRule(int index, FactsHandler facts, Board board, Move move) {
        return rules.get(index).fireAction(facts, board, move);
    }

    public String getRuleName(int index) {
        return rules.get(index).toString(); // or .toString(), depending on your Rule class
    }


    public int numberOfRules () {
        return rules.size();
    }
}

