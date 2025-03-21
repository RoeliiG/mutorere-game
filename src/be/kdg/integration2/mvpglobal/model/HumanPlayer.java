package be.kdg.integration2.mvpglobal.model;

public class HumanPlayer extends Player{

    private String username;
    private int wins;
    private int losses;

    public HumanPlayer(String username) {
        this.username = username;
        this.wins = 0;
        this.losses = 0;
    }



    public int getWins() {
        return wins;
    }

    public int getLosses() {
        return losses;
    }

    public void incrementWins() {
        wins++;
    }

    public void incrementLosses() {
        losses++;
    }

    @Override
    public String getplayerName() {
        return username;
    }
}
