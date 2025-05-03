package be.kdg.integration2.mvpglobal.model.rulebasedsystem.facts;

public enum FactValues {
    PLAYER_CAN_WIN_NEXT,      // Player can win in their next move
    AI_CAN_WIN_NEXT,          // AI can win in its next move
    PLAYER_ADJACENT_TO_CENTER, // Player piece is adjacent to center
    AI_ADJACENT_TO_CENTER,    // AI piece is adjacent to center
    CENTER_OCCUPIED,          // The putahi (center) is occupied
    EARLY_GAME,               // First few moves of the game
    LATE_GAME,                // Few pieces remaining
    // Keep existing facts for compatibility
    ENDMOVEPLAYER, ENDMOVEAI, WINNINGPOSITIONPLAYER, WINNINGPOSITIONAI, OTHERFACT
}

