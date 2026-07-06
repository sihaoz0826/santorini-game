package com.santorini.util;

import java.util.*;

/**
 * Handles movement adjacency logic and spatial calculations.
 * Stores a map where each (x,y) coordinate maps to a list of valid adjacent positions.
 * The board size is determined by GameConstants.BOARD_SIZE.
 */
public class AdjacencyMap {
    private Map<String, List<List<Integer>>> adjMap;
    
    /**
     * Constructor initializes the adjacency map.
     */
    public AdjacencyMap() {
        this.adjMap = new HashMap<>();
        initializeAdjMap();
    }
    
    /**
     * Initializes the adjacency map for all positions on the board.
     * Each position maps to a list of valid adjacent positions [x, y].
     */
    public void initializeAdjMap() {
        for (int x = 0; x < GameConstants.BOARD_SIZE; x++) {
            for (int y = 0; y < GameConstants.BOARD_SIZE; y++) {
                String key = x + "," + y;
                List<List<Integer>> adjacentPositions = getAdjacentPositions(x, y);
                adjMap.put(key, adjacentPositions);
            }
        }
    }
    
    /**
     * Gets all valid adjacent positions for a given coordinate.
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @return list of adjacent positions as [x, y] pairs
     */
    private List<List<Integer>> getAdjacentPositions(int x, int y) {
        List<List<Integer>> adjacentPositions = new ArrayList<>();
        
        // Check all 8 possible directions (including diagonals)
        int[] dx = {-1, -1, -1, 0, 0, 1, 1, 1};
        int[] dy = {-1, 0, 1, -1, 1, -1, 0, 1};
        
        for (int i = 0; i < 8; i++) {
            int newX = x + dx[i];
            int newY = y + dy[i];
            
            // Check if the new position is within board bounds
            if (isValidPosition(newX, newY)) {
                List<Integer> position = new ArrayList<>();
                position.add(newX);
                position.add(newY);
                adjacentPositions.add(position);
            }
        }
        
        return adjacentPositions;
    }
    
    /**
     * Checks if a position is within the board bounds.
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @return true if the position is valid, false otherwise
     */
    private boolean isValidPosition(int x, int y) {
        return x >= 0 && x < GameConstants.BOARD_SIZE && y >= 0 && y < GameConstants.BOARD_SIZE;
    }
    
    /**
     * Gets the adjacent positions for a given coordinate.
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @return list of adjacent positions as [x, y] pairs
     */
    public List<List<Integer>> getAdjLocation(int x, int y) {
        String key = x + "," + y;
        return adjMap.getOrDefault(key, new ArrayList<>());
    }
    
    /**
     * Gets the board size from GameConstants.
     * @return the board size
     */
    public int getBoardSize() {
        return GameConstants.BOARD_SIZE;
    }
    
    /**
     * Gets the total number of positions in the adjacency map.
     * @return the number of positions stored in the map
     */
    public int getTotalPositions() {
        return adjMap.size();
    }
}
