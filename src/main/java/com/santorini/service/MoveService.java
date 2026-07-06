package com.santorini.service;

import com.santorini.model.Worker;
import com.santorini.model.Game;
import com.santorini.model.Cell;
import com.santorini.model.Player;
import com.santorini.util.GameConstants;
import com.santorini.util.AdjacencyMap;
import com.santorini.exception.InvalidMoveException;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles move execution and validation logic.
 */
public class MoveService {
    
    private Game game;
    
    /**
     * Constructor for MoveService.
     * @param game the game instance to operate on
     */
    public MoveService(Game game) {
        this.game = game;
    }
    
    /**
     * Validates if a worker can move to the specified destination.
     * @param worker the worker attempting to move
     * @param newX target x-coordinate
     * @param newY target y-coordinate
     * @param newH target height
     * @return true if the move is valid, false otherwise
     */
    public boolean isValidMoveDest(Worker worker, int newX, int newY, int newH) {
        try {
            // Precondition checks
            if (!validateMovePreconditions(worker, newX, newY, newH)) {
                return false;
            }
            
            // Postcondition checks
            return validateMovePostconditions(worker, newX, newY, newH);
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Executes a move for the specified worker.
     * This method updates the worker's position - validation should be done beforehand.
     * @param worker the worker to move
     * @param newX target x-coordinate
     * @param newY target y-coordinate
     * @param newH target height
     * @throws InvalidMoveException if the move is invalid
     */
    public void executeMove(Worker worker, int newX, int newY, int newH) throws InvalidMoveException {
        if (!isValidMoveDest(worker, newX, newY, newH)) {
            throw new InvalidMoveException("Invalid move: Worker cannot move to the specified destination");
        }
        
        // Get current and target cells
        Cell currentCell = game.getCell(worker.getX(), worker.getY());
        Cell targetCell = game.getCell(newX, newY);
        
        if (currentCell == null || targetCell == null) {
            throw new InvalidMoveException("Invalid move: Source or target cell is null");
        }
        
        // Update current cell (worker is leaving)
        currentCell.setWorker(null);
        
        // Update worker position
        worker.setPosition(newX, newY, newH);
        
        // Update target cell (worker is arriving)
        targetCell.setWorker(worker);
    }
    
    /**
     * Validates all preconditions for a move.
     * @param worker the worker attempting to move
     * @param newX target x-coordinate
     * @param newY target y-coordinate
     * @param newH target height
     * @return true if all preconditions are met
     */
    private boolean validateMovePreconditions(Worker worker, int newX, int newY, int newH) {
        // Precondition 1: There exists a worker for the specific player
        if (worker == null) {
            return false;
        }
        
        // Precondition 2: The worker's adjacent cells are available to move
        if (!isAdjacentToWorker(worker, newX, newY)) {
            return false;
        }
        
        // Precondition 3: The worker is currently at a valid cell
        Cell currentCell = game.getCell(worker.getX(), worker.getY());
        if (currentCell == null) {
            return false;
        }
        
        // Precondition 4: It is currently the worker's turn to move
        if (!isWorkersTurn(worker)) {
            return false;
        }
        
        // Precondition 5: The new cell the worker is moving to is within distance of 1
        if (!isWithinDistanceOne(worker.getX(), worker.getY(), newX, newY)) {
            return false;
        }
        
        // Precondition 6: The height of the worker's new location is 1 above the current height / greater or equal to 1
        if (!isValidHeightChange(worker.getHeight(), newH)) {
            return false;
        }
        
        // Precondition 7: The new cell the worker is moving to doesn't have any domes
        Cell targetCell = game.getCell(newX, newY);
        if (targetCell != null && targetCell.getTower() != null && targetCell.getTower().hasDome()) {
            return false;
        }

        // Precondition 8: The new cell the worker is moving to is not occupied by another worker
        if (targetCell != null && targetCell.getWorker() != null) {
            return false;
        }

        // Precondition 9: The target cell's actual tower height must match the requested height
        int actualCellHeight = (targetCell != null && targetCell.getTower() != null) 
            ? targetCell.getTower().getHeight() 
            : 0;
        if (actualCellHeight != newH) {
            return false;
        }

                
        return true;
    }
    
    /**
     * Validates all postconditions for a move.
     * @param worker the worker attempting to move
     * @param newX target x-coordinate
     * @param newY target y-coordinate
     * @param newH target height
     * @return true if all postconditions can be satisfied
     */
    private boolean validateMovePostconditions(Worker worker, int newX, int newY, int newH) {
        // Postcondition 1: The worker's cell became a different cell
        if (worker.getX() == newX && worker.getY() == newY) {
            return false;
        }
        
        // Postcondition 2: The worker's cell after the movement was in the previous cell's list of adjacent cells
        if (!isAdjacentToWorker(worker, newX, newY)) {
            return false;
        }
        
        // Postcondition 3: The worker's level was one level above the worker's previous level or below the worker's current level
        if (!isValidHeightChange(worker.getHeight(), newH)) {
            return false;
        }
        
        // Postcondition 4: The worker's level was not greater than 3 or less than 0
        if (newH < 0 || newH > 3) {
            return false;
        }
        
        // Postcondition 5: The worker is associated with a updated location, and a list of adjacency cells
        // This will be satisfied by the move execution
        
        // Postcondition 6: The worker's cell was still in the 5 by 5 grid
        if (!isWithinBoardBounds(newX, newY)) {
            return false;
        }   
        
        return true;
    }
    
    /**
     * Checks if the target position is adjacent to the worker's current position.
     * @param worker the worker
     * @param newX target x-coordinate
     * @param newY target y-coordinate
     * @return true if the position is adjacent
     */
    private boolean isAdjacentToWorker(Worker worker, int newX, int newY) {
        AdjacencyMap adjMap = game.getAdjMap();
        List<List<Integer>> adjacentPositions = adjMap.getAdjLocation(worker.getX(), worker.getY());
        
        for (List<Integer> position : adjacentPositions) {
            if (position.size() >= 2 && position.get(0) == newX && position.get(1) == newY) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Checks if it's the worker's turn to move.
     * @param worker the worker
     * @return true if it's the worker's turn
     */
    private boolean isWorkersTurn(Worker worker) {
        // Check if the game is in move phase
        if (game.getGamePhase() != Game.GamePhase.MOVE_PHASE) {
            return false;
        }
        
        // Check if it's the current player's turn
        Player currentPlayer = game.getCurrentPlayer();
        if (currentPlayer == null || currentPlayer.getPlayerId() != worker.getPlayerId()) {
            return false;
        }
        
        return true;
    }
    
    /**
     * Checks if the target position is within distance 1 of the worker's current position.
     * @param currentX current x-coordinate
     * @param currentY current y-coordinate
     * @param newX target x-coordinate
     * @param newY target y-coordinate
     * @return true if within distance 1
     */
    private boolean isWithinDistanceOne(int currentX, int currentY, int newX, int newY) {
        int deltaX = Math.abs(newX - currentX);
        int deltaY = Math.abs(newY - currentY);
        return deltaX <= 1 && deltaY <= 1 && (deltaX + deltaY) > 0;
    }
    
    /**
     * Checks if the height change is valid.
     * @param currentHeight current height
     * @param newHeight target height
     * @return true if the height change is valid
     */
    private boolean isValidHeightChange(int currentHeight, int newHeight) {
        // Can move up one level or down any number of levels (but not below ground)
        return newHeight >= 0 && newHeight <= currentHeight + 1;
    }
    
    /**
     * Checks if the coordinates are within board bounds.
     * @param x x-coordinate
     * @param y y-coordinate
     * @return true if within bounds
     */
    private boolean isWithinBoardBounds(int x, int y) {
        return x >= 0 && x < GameConstants.BOARD_SIZE && y >= 0 && y < GameConstants.BOARD_SIZE;
    }
    
    /**
     * Gets all valid move destinations for a worker.
     * @param worker the worker
     * @return list of valid move destinations as [x, y, height] triplets
     */
    public List<List<Integer>> getValidMoveDestinations(Worker worker) {
        List<List<Integer>> validMoves = new ArrayList<>();
        
        if (worker == null) {
            return validMoves;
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
                        if (isValidMoveDest(worker, newX, newY, newH)) {
                            List<Integer> move = new ArrayList<>();
                            move.add(newX);
                            move.add(newY);
                            move.add(newH);
                            validMoves.add(move);
                        }
                    }
                }
            }
        }
        
        return validMoves;
    }
    
    /**
     * Checks if a worker has any valid moves.
     * @param worker the worker
     * @return true if the worker has valid moves
     */
    public boolean hasValidMoves(Worker worker) {
        return !getValidMoveDestinations(worker).isEmpty();
    }
    
    /**
     * Gets the current height of a cell (including tower height).
     * @param x x-coordinate
     * @param y y-coordinate
     * @return the height of the cell
     */
    public int getCellHeight(int x, int y) {
        Cell cell = game.getCell(x, y);
        if (cell != null && cell.getTower() != null) {
            return cell.getTower().getHeight();
        }
        return 0;
    }
    
    /**
     * Checks if a cell is occupied by another worker.
     * @param x x-coordinate
     * @param y y-coordinate
     * @return true if the cell is occupied
     */
    public boolean isCellOccupied(int x, int y) {
        Cell cell = game.getCell(x, y);
        return cell != null && cell.getWorker() != null;
    }
    
    /**
     * Gets the worker at a specific position.
     * @param x x-coordinate
     * @param y y-coordinate
     * @return the worker at the position, or null if none
     */
    public Worker getWorkerAt(int x, int y) {
        Cell cell = game.getCell(x, y);
        return cell != null ? cell.getWorker() : null;
    }
    
    /**
     * Calculates the Manhattan distance between two positions.
     * @param x1 first x-coordinate
     * @param y1 first y-coordinate
     * @param x2 second x-coordinate
     * @param y2 second y-coordinate
     * @return the Manhattan distance
     */
    public int getManhattanDistance(int x1, int y1, int x2, int y2) {
        return Math.abs(x2 - x1) + Math.abs(y2 - y1);
    }
    
    /**
     * Checks if a move would result in a win condition (reaching height 3).
     * @param worker the worker
     * @param newX target x-coordinate
     * @param newY target y-coordinate
     * @param newH target height
     * @return true if the move would result in a win
     */
    public boolean wouldResultInWin(Worker worker, int newX, int newY, int newH) {
        return newH == 3;
    }
}
