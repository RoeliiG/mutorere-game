package be.kdg.integration2.mvpglobal.model;

public class GameSession {

    private ComputerPlayer computerPlayer;
    private HumanPlayer humanPlayer;
    private  Board board;
    private boolean isHumanPlayer;

    public GameSession (String humanPlayerName,ComputerPlayer.Difficulty difficulty) {
        this.board = new Board();
        this.humanPlayer = new HumanPlayer(humanPlayerName);
        this.computerPlayer = new ComputerPlayer(difficulty);
        this.isHumanPlayer = true; // Human starts first by deafult

    }

    public void play(){
        while(!board.isGameOver()){
            if (isHumanPlayer){
                //Human's turn
            } else{
                //Ai's turn
                Move aiMove= computerPlayer.getMove(board);
                if (aiMove != null){
                    aiMove.makeMove(aiMove.getIndex());
                }
                    setHumanTurn(true); //back to humans turn
            }
        }
        endGame();
    }

    private void endGame(){
        if (board.getCurrentMove()== Board.Stone.BLACK){
            humanPlayer.incrementWins();
        }else {
            humanPlayer.incrementLosses();
        }
    }

    public boolean isHumanPlayer() {
        return isHumanPlayer;
    }

    public void setHumanTurn(boolean isHumanTurn){
        this.isHumanPlayer = isHumanTurn;
    }

    public Board getBoard () {return board;}
}