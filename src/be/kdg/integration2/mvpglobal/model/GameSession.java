package be.kdg.integration2.mvpglobal.model;

/**
 * Manages a complete game session between human and computer players.
 * Controls game flow, turn management, and win/loss tracking.
 */
public class GameSession {

    private ComputerPlayer computerPlayer;
    private HumanPlayer humanPlayer;
    private  Board board;
    private MVPModel model;

    private boolean isHumanPlayer;
    private Board.Stone humanStoneColor;
    private boolean isFirstMove = true;


    /**
     * Creates a new game session with specified parameters.
     * @param humanPlayerName name to display for human player
     * @param difficulty computer difficulty level
     * @param isHumanStoneBlack true if human plays as BLACK stones
     */
    public GameSession (String humanPlayerName,
                        ComputerPlayer.Difficulty difficulty,
                        boolean isHumanStoneBlack) {
        this.board = new Board();
        this.humanPlayer = new HumanPlayer(humanPlayerName);
        this.computerPlayer = new ComputerPlayer(difficulty,this);
        this.humanStoneColor = isHumanStoneBlack ? Board.Stone.BLACK : Board.Stone.WHITE;

        // Initialize board with correct starting player
        board.initializeForPlayer(isHumanStoneBlack);
    }

    public void play(){
        while(!board.isGameOver()){
            if (isHumanPlayer){
                //Human's turn

            } else{
                //Ai's turn
                Move aiMove= computerPlayer.getMove(board,isFirstMove);
                if (aiMove != null){
                    aiMove.makeMove(aiMove.getIndex());

                }
                   setHumanTurn(true); //back to humans turn
            }
        }
        endGame();
    }

    private void endGame(){
        boolean didHumanWin=(board.getCurrentMove() == Board.Stone.BLACK && model.getGameSession().isHumanPlayer()) ||
                (board.getCurrentMove() == Board.Stone.WHITE && !model.getGameSession().isHumanPlayer()) ;
        if (didHumanWin){
            humanPlayer.incrementWins();
        }else {
            humanPlayer.incrementLosses();
        }
    }

    public boolean isHumanTurn() {
        return board.getCurrentMove() == humanStoneColor;
    }


    public void setHumanTurn(boolean isHumanTurn){
        //this.isHumanPlayer = isHumanTurn;
    }

    public boolean isFirstMove() {
        return isFirstMove;
    }

    public void setFirstMove(boolean isFirstMove) {
        this.isFirstMove = isFirstMove;
    }

    public Board getBoard () {return board;}

    public Board.Stone getHumanStoneColor() {
        return humanStoneColor;
    }

    public boolean isHumanPlayer() {
        return isHumanPlayer;
    }

}