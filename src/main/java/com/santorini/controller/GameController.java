package com.santorini.controller;

import com.santorini.model.Game;
import com.santorini.model.Player;
import com.santorini.model.Worker;
import com.santorini.service.GameService;
import com.santorini.exception.GameOverException;
import com.santorini.exception.InvalidMoveException;
import java.util.List;

/**
 * Main game controller that orchestrates game flow and state management.
 * Acts as the main entry point for game operations and coordinates with GameService.
 */
public class GameController {
    
    private GameService gameService;
    private Game game;
    
    /**
     * Constructor for GameController.
     * @param game the game instance to operate on
     */
    public GameController(Game game) {
        this.game = game;
        this.gameService = new GameService(game);
    }
    
    /**
     * Starts a new game with the given players.
     * @param players list of players for the game
     * @throws IllegalArgumentException if invalid number of players
     */
    public void startGame(List<Player> players) {
        gameService.startGame(players);
    }
    
    /**
     * Places a worker on the board during setup phase.
     * @param player the player placing the worker
     * @param worker the worker to place
     * @param x x-coordinate for placement
     * @param y y-coordinate for placement
     * @throws InvalidMoveException if placement is invalid
     * @throws GameOverException if game is over
     */
    public void placeWorker(Player player, Worker worker, int x, int y) 
            throws InvalidMoveException, GameOverException {
        gameService.placeWorker(player, worker, x, y);
    }
    
    /**
     * Executes a move for the current player's worker.
     * @param worker the worker to move
     * @param newX target x-coordinate
     * @param newY target y-coordinate
     * @param newH target height
     * @throws InvalidMoveException if move is invalid
     * @throws GameOverException if game is over
     */
    public void executeMove(Worker worker, int newX, int newY, int newH) 
            throws InvalidMoveException, GameOverException {
        gameService.executeMove(worker, newX, newY, newH);
    }
    
    /**
     * Executes a build action for the current player's worker.
     * @param worker the worker performing the build
     * @param newX target x-coordinate for building
     * @param newY target y-coordinate for building
     * @throws InvalidMoveException if build is invalid
     * @throws GameOverException if game is over
     */
    public void executeBuild(Worker worker, int newX, int newY) 
            throws InvalidMoveException, GameOverException {
        gameService.executeBuild(worker, newX, newY);
    }
    
    /**
     * Ends the current player's turn.
     */
    public void endTurn() {
        gameService.endTurn();
    }
    
    /**
     * Gets the current game status as a string.
     * @return current game status
     */
    public String getGameStatus() {
        return gameService.getGameStatus();
    }
    
    /**
     * Gets the current player.
     * @return the current player
     */
    public Player getCurrentPlayer() {
        return gameService.getCurrentPlayer();
    }
    
    /**
     * Gets the game phase.
     * @return the current game phase
     */
    public Game.GamePhase getGamePhase() {
        return gameService.getGamePhase();
    }
    
    /**
     * Checks if the game is over.
     * @return true if game is over
     */
    public boolean isGameOver() {
        return gameService.isGameOver();
    }
    
    /**
     * Gets the winner of the game.
     * @return the winner, or null if game is not over
     */
    public Player getWinner() {
        return gameService.getWinner();
    }
    
    /**
     * Gets the current turn number.
     * @return the current turn number
     */
    public int getTurnNumber() {
        return gameService.getTurnNumber();
    }
    
    /**
     * Gets all valid move destinations for a worker.
     * @param worker the worker
     * @return list of valid move destinations
     */
    public List<List<Integer>> getValidMoves(Worker worker) {
        if (worker == null) {
            throw new IllegalArgumentException("Worker cannot be null");
        }
        return gameService.getValidMoves(worker);
    }
    
    /**
     * Gets all valid build destinations for a worker.
     * @param worker the worker
     * @return list of valid build destinations
     */
    public List<List<Integer>> getValidBuilds(Worker worker) {
        if (worker == null) {
            throw new IllegalArgumentException("Worker cannot be null");
        }
        return gameService.getValidBuilds(worker);
    }
    
    /**
     * Checks if a worker has any valid moves.
     * @param worker the worker
     * @return true if worker has valid moves
     */
    public boolean hasValidMoves(Worker worker) {
        if (worker == null) {
            throw new IllegalArgumentException("Worker cannot be null");
        }
        return gameService.hasValidMoves(worker);
    }
    
    /**
     * Checks if a worker has any valid builds.
     * @param worker the worker
     * @return true if worker has valid builds
     */
    public boolean hasValidBuilds(Worker worker) {
        if (worker == null) {
            throw new IllegalArgumentException("Worker cannot be null");
        }
        return gameService.hasValidBuilds(worker);
    }
    
    /**
     * Gets the game service for direct access if needed.
     * @return the game service
     */
    public GameService getGameService() {
        return gameService;
    }
    
    /**
     * Gets the game instance.
     * @return the game instance
     */
    public Game getGame() {
        return game;
    }
}