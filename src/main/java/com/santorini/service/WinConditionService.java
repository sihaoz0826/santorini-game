package com.santorini.service;

import com.santorini.model.Worker;
import com.santorini.model.Game;
import com.santorini.model.Player;
import com.santorini.model.Cell;
import com.santorini.util.AdjacencyMap;
import java.util.List;

/**
 * Handles win condition checking and game over logic.
 * Implements the two main winning criteria:
 * 1. If a worker moves to level 3, that player wins instantly
 * 2. If a player cannot move or build, they lose
 */
public class WinConditionService {
    
    private Game game;
    
    /**
     * Constructor for WinConditionService.
     * @param game the game instance to operate on
     */
    public WinConditionService(Game game) {
        this.game = game;
    }
    
    /**
     * Main method to check all win conditions.
     * Checks condition 1 (worker at level 3) then condition 2 (cannot move/build).
     * @return the winning player if a condition is met, null otherwise
     */
    public Player checkWinConditions() {
        Player currentPlayer = game.getCurrentPlayer();
        if (currentPlayer == null) {
            return null;
        }
        
        // Check if current player has workers - if not, no win condition can be met
        if (currentPlayer.getWorkers().isEmpty()) {
            return null;
        }
        
        // Check condition 1: Worker at level 3 (instant win)
        Player winner = checkCondition1_WorkerAtLevel3();
        if (winner != null) {
            return winner;
        }
        
        // Check condition 2: Player cannot move or build (loses)
        winner = checkCondition2_PlayerCannotMoveOrBuild();
        if (winner != null) {
            return winner;
        }
        
        return null; // No win condition met
    }
    
    /**
     * Condition 1: Check if any worker of current player is at level 3.
     * If true, current player wins instantly.
     * @return the winning player if condition 1 is met, null otherwise
     */
    private Player checkCondition1_WorkerAtLevel3() {
        Player currentPlayer = game.getCurrentPlayer();
        if (currentPlayer == null || currentPlayer.getWorkers().isEmpty()) {
            return null;
        }
        
        // Check if any worker is at level 3
        for (Worker worker : currentPlayer.getWorkers()) {
            if (isWorkerAtLevel3(worker)) {
                return currentPlayer; // Current player wins
            }
        }
        
        return null;
    }
    
    /**
     * Condition 2: Check if current player cannot move or build.
     * If true, the other player wins.
     * @return the winning player if condition 2 is met, null otherwise
     */
    private Player checkCondition2_PlayerCannotMoveOrBuild() {
        Player currentPlayer = game.getCurrentPlayer();
        if (currentPlayer == null || currentPlayer.getWorkers().isEmpty()) {
            return null;
        }
        
        // Check if player can complete their turn (both move and build)
        if (!canPlayerCompleteTurn(currentPlayer)) {
            // Current player loses, other player wins
            return getOtherPlayer(currentPlayer);
        }
        
        return null;
    }
    
    /**
     * Helper method: Check if a worker is at level 3.
     * @param worker the worker to check
     * @return true if worker is at level 3
     */
    private boolean isWorkerAtLevel3(Worker worker) {
        return worker != null && worker.getHeight() == 3;
    }
    
    /**
     * Helper method: Check if a player can complete their turn.
     * @param player the player to check
     * @return true if player can both move and build
     */
    private boolean canPlayerCompleteTurn(Player player) {
        if (player == null) {
            return false;
        }
        
        return canPlayerMove(player) && canPlayerBuild(player);
    }
    
    /**
     * Helper method: Check if a player can perform any valid move.
     * @param player the player to check
     * @return true if player has at least one valid move
     */
    private boolean canPlayerMove(Player player) {
        if (player == null) {
            return false;
        }
        
        for (Worker worker : player.getWorkers()) {
            if (hasValidMoves(worker)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Helper method: Check if a player can perform any valid build.
     * @param player the player to check
     * @return true if player has at least one valid build
     */
    private boolean canPlayerBuild(Player player) {
        if (player == null) {
            return false;
        }
        
        for (Worker worker : player.getWorkers()) {
            if (hasValidBuilds(worker)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Check if a worker has any valid moves (ignoring turn validation).
     * @param worker the worker to check
     * @return true if the worker has valid moves
     */
    private boolean hasValidMoves(Worker worker) {
        if (worker == null) {
            return false;
        }
        
        AdjacencyMap adjMap = game.getAdjMap();
        List<List<Integer>> adjacentPositions = adjMap.getAdjLocation(worker.getX(), worker.getY());
        
        for (List<Integer> position : adjacentPositions) {
            if (position.size() >= 2) {
                int newX = position.get(0);
                int newY = position.get(1);
                Cell targetCell = game.getCell(newX, newY);
                
                if (targetCell != null) {
                    // Check all possible heights for this position
                    for (int newH = 0; newH <= 3; newH++) {
                        if (isValidMoveDestination(worker, newX, newY, newH)) {
                            return true;
                        }
                    }
                }
            }
        }
        
        return false;
    }
    
    /**
     * Check if a worker has any valid builds (ignoring turn validation).
     * @param worker the worker to check
     * @return true if the worker has valid builds
     */
    private boolean hasValidBuilds(Worker worker) {
        if (worker == null) {
            return false;
        }
        
        AdjacencyMap adjMap = game.getAdjMap();
        List<List<Integer>> adjacentPositions = adjMap.getAdjLocation(worker.getX(), worker.getY());
        
        for (List<Integer> position : adjacentPositions) {
            if (position.size() >= 2) {
                int newX = position.get(0);
                int newY = position.get(1);
                Cell targetCell = game.getCell(newX, newY);
                
                if (targetCell != null) {
                    if (isValidBuildDestination(worker, newX, newY)) {
                        return true;
                    }
                }
            }
        }
        
        return false;
    }
    
    /**
     * Check if a move destination is valid (ignoring turn validation).
     * @param worker the worker
     * @param newX target x-coordinate
     * @param newY target y-coordinate
     * @param newH target height
     * @return true if the move is valid
     */
    private boolean isValidMoveDestination(Worker worker, int newX, int newY, int newH) {
        // Check if adjacent to worker
        if (!isAdjacentToWorker(worker, newX, newY)) {
            return false;
        }
        
        // Check if within distance 1
        if (!isWithinDistanceOne(worker.getX(), worker.getY(), newX, newY)) {
            return false;
        }
        
        // Check height change validity
        if (!isValidHeightChange(worker.getHeight(), newH)) {
            return false;
        }
        
        // Check if cell is occupied
        if (isCellOccupied(newX, newY)) {
            return false;
        }
        
        return true;
    }
    
    /**
     * Check if a build destination is valid (ignoring turn validation).
     * @param worker the worker
     * @param newX target x-coordinate
     * @param newY target y-coordinate
     * @return true if the build is valid
     */
    private boolean isValidBuildDestination(Worker worker, int newX, int newY) {
        // Check if adjacent to worker
        if (!isAdjacentToWorker(worker, newX, newY)) {
            return false;
        }
        
        // Check if within distance 1
        if (!isWithinDistanceOne(worker.getX(), worker.getY(), newX, newY)) {
            return false;
        }
        
        // Check if cell is occupied
        if (isCellOccupied(newX, newY)) {
            return false;
        }
        
        return true;
    }
    
    /**
     * Check if a position is adjacent to a worker.
     * @param worker the worker
     * @param x x-coordinate to check
     * @param y y-coordinate to check
     * @return true if the position is adjacent
     */
    private boolean isAdjacentToWorker(Worker worker, int x, int y) {
        int workerX = worker.getX();
        int workerY = worker.getY();
        
        // Check if the position is within 1 cell distance (including diagonals)
        return Math.abs(x - workerX) <= 1 && Math.abs(y - workerY) <= 1 && !(x == workerX && y == workerY);
    }
    
    /**
     * Check if two positions are within distance 1.
     * @param x1 first x-coordinate
     * @param y1 first y-coordinate
     * @param x2 second x-coordinate
     * @param y2 second y-coordinate
     * @return true if within distance 1
     */
    private boolean isWithinDistanceOne(int x1, int y1, int x2, int y2) {
        return Math.abs(x2 - x1) <= 1 && Math.abs(y2 - y1) <= 1;
    }
    
    /**
     * Check if a height change is valid.
     * @param currentHeight current height
     * @param newHeight new height
     * @return true if the height change is valid
     */
    private boolean isValidHeightChange(int currentHeight, int newHeight) {
        // Worker can move to same height or 1 level higher
        return newHeight >= currentHeight && newHeight <= currentHeight + 1;
    }
    
    /**
     * Check if a cell is occupied by a worker.
     * @param x x-coordinate
     * @param y y-coordinate
     * @return true if the cell is occupied
     */
    private boolean isCellOccupied(int x, int y) {
        Cell cell = game.getCell(x, y);
        return cell != null && cell.getWorker() != null;
    }
    
    /**
     * Helper method: Get the other player (not the current one).
     * @param currentPlayer the current player
     * @return the other player, or null if not found
     */
    private Player getOtherPlayer(Player currentPlayer) {
        List<Player> players = game.getPlayers();
        for (Player player : players) {
            if (!player.equals(currentPlayer)) {
                return player;
            }
        }
        return null;
    }
    
    
    public String getGameStatus() {
        if (game.isGameOver()) {
            Player winner = game.getWinner();
            if (winner != null) {
                return "Game Over - " + winner.getName() + " wins!";
            } else {
                return "Game Over - No winner";
            }
        }
        
        Player currentPlayer = game.getCurrentPlayer();
        if (currentPlayer == null) {
            return "Game in progress";
        }
        
        return "Current turn: " + currentPlayer.getName() + " (Phase: " + game.getGamePhase() + ")";
    }
}