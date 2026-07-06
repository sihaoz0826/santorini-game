package com.santorini.model;

/**
 * Represents a cell on the game board.
 * Contains tower information and worker references.
 */
public class Cell {
    private Integer x;
    private Integer y;
    private Worker worker;
    private Tower tower;
    
    /**
     * Constructor for a new cell.
     * @param x x-coordinate of the cell
     * @param y y-coordinate of the cell
     */
    public Cell(Integer x, Integer y) {
        this.x = x;
        this.y = y;
        this.worker = null;
        this.tower = null;
    }
    
    // Getter methods
    public Integer getX() {
        return x;
    }
    
    public Integer getY() {
        return y;
    }
    
    public Worker getWorker() {
        return worker;
    }
    
    public Tower getTower() {
        return tower;
    }
    
    // Setter methods
    public void setWorker(Worker worker) {
        this.worker = worker;
    }
    
    public void setTower(Tower tower) {
        this.tower = tower;
    }
}
