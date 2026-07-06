package com.santorini.model;

/**
 * Represents a worker in the Santorini game.
 * Stores position coordinates and worker-specific behavior.
 */
public class Worker {
    private int workerId;
    private int playerId;
    private String name;
    private int x;
    private int y;
    private int height;
    private boolean isSelected;
    
    /**
     * Constructor for a new worker.
     * @param workerId unique identifier for this worker
     * @param playerId identifier of the player who owns this worker
     * @param name name of the worker
     * @param x initial x-coordinate
     * @param y initial y-coordinate
     * @param height initial height
     */
    public Worker(int workerId, int playerId, String name, int x, int y, int height) {
        this.workerId = workerId;
        this.playerId = playerId;
        this.name = name;
        this.x = x;
        this.y = y;
        this.height = height;
        this.isSelected = false;
    }
    
    
    // Getter methods
    public int getWorkerId() {
        return workerId;
    }
    
    public int getPlayerId() {
        return playerId;
    }
    
    public String getName() {
        return name;
    }
    
    public int getX() {
        return x;
    }
    
    public int getY() {
        return y;
    }
    
    public int getHeight() {
        return height;
    }
    
    public boolean isSelected() {
        return isSelected;
    }
    
    // Setter methods
    public void setSelected(boolean selected) {
        this.isSelected = selected;
    }
    
    public void setPosition(int x, int y, int height) {
        this.x = x;
        this.y = y;
        this.height = height;
    }
    
    /**
     * Returns a string representation of the worker for debugging and logging.
     * @return string representation of the worker
     */
    @Override
    public String toString() {
        return "Worker{id=" + workerId + ", playerId=" + playerId + ", name='" + name + 
               "', position=(" + x + "," + y + "," + height + "), selected=" + isSelected + "}";
    }
    
    /**
     * Compares this worker with another object to check if they are equal.
     * Two workers are equal if they have the same workerId.
     * @param obj the object to compare with
     * @return true if the workers are equal, false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Worker worker = (Worker) obj;
        return workerId == worker.workerId;
    }
    
    /**
     * Generates a hash code for this worker based on its workerId.
     * @return hash code for this worker
     */
    @Override
    public int hashCode() {
        return java.util.Objects.hash(workerId);
    }
}
