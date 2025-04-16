package be.kdg.integration2.mvpglobal.model;

public class GameSession {

    private ComputerPlayer computerPlayer;
    private HumanPlayer humanPlayer;
    private  Board board;
    private boolean isHumanPlayer;
    private Board.Stone humanStoneColor;

    public GameSession (String humanPlayerName,
                        ComputerPlayer.Difficulty difficulty,
                        boolean isHumanBlack) {
        this.board = new Board();
        this.humanPlayer = new HumanPlayer(humanPlayerName);
        this.computerPlayer = new ComputerPlayer(difficulty);
        this.humanStoneColor = isHumanBlack ? Board.Stone.BLACK : Board.Stone.WHITE;
        this.isHumanPlayer = isHumanBlack;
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
        boolean isHumanBlack = (board.getCurrentMove() == Board.Stone.BLACK && isHumanPlayer ||
                (board.getCurrentMove() == Board.Stone.WHITE && !isHumanPlayer));
        if (isHumanBlack){
            humanPlayer.incrementWins();
        }else {
            humanPlayer.incrementLosses();
        }
    }

    public boolean isHumanTurn() {
        return isHumanPlayer && (board.getCurrentMove() == humanStoneColor);
    }


    public void setHumanTurn(boolean isHumanTurn){
        this.isHumanPlayer = isHumanTurn;
    }

    public Board getBoard () {return board;}

    public Board.Stone getHumanStoneColor() {
        return humanStoneColor;
    }

    public boolean isHumanPlayer() {
        return isHumanPlayer;
    }

}