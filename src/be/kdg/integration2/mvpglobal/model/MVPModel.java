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
        this.computerPlayer = new ComputerPlayer(ComputerPlayer.Difficulty.MEDIUM);
        this.gameSession = new GameSession(humanPlayer.getplayerName(), computerPlayer.getDifficulty());
         // complete the code here
    }


    public void updatePlayerStats(boolean didHumanWin) {
        if (didHumanWin) {
            humanPlayer.incrementWins();
        } else {
            humanPlayer.incrementLosses();
        }
        saveGameStatistics(); // Save updated stats to the database
    }
    private void saveGameStatistics() {
        database.savePlayerStats(humanPlayer);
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

    public void startNewGame(String playerName, ComputerPlayer.Difficulty difficulty) {
        this.humanPlayer = new HumanPlayer(playerName);
        this.computerPlayer = new ComputerPlayer(difficulty);
        this.gameSession = new GameSession(playerName, difficulty);
    }

}
