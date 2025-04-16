package be.kdg.integration2.mvpglobal.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Board {
    public enum Stone { BLACK, WHITE }
    private Stone currentMove;
    private List<Optional<Stone>> locations;

    public Board() {
        initializeGame();
    }

    protected void initializeGame() {
        locations = new ArrayList<>(List.of(
                Optional.of(Stone.WHITE), Optional.of(Stone.WHITE),
                Optional.of(Stone.WHITE), Optional.of(Stone.WHITE),
                Optional.of(Stone.BLACK), Optional.of(Stone.BLACK),
                Optional.of(Stone.BLACK), Optional.of(Stone.BLACK),
                Optional.empty()
        ));
        currentMove = Stone.BLACK;
    }

    public void initializeGameWithHumanAsWhite() {
        locations = new ArrayList<>(List.of(
                Optional.of(Stone.WHITE), Optional.of(Stone.WHITE),
                Optional.of(Stone.WHITE), Optional.of(Stone.WHITE),
                Optional.of(Stone.BLACK), Optional.of(Stone.BLACK),
                Optional.of(Stone.BLACK), Optional.of(Stone.BLACK),
                Optional.empty()
        ));
        currentMove = Stone.BLACK; // Black always starts first
    }

    public boolean isGameOver() {
        BoardRules rules = new BoardRules(this);
        return rules.isGameOver();
    }

    public Optional<Stone>[] getBoardState() {
        return locations.toArray(new Optional[0]);
    }

    public Stone getCurrentMove() {
        return currentMove;
    }

    protected void switchTurn() {
        currentMove = (currentMove == Stone.BLACK) ? Stone.WHITE : Stone.BLACK;
    }


    public boolean isEmptySpot(int index) {
        return locations.get(index).isEmpty();
    }

    protected void setPiece(int index, Optional<Stone> stone) {
        locations.set(index, stone);
    }


    public boolean endMoveAIPossible() {
        return false;
    }
    public boolean endMovePlayerPossible() {
        return false;
    }
    public boolean otherFactPossible() { return false;}
    public boolean endWinningPositionAIPossible() {
        return false;
    }
    public boolean endWinningPositionPlayerPossible() {
        return false;
    }
    public void determineBlockEndMove (Move move) {
        // change attributes of move
    }
    public void determineBlockWinningPositionMove (Move move) {
        // change attributes of move
    }
    public void determineEndMove (Move move) {
        // change attributes of move
    }
    public void determineGoodMove (Move move) {
        // change attributes of move
    }
    public void determineRandomMove (Move move) {
        // change attributes of move
    }
    public void determineWinningPositionMove (Move move) {
        // change attributes of move
    }

}