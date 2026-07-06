package com.santorini.service;

import com.santorini.model.Worker;
import com.santorini.model.Game;
import com.santorini.model.Cell;
import com.santorini.model.Tower;
import com.santorini.model.Player;
import com.santorini.util.AdjacencyMap;
import com.santorini.util.GameConstants;
import com.santorini.exception.InvalidMoveException;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles build execution and validation logic.
 */
public class BuildService {
    
    private Game game;
    
    /**
     * Constructor for BuildService.
     * @param game the game instance to operate on
     */
    public BuildService(Game game) {
        this.game = game;
    }
    
    /**
     * Validates if a worker can build at the specified location.
     * @param worker the worker attempting to build
     * @param newX target x-coordinate for building
     * @param newY target y-coordinate for building
     * @return true if building is valid, false otherwise
     */
    public boolean isValidBuildDest(Worker worker, int newX, int newY) {
        try {
            // Precondition checks
            if (!validateBuildPreconditions(worker, newX, newY)) {
                return false;
            }
            
            // Postcondition checks
            return validateBuildPostconditions(worker, newX, newY);
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Executes a build action for the specified worker.
     * This method performs the actual building on the target cell.
     * @param worker the worker performing the build
     * @param newX target x-coordinate for building
     * @param newY target y-coordinate for building
     * @throws InvalidMoveException if the build is invalid
     */
    public void executeBuild(Worker worker, int newX, int newY) throws InvalidMoveException {
        if (!isValidBuildDest(worker, newX, newY)) {
            throw new InvalidMoveException("Invalid build destination");
        }
        
        Cell targetCell = game.getCell(newX, newY);
        if (targetCell == null) {
            throw new InvalidMoveException("Target cell does not exist");
        }
        
        // Get or create tower at target location
        Tower tower = targetCell.getTower();
        if (tower == null) {
            tower = new Tower();
            targetCell.setTower(tower);
        }

        
        // Build the next logical piece
        if (tower.canBuildBlock()) {
            tower.addBlock();
        } else if (tower.canBuildDome()) {
            tower.addDome();
        } else {
            throw new InvalidMoveException("Cannot build anything at this location. Also isValidBuildDest should have caught this.");
        }
    }
    
    /**
     * Validates all preconditions for a build.
     * @param worker the worker attempting to build
     * @param newX target x-coordinate
     * @param newY target y-coordinate
     * @return true if all preconditions are met
     */
    private boolean validateBuildPreconditions(Worker worker, int newX, int newY) {
        // Precondition 1: There exists a worker for the specific player
        if (worker == null) {
            return false;
        }
        
        // Precondition 2: The worker's adjacent cells are available to build on
        if (!isAdjacentToWorker(worker, newX, newY)) {
            return false;
        }
        
        // Precondition 3: The worker is currently at a valid cell
        Cell currentCell = game.getCell(worker.getX(), worker.getY());
        if (currentCell == null) {
            return false;
        }
        
        // Precondition 4: It is currently the worker's turn to build
        if (!isWorkersTurn(worker)) {
            return false;
        }
        
        // Precondition 5: The new cell the worker is building on is within distance of 1
        if (!isWithinDistanceOne(worker.getX(), worker.getY(), newX, newY)) {
            return false;
        }
        
        // Precondition 6: The target cell is not occupied by another worker
        Cell targetCell = game.getCell(newX, newY);
        if (targetCell != null && targetCell.getWorker() != null) {
            return false;
        }
        
        // Precondition 7: The target cell doesn't already have a dome
        if (targetCell != null && targetCell.getTower() != null && targetCell.getTower().hasDome()) {
            return false;
        }
        
        return true;
    }
    
    /**
     * Validates all postconditions for a build.
     * @param worker the worker attempting to build
     * @param newX target x-coordinate
     * @param newY target y-coordinate
     * @return true if all postconditions can be satisfied
     */
    private boolean validateBuildPostconditions(Worker worker, int newX, int newY) {
        // Postcondition 1: The build action can be successfully executed
        Cell targetCell = game.getCell(newX, newY);
        if (targetCell == null) {
            return false;
        }
        
        Tower tower = targetCell.getTower();
        if (tower == null) {
            // No existing tower, can build block
            return true;
        }
        
        // Check if the tower can accommodate the next build
        return tower.canBuildBlock() || tower.canBuildDome();
    }
    
    /**
     * Checks if the target position is adjacent to the worker.
     * @param worker the worker
     * @param newX target x-coordinate
     * @param newY target y-coordinate
     * @return true if adjacent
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
     * Checks if it's the worker's turn to build.
     * @param worker the worker
     * @return true if it's the worker's turn
     */
    private boolean isWorkersTurn(Worker worker) {
        // Check if game is in BUILD_PHASE
        if (game.getGamePhase() != Game.GamePhase.BUILD_PHASE) {
            return false;
        }
        
        // Check if it's the current player's turn
        Player currentPlayer = game.getCurrentPlayer();
        if (currentPlayer == null) {
            return false;
        }
        
        // Check if the worker belongs to the current player
        return currentPlayer.getWorkers().contains(worker);
    }
    
    /**
     * Checks if two positions are within distance 1 (adjacent).
     * @param x1 first x-coordinate
     * @param y1 first y-coordinate
     * @param x2 second x-coordinate
     * @param y2 second y-coordinate
     * @return true if within distance 1
     */
    private boolean isWithinDistanceOne(int x1, int y1, int x2, int y2) {
        int dx = Math.abs(x2 - x1);
        int dy = Math.abs(y2 - y1);
        return dx <= 1 && dy <= 1 && !(dx == 0 && dy == 0);
    }

    /**
     * Gets all valid build destinations for a worker.
     * @param worker the worker
     * @return list of valid build destinations as [x, y] pairs
     */
    public List<List<Integer>> getValidBuildDestinations(Worker worker) {
        List<List<Integer>> validBuilds = new ArrayList<>();
        
        if (worker == null) {
            throw new IllegalArgumentException("Worker cannot be null");
        }
        
        AdjacencyMap adjMap = game.getAdjMap();
        List<List<Integer>> adjacentPositions = adjMap.getAdjLocation(worker.getX(), worker.getY());
        
        for (List<Integer> position : adjacentPositions) {
            if (position.size() >= 2) {
                int newX = position.get(0);
                int newY = position.get(1);
                
                if (isValidBuildDest(worker, newX, newY)) {
                    List<Integer> build = new ArrayList<>();
                    build.add(newX);
                    build.add(newY);
                    validBuilds.add(build);
                }
            }
        }
        
        return validBuilds;
    }

    /**
     * Checks if a worker has any valid builds.
     * @param worker the worker
     * @return true if the worker has valid builds
     */
    public boolean hasValidBuilds(Worker worker) {
        return !getValidBuildDestinations(worker).isEmpty();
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
     * Checks if a cell has a dome.
     * @param x x-coordinate
     * @param y y-coordinate
     * @return true if the cell has a dome
     */
    public boolean hasDome(int x, int y) {
        Cell cell = game.getCell(x, y);
        return cell != null && cell.getTower() != null && cell.getTower().hasDome();
    }

    /**
     * Checks if a cell can have a block built on it.
     * @param x x-coordinate
     * @param y y-coordinate
     * @return true if a block can be built
     */
    public boolean canBuildBlock(int x, int y) {
        Cell cell = game.getCell(x, y);
        if (cell == null) {
            return false;
        }
        
        Tower tower = cell.getTower();
        if (tower == null) {
            return true; // No tower exists, can build first block
        }
        
        return tower.canBuildBlock();
    }

    /**
     * Checks if a cell can have a dome built on it.
     * @param x x-coordinate
     * @param y y-coordinate
     * @return true if a dome can be built
     */
    public boolean canBuildDome(int x, int y) {
        Cell cell = game.getCell(x, y);
        if (cell == null) {
            return false;
        }
        
        Tower tower = cell.getTower();
        if (tower == null) {
            return false; // No tower exists, cannot build dome
        }
        
        return tower.canBuildDome();
    }

    /**
     * Gets the tower at a specific position.
     * @param x x-coordinate
     * @param y y-coordinate
     * @return the tower at the position, or null if none
     */
    public Tower getTowerAt(int x, int y) {
        Cell cell = game.getCell(x, y);
        return cell != null ? cell.getTower() : null;
    }


    /**
     * Checks if coordinates are within board bounds.
     * @param x x-coordinate
     * @param y y-coordinate
     * @return true if within bounds
     */
    public boolean isWithinBoardBounds(int x, int y) {
        return x >= 0 && x < GameConstants.BOARD_SIZE && y >= 0 && y < GameConstants.BOARD_SIZE;
    }

    /**
     * Gets all adjacent positions to a given position.
     * @param x x-coordinate
     * @param y y-coordinate
     * @return list of adjacent positions as [x, y] pairs
     */
    public List<List<Integer>> getAdjacentPositions(int x, int y) {
        AdjacencyMap adjMap = game.getAdjMap();
        return adjMap.getAdjLocation(x, y);
    }

    /**
     * Counts the number of valid build destinations for a worker.
     * @param worker the worker
     * @return number of valid build destinations
     */
    public int countValidBuildDestinations(Worker worker) {
        return getValidBuildDestinations(worker).size();
    }

    /**
     * Checks if a specific build destination is valid for a worker.
     * @param worker the worker
     * @param x target x-coordinate
     * @param y target y-coordinate
     * @return true if the build destination is valid
     */
    public boolean isBuildDestinationValid(Worker worker, int x, int y) {
        return isValidBuildDest(worker, x, y);
    }
}
