package com.santorini.model;

import java.util.ArrayList;
import java.util.List;
import com.santorini.util.AdjacencyMap;
import com.santorini.util.GameConstants;

/**
 * Main game model class that stores the overall game state.
 * Contains players, current player, winner, and game state data.
 */
public class Game {
    // Private attributes as shown in the UML diagram
    private Cell[][] board;
    private List<Player> players;
    private AdjacencyMap adjMap;
    private GamePhase gamePhase;
    private int curPlayerIdx;
    private int turnNum;
    private boolean isGameOver;
    private Player winner;
    
    /**
     * Enum representing the different phases of a game turn.
     */
    public enum GamePhase {
        SETUP_PHASE,
        MOVE_PHASE,
        BUILD_PHASE,
        GAME_OVER
    }
    
    /**
     * Constructor for a new game.
     * Initializes the game with default values and creates the board.
     */
    public Game() {
        this.board = new Cell[GameConstants.BOARD_SIZE][GameConstants.BOARD_SIZE];
        this.players = new ArrayList<>();
        this.adjMap = new AdjacencyMap();
        this.gamePhase = GamePhase.SETUP_PHASE;  // Start in setup phase
        this.curPlayerIdx = 0;
        this.turnNum = 1;
        this.isGameOver = false;
        this.winner = null;
        
        initializeBoard();
    }
    
    /**
     * Initializes the game board with empty cells.
     */
    public void initializeBoard() {
        for (int x = 0; x < GameConstants.BOARD_SIZE; x++) {
            for (int y = 0; y < GameConstants.BOARD_SIZE; y++) {
                board[x][y] = new Cell(x, y);
            }
        }
    }
    
    // Getter methods
    public Cell[][] getBoard() {
        return board;
    }
    
    public List<Player> getPlayers() {
        return new ArrayList<>(players); // Return a copy to prevent external modification
    }
    
    public AdjacencyMap getAdjMap() {
        return adjMap;
    }
    
    public GamePhase getGamePhase() {
        return gamePhase;
    }
    
    public int getCurPlayerIdx() {
        return curPlayerIdx;
    }
    
    public Player getCurrentPlayer() {
        if (players.isEmpty() || curPlayerIdx < 0 || curPlayerIdx >= players.size()) {
            return null;
        }
        return players.get(curPlayerIdx);
    }
    
    public int getTurnNum() {
        return turnNum;
    }
    
    public boolean isGameOver() {
        return isGameOver;
    }
    
    public Player getWinner() {
        return winner;
    }
    
    // Setter methods
    public void setPlayers(List<Player> players) {
        if (players != null) {
            this.players = new ArrayList<>(players);
        }
    }
    
    public void setAdjMap(AdjacencyMap adjMap) {
        this.adjMap = adjMap;
    }
    
    public void setGamePhase(GamePhase gamePhase) {
        this.gamePhase = gamePhase;
    }
    
    public void setCurPlayerIdx(int curPlayerIdx) {
        this.curPlayerIdx = curPlayerIdx;  // Remove the validation
    }
    
    /**
     * Checks if the game has the correct number of players.
     * @return true if the game has exactly NUM_PLAYERS players
     */
    public boolean hasCorrectNumberOfPlayers() {
        return players.size() == GameConstants.NUM_PLAYERS;
    }
    
    /**
     * Checks if all players have the correct number of workers.
     * @return true if all players have exactly WORKERS_PER_PLAYER workers
     */
    public boolean allPlayersHaveCorrectWorkers() {
        return players.stream().allMatch(player -> 
            player.getWorkers().size() == GameConstants.WORKERS_PER_PLAYER);
    }
    
    /**
     * Checks if the game is ready to start (has correct players and workers).
     * @return true if the game is properly configured
     */
    public boolean isReadyToStart() {
        return hasCorrectNumberOfPlayers() && allPlayersHaveCorrectWorkers();
    }
    
    public void setTurnNum(int turnNum) {
        this.turnNum = turnNum;
    }
    
    public void setGameOver(boolean gameOver) {
        this.isGameOver = gameOver;
    }
    
    public void setWinner(Player winner) {
        this.winner = winner;
    }
    
    /**
     * Gets a cell at the specified coordinates.
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @return the cell, or null if coordinates are invalid
     */
    public Cell getCell(int x, int y) {
        if (x >= 0 && x < GameConstants.BOARD_SIZE && y >= 0 && y < GameConstants.BOARD_SIZE) {
            return board[x][y];
        }
        return null;
    }
    
    /**
     * Returns a string representation of the game for debugging and logging.
     * @return string representation of the game
     */
    @Override
    public String toString() {
        return "Game{boardSize=" + GameConstants.BOARD_SIZE + 
               ", players=" + players.size() + "/" + GameConstants.NUM_PLAYERS +
               ", phase=" + gamePhase + ", currentPlayer=" + curPlayerIdx + 
               ", turn=" + turnNum + ", gameOver=" + isGameOver + 
               ", winner=" + (winner != null ? winner.getName() : "none") + 
               ", ready=" + isReadyToStart() + "}";
    }
}
