package be.kdg.integration2.mvpglobal.model.rulebasedsystem.facts;

import be.kdg.integration2.mvpglobal.model.Board;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;


public class FactsHandler {

    private final List<FactValues> facts = new ArrayList<>();
    private boolean factsEvolved = false;
    public FactsHandler () {
    }
    public boolean hasFact(FactValues fact) {
        return facts.contains(fact);
    }
    public void addFact (FactValues fact) {
        facts.add (fact);
        factsEvolved = true;
    }
    public void determineFacts(Board board) {
        resetFacts();
        setFactsEvolved(false);

        // Winning conditions first
        if (board.canPlayerWinNext()) {
            addFact(FactValues.WINNINGPOSITIONPLAYER);
            System.out.println("Fact: PLAYER CAN WIN NEXT");
        }
        if (board.canAIWinNext()) {
            addFact(FactValues.WINNINGPOSITIONAI);
            System.out.println("Fact: AI CAN WIN NEXT");
        }

        // Then other game state facts
        if (board.isCenterOccupied()) {
            addFact(FactValues.CENTER_OCCUPIED);
        }
        if (board.isPlayerAdjacentToCenter()) {
            addFact(FactValues.PLAYER_ADJACENT_TO_CENTER);
        }
        if (board.isAIAdjacentToCenter()) {
            addFact(FactValues.AI_ADJACENT_TO_CENTER);
        }

        // Update early/late game detection
        int moveCount = board.getMoveCount();
        if (moveCount < 4) {  // Reduced from 3 to 4 for better early game coverage
            addFact(FactValues.EARLY_GAME);
        } else if (board.getRemainingPieces() <= 4) {
            addFact(FactValues.LATE_GAME);
        }
    }
    public void removeFact (FactValues fact) {
        facts.remove(fact);
        factsEvolved = true;
    }
    public boolean factsObserved () {
        return !facts.isEmpty();
    }
    public boolean factAvailable (FactValues fact) {
        return facts.contains(fact);
    }
    public void resetFacts () {
        for (Iterator<FactValues> it = facts.iterator(); it.hasNext();) {
            it.next();
            it.remove(); // safe way to remove during iteration
        }
        factsEvolved = true;
    }

    public boolean factsChanged () {
        return factsEvolved;
    }
    public void setFactsEvolved (Boolean newValue) {
        factsEvolved = newValue;
    }
}

