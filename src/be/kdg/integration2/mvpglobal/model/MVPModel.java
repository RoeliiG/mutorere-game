package be.kdg.integration2.mvpglobal.model;

import be.kdg.integration2.mvpglobal.model.statistics.GameStatisticsDatabase;
import be.kdg.integration2.mvpglobal.view.SoundManager;
import be.kdg.integration2.mvpglobal.view.UISettings;


/**
 * Main model class that coordinates between game sessions, players, and database.
 * Acts as the central point for game management and statistics tracking.
 */
public class MVPModel {

    private GameSession gameSession;
    private ComputerPlayer computerPlayer;
    private HumanPlayer humanPlayer;
    private final UISettings uiSettings = new UISettings();
    private final SoundManager soundManager = new SoundManager(uiSettings);

    public MVPModel() {
        this.humanPlayer = new HumanPlayer("Guest");
        this.computerPlayer = new ComputerPlayer(ComputerPlayer.Difficulty.MEDIUM,gameSession);
        // Default to human as black (true) for the initial game session
        this.gameSession = new GameSession(
                humanPlayer.getplayerName(),
                computerPlayer.getDifficulty(),
                true
        );
        GameStatisticsDatabase.createTables();
    }

    /**
     * Starts a new game with specified parameters.
     * @param playerName Name of human player
     * @param difficulty Computer difficulty level
     * @param isHumanBlack Whether human plays as black (goes first)
     */
    public void startNewGame(String playerName, ComputerPlayer.Difficulty difficulty, boolean isHumanBlack) {
        this.humanPlayer = new HumanPlayer(playerName);
        this.computerPlayer = new ComputerPlayer(difficulty, gameSession);
        this.gameSession = new GameSession(playerName, difficulty, isHumanBlack);
    }


    /**
     * Updates player statistics based on game outcome.
     * @param didHumanWin Whether the human player won
     */
    public void updatePlayerStats(boolean didHumanWin) {
        if (didHumanWin) {
            humanPlayer.incrementWins();
        } else {
            humanPlayer.incrementLosses();
        }
        saveGameStatistics(didHumanWin); // Save updated stats to the database
    }
    protected void saveGameStatistics(boolean didHumanWin) {
        if(!getHumanPlayer().getplayerName().equals("Guest"))
         GameStatisticsDatabase.endGame(didHumanWin);
    }

    public GameSession getGameSession() {
        return gameSession;
    }

    public ComputerPlayer getComputerPlayer() {
        return computerPlayer;
    }

    public HumanPlayer getHumanPlayer() {
        return humanPlayer;
    }

    public SoundManager getSoundManager() {
        return soundManager;
    }
}
