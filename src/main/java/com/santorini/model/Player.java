package com.santorini.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a player in the Santorini game.
 * Contains list of workers and player-specific data.
 */
public class Player {
    private Integer playerId;
    private String name;
    private List<Worker> workers;
    private boolean isActive;
    private boolean hasWon;
    private boolean hasLost;
    private boolean hasMoved;
    private boolean hasBuilt;
    
    /**
     * Constructor for a new player.
     * @param playerId unique identifier for this player
     * @param name name of the player
     */
    public Player(Integer playerId, String name) {
        this.playerId = playerId;
        this.name = name;
        this.workers = new ArrayList<>();
        this.isActive = false;
        this.hasWon = false;
        this.hasLost = false;
        this.hasMoved = false;
        this.hasBuilt = false;
    }
    
    /**
     * Checks if the player has completed their round (both moved and built).
     * @return true if the player has both moved and built, false otherwise
     */
    public boolean hasCompletedRound() {
        return hasMoved && hasBuilt;
    }
    
    /**
     * Resets the round flags for the next turn.
     */
    public void resetRoundFlags() {
        this.hasMoved = false;
        this.hasBuilt = false;
    }
    
    /**
     * Adds a worker to this player's collection.
     * @param worker the worker to add
     */
    public void addWorker(Worker worker) {
        if (worker != null && !workers.contains(worker)) {
            workers.add(worker);
        }
    }
    
    /**
     * Removes all workers from this player's collection.
     */
    public void clearWorkers() {
        workers.clear();
    }
    
    // Getter methods
    public Integer getPlayerId() {
        return playerId;
    }
    
    public String getName() {
        return name;
    }
    
    public List<Worker> getWorkers() {
        return new ArrayList<>(workers); // Return a copy to prevent external modification
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public boolean hasWon() {
        return hasWon;
    }
    
    public boolean hasLost() {
        return hasLost;
    }
    
    public boolean hasMoved() {
        return hasMoved;
    }
    
    public boolean hasBuilt() {
        return hasBuilt;
    }
    
    // Setter methods
    public void setActive(boolean active) {
        this.isActive = active;
    }
    
    public void setHasWon(boolean hasWon) {
        this.hasWon = hasWon;
    }
    
    public void setHasLost(boolean hasLost) {
        this.hasLost = hasLost;
    }
    
    public void setHasMoved(boolean hasMoved) {
        this.hasMoved = hasMoved;
    }
    
    public void setHasBuilt(boolean hasBuilt) {
        this.hasBuilt = hasBuilt;
    }
    
    // Standard object methods
    @Override
    public String toString() {
        return "Player{id=" + playerId + ", name='" + name + "', active=" + isActive + 
               ", won=" + hasWon + ", lost=" + hasLost + ", moved=" + hasMoved + 
               ", built=" + hasBuilt + ", workers=" + workers.size() + "}";
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Player player = (Player) obj;
        return java.util.Objects.equals(playerId, player.playerId);
    }
    
    @Override
    public int hashCode() {
        return java.util.Objects.hash(playerId);
    }
}
