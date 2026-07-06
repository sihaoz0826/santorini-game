package com.santorini.model;

/**
 * Represents a tower on the game board.
 * Handles building logic (blocks, domes).
 */
public class Tower {
    private int numBlocks;
    private boolean hasDome;
    private int height;
    
    /**
     * Constructor for a new tower.
     * Starts with 0 blocks and no dome.
     */
    public Tower() {
        this.numBlocks = 0;
        this.hasDome = false;
        this.height = 0;
    }
    
    /**
     * Adds a block to the tower.
     * Cannot add blocks if dome is present or if tower is at maximum height.
     */
    public void addBlock() {
        if (canBuildBlock()) {
            numBlocks++;
            updateHeight();
        }
    }
    
    /**
     * Adds a dome to the tower.
     * Cannot add dome if one already exists or if tower is at maximum height.
     */
    public void addDome() {
        if (canBuildDome()) {
            hasDome = true;
            updateHeight();
        }
    }
    
    /**
     * Removes a block from the tower.
     * Cannot remove blocks if none exist or if dome is present.
     * NOTE: This method is for debugging purposes only.
     */
    public void removeBlock() {
        if (numBlocks > 0 && !hasDome) {
            numBlocks--;
            updateHeight();
        }
    }
    
    /**
     * Removes the dome from the tower.
     * Cannot remove dome - once placed, dome represents a completed tower.
     * NOTE: This method is for debugging purposes only.
     */
    public void removeDome() {
        if (numBlocks == 3 && hasDome) {
            hasDome = false;
            updateHeight();
        }
    }
    
    /**
     * Updates the height field based on blocks and dome.
     */
    private void updateHeight() {
        this.height = numBlocks + (hasDome ? 1 : 0);
    }
    
    /**
     * Checks if a block can be built on this tower.
     * @return true if block can be added, false otherwise
     */
    public boolean canBuildBlock() {
        // Cannot build block if dome exists or if tower is at maximum height (3 blocks)
        return !hasDome && numBlocks < 3;
    }
    
    /**
     * Checks if a dome can be built on this tower.
     * @return true if dome can be added, false otherwise
     */
    public boolean canBuildDome() {
        // Can build dome only if no dome exists and tower has exactly 3 blocks
        return !hasDome && numBlocks == 3;
    }
    
    /**
     * Gets the number of blocks in the tower.
     * @return number of blocks
     */
    public int getNumBlocks() {
        return numBlocks;
    }
    
    /**
     * Checks if the tower has a dome.
     * @return true if dome exists, false otherwise
     */
    public boolean hasDome() {
        return hasDome;
    }
    
    /**
     * Gets the total height of the tower (blocks + dome).
     * @return total height
     */
    public int getHeight() {
        return height;
    }
    
    /**
     * Checks if the tower is at maximum height (3 blocks + dome).
     * @return true if tower is at maximum height, false otherwise
     */
    public boolean isAtMaxHeight() {
        return numBlocks == 3 && hasDome;
    }
    
    /**
     * Returns a string representation of the tower for debugging and logging.
     * Shows the number of blocks and whether it has a dome.
     * @return string representation of the tower
     */
    @Override
    public String toString() {
        return "Tower{blocks=" + numBlocks + ", hasDome=" + hasDome + ", height=" + height + "}";
    }
    
    /**
     * Compares this tower with another object to check if they are equal.
     * Two towers are equal if they have the same number of blocks and dome status.
     * @param obj the object to compare with
     * @return true if the towers are equal, false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Tower tower = (Tower) obj;
        return numBlocks == tower.numBlocks && hasDome == tower.hasDome;
    }
    
    /**
     * Generates a hash code for this tower based on its blocks and dome status.
     * Used by hash-based collections (HashMap, HashSet) for efficient storage and lookup.
     * Towers with the same properties will have the same hash code.
     * @return hash code for this tower
     */
    @Override
    public int hashCode() {
        return java.util.Objects.hash(numBlocks, hasDome);
    }
}
