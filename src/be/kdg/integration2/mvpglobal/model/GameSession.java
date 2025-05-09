package be.kdg.integration2.mvpglobal.model;


/**
 * Manages a single game session between a human player and computer opponent.
 * Handles turn management, game state, and player information.
 */
public class GameSession {

    private final ComputerPlayer computerPlayer;
    private final HumanPlayer humanPlayer;
    private final Board board;
    private MVPModel model;
    private boolean isHumanPlayer;
    private final Board.Stone humanStoneColor;
    private boolean isFirstMove = true;

    /**
     * Initializes a new game session with specified parameters.
     * @param humanPlayerName Name of the human player
     * @param difficulty Computer difficulty level
     * @param isHumanStoneBlack Whether human plays as black (goes first)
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

    /**
     * Main game loop that alternates between human and computer turns.
     */
    public void play() {
        while(!board.isGameOver()) {
            if (isHumanTurn()) {
                // Human's turn - handled by UI
            } else {
                // AI's turn
                Move aiMove = computerPlayer.getMove(board, isFirstMove);
                if (aiMove != null) {
                    // Use the stored index in the Move object
                    if (aiMove.makeMove()) {
                        setFirstMove(false);
                        // Notify UI of the move
                    }
                }
                setHumanTurn(true);
            }
        }
        endGame();
    }

    /**
     * Ends the current game and updates player statistics.
     */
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