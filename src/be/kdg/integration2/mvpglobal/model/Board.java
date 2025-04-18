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

    public void initializeGame() {
        locations = new ArrayList<>(List.of(
                Optional.of(Stone.WHITE), Optional.of(Stone.WHITE),
                Optional.of(Stone.WHITE), Optional.of(Stone.WHITE),
                Optional.of(Stone.BLACK), Optional.of(Stone.BLACK),
                Optional.of(Stone.BLACK), Optional.of(Stone.BLACK),
                Optional.empty()
        ));
    }

    public void initializeGameWithHumanAsWhite() {
        locations = new ArrayList<>(List.of(
                Optional.of(Stone.BLACK), Optional.of(Stone.BLACK), // AI pieces (positions 0-3)
                Optional.of(Stone.BLACK), Optional.of(Stone.BLACK),
                Optional.of(Stone.WHITE), Optional.of(Stone.WHITE), // Human pieces (positions 4-7)
                Optional.of(Stone.WHITE), Optional.of(Stone.WHITE),
                Optional.empty()  // Center position (8)
        ));
    }

    public void initializeForPlayer(boolean isHumanBlack) {
        if (isHumanBlack) {
            initializeGame(); // Human is BLACK, starts first
            currentMove = Stone.BLACK;
        } else {
            initializeGameWithHumanAsWhite();
            currentMove = Stone.BLACK; // AI (BLACK) starts first
        }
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