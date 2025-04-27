package be.kdg.integration2.mvpglobal.model;

import be.kdg.integration2.mvpglobal.model.statistics.GameStatisticsDatabase;

public class MVPModel {

    private GameSession gameSession;
    private ComputerPlayer computerPlayer;
    private HumanPlayer humanPlayer;
    private GameStatisticsDatabase database;

    public MVPModel() {
        this.database = new GameStatisticsDatabase();
        this.humanPlayer = new HumanPlayer("Guest");
        this.computerPlayer = new ComputerPlayer(ComputerPlayer.Difficulty.MEDIUM,gameSession);
        // Default to human as black (true) for the initial game session
        this.gameSession = new GameSession(
                humanPlayer.getplayerName(),
                computerPlayer.getDifficulty(),
                true /// Default isHumanBlack value
        );
        GameStatisticsDatabase.createTables();
    }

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
