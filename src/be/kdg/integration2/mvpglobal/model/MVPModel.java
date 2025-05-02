package be.kdg.integration2.mvpglobal.model;

import be.kdg.integration2.mvpglobal.model.statistics.GameStatisticsDatabase;


/**
 * Main model class serving as the central point for game management.
 * Coordinates between players, game sessions, and statistics tracking.
 */
public class MVPModel {

    private GameSession gameSession;
    private ComputerPlayer computerPlayer;
    private HumanPlayer humanPlayer;
    private GameStatisticsDatabase database;


    /**
     * Constructs a new MVPModel with default settings.
     * Initializes database and creates default players.
     */
    public MVPModel() {
        try {
            this.database = new GameStatisticsDatabase();
            GameStatisticsDatabase.createTables();
        } catch (Exception e) {
            System.err.println("Database initialization failed - continuing without statistics");
        }
        this.humanPlayer = new HumanPlayer("Guest");
        this.computerPlayer = new ComputerPlayer(ComputerPlayer.Difficulty.MEDIUM, gameSession);
        this.gameSession = new GameSession(
                humanPlayer.getplayerName(),
                computerPlayer.getDifficulty(),
                true
        );
    }


    /**
     * Starts a new game session with specified parameters.
     * @param playerName human player's name
     * @param difficulty AI difficulty level
     * @param isHumanBlack true if human plays as BLACK
     */
    public void startNewGame(String playerName, ComputerPlayer.Difficulty difficulty, boolean isHumanBlack) {
        this.humanPlayer = new HumanPlayer(playerName);
        this.computerPlayer = new ComputerPlayer(difficulty, gameSession);
        this.gameSession = new GameSession(playerName, difficulty, isHumanBlack);
    }


    public void updatePlayerStats(boolean didHumanWin) {
        if (didHumanWin) {
            humanPlayer.incrementWins();
        } else {
            humanPlayer.incrementLosses();
        }
        saveGameStatistics(didHumanWin); // Save updated stats to the database
    }
    private void saveGameStatistics(boolean didHumanWin) {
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

    public GameStatisticsDatabase getDatabase() {
        return database;
    }



}
