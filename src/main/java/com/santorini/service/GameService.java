package com.santorini.service;

import com.santorini.model.Game;
import com.santorini.model.Player;
import com.santorini.model.Worker;
import com.santorini.exception.GameOverException;
import com.santorini.exception.InvalidMoveException;
import com.santorini.util.GameConstants;
import java.util.List;

/**
 * Main game service that orchestrates game flow and coordinates between different services.
 * Handles turn management, game state transitions, and win condition checking.
 */
public class GameService {
    
    private Game game;
    private MoveService moveService;
    private BuildService buildService;
    private WinConditionService winConditionService;
    
    /**
     * Constructor for GameService.
     * @param game the game instance to operate on
     */
    public GameService(Game game) {
        this.game = game;
        this.moveService = new MoveService(game);
        this.buildService = new BuildService(game);
        this.winConditionService = new WinConditionService(game);
    }
    
    /**
     * Starts a new game with the given players.
     * @param players list of players for the game
     * @throws IllegalArgumentException if invalid number of players
     */
    public void startGame(List<Player> players) {
        if (players == null || players.size() != 2) {
            throw new IllegalArgumentException("Game requires exactly 2 players");
        }
        
        game.setPlayers(players);
        game.setGamePhase(Game.GamePhase.SETUP_PHASE);
        game.setCurPlayerIdx(0);
        game.setTurnNum(1);
        game.setGameOver(false);
        game.setWinner(null);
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
        
        if (game.isGameOver()) {
            throw new GameOverException("Cannot place worker: Game is over");
        }
        
        if (game.getGamePhase() != Game.GamePhase.SETUP_PHASE) {
            throw new InvalidMoveException("Workers can only be placed during setup phase");
        }
        
        if (!isValidWorkerPlacement(player, worker, x, y)) {
            throw new InvalidMoveException("Invalid worker placement");
        }
        
        // Place the worker
        worker.setPosition(x, y, 0);
        game.getCell(x, y).setWorker(worker);
        
        // Check if we should switch turns (if current player has placed all workers)
        if (shouldSwitchTurn(player)) {
            game.setCurPlayerIdx((game.getCurPlayerIdx() + 1) % game.getPlayers().size());
        }
        
        // Check if setup is complete
        if (isSetupComplete()) {
            game.setGamePhase(Game.GamePhase.MOVE_PHASE);
        }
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
        
        if (game.isGameOver()) {
            throw new GameOverException("Cannot move: Game is over");
        }
        
        if (game.getGamePhase() != Game.GamePhase.MOVE_PHASE) {
            throw new InvalidMoveException("Moves can only be made during move phase");
        }
        
        // Execute the move
        moveService.executeMove(worker, newX, newY, newH);
        
        // Check for win condition after move
        Player winner = winConditionService.checkWinConditions();
        if (winner != null) {
            endGame(winner);
            return;
        }
        
        // Transition to build phase
        game.setGamePhase(Game.GamePhase.BUILD_PHASE);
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
        
        if (game.isGameOver()) {
            throw new GameOverException("Cannot build: Game is over");
        }
        
        if (game.getGamePhase() != Game.GamePhase.BUILD_PHASE) {
            throw new InvalidMoveException("Builds can only be made during build phase");
        }
        
        // Execute the build
        buildService.executeBuild(worker, newX, newY);
        
        // Check for win condition after build
        Player winner = winConditionService.checkWinConditions();
        if (winner != null) {
            endGame(winner);
            return;
        }
        
        // End current player's turn
        endTurn();
    }
    
    /**
     * Ends the current player's turn and switches to the next player.
     */
    public void endTurn() {
        if (game.isGameOver()) {
            return;
        }
        
        // Switch to next player
        int nextPlayerIdx = (game.getCurPlayerIdx() + 1) % game.getPlayers().size();
        game.setCurPlayerIdx(nextPlayerIdx);
        
        // Increment turn number if we're back to player 1
        if (nextPlayerIdx == 0) {
            game.setTurnNum(game.getTurnNum() + 1);
        }
        
        // Start next player's move phase
        game.setGamePhase(Game.GamePhase.MOVE_PHASE);
    }
    
    /**
     * Ends the game with the specified winner.
     * @param winner the winning player
     */
    public void endGame(Player winner) {
        game.setGameOver(true);
        game.setWinner(winner);
        game.setGamePhase(Game.GamePhase.GAME_OVER);
    }
    
    /**
     * Gets the current game status as a string.
     * @return current game status
     */
    public String getGameStatus() {
        return winConditionService.getGameStatus();
    }
    
    /**
     * Gets the current player.
     * @return the current player
     */
    public Player getCurrentPlayer() {
        return game.getCurrentPlayer();
    }
    
    /**
     * Gets the game phase.
     * @return the current game phase
     */
    public Game.GamePhase getGamePhase() {
        return game.getGamePhase();
    }
    
    /**
     * Checks if the game is over.
     * @return true if game is over
     */
    public boolean isGameOver() {
        return game.isGameOver();
    }
    
    /**
     * Gets the winner of the game.
     * @return the winner, or null if game is not over
     */
    public Player getWinner() {
        return game.getWinner();
    }
    
    /**
     * Gets the current turn number.
     * @return the current turn number
     */
    public int getTurnNumber() {
        return game.getTurnNum();
    }
    
    /**
     * Validates if a worker placement is valid during setup.
     * @param player the player placing the worker
     * @param worker the worker to place
     * @param x x-coordinate
     * @param y y-coordinate
     * @return true if placement is valid
     */
    private boolean isValidWorkerPlacement(Player player, Worker worker, int x, int y) {
        // Check if player is null
        if (player == null) {
            return false;
        }
        
        // Check if it's the player's turn to place workers
        if (!player.equals(game.getCurrentPlayer())) {
            return false;
        }
        
        // Check if worker belongs to player
        if (!player.getWorkers().contains(worker)) {
            return false;
        }
        
        // Check if coordinates are within bounds
        if (x < 0 || x >= GameConstants.BOARD_SIZE || y < 0 || y >= GameConstants.BOARD_SIZE) {
            return false;
        }
        
        // Check if cell is already occupied
        if (game.getCell(x, y).getWorker() != null) {
            return false;
        }
        
        return true;
    }
    
    /**
     * Checks if the setup phase is complete.
     * @return true if all workers have been placed
     */
    private boolean isSetupComplete() {
        for (Player player : game.getPlayers()) {
            for (Worker worker : player.getWorkers()) {
                if (worker.getX() == -1 || worker.getY() == -1) {
                    return false; // Worker not placed yet
                }
            }
        }
        return true;
    }
    
    /**
     * Checks if the current player has placed all their workers and should switch turns.
     * @param player the player who just placed a worker
     * @return true if the player has placed all their workers
     */
    private boolean shouldSwitchTurn(Player player) {
        return player.getWorkers().stream().allMatch(worker -> worker.getX() != -1);
    }
    
    /**
     * Gets all valid move destinations for a worker.
     * @param worker the worker
     * @return list of valid move destinations
     */
    public List<List<Integer>> getValidMoves(Worker worker) {
        return moveService.getValidMoveDestinations(worker);
    }
    
    /**
     * Gets all valid build destinations for a worker.
     * @param worker the worker
     * @return list of valid build destinations
     */
    public List<List<Integer>> getValidBuilds(Worker worker) {
        return buildService.getValidBuildDestinations(worker);
    }
    
    /**
     * Checks if a worker has any valid moves.
     * @param worker the worker
     * @return true if worker has valid moves
     */
    public boolean hasValidMoves(Worker worker) {
        return moveService.hasValidMoves(worker);
    }
    
    /**
     * Checks if a worker has any valid builds.
     * @param worker the worker
     * @return true if worker has valid builds
     */
    public boolean hasValidBuilds(Worker worker) {
        return buildService.hasValidBuilds(worker);
    }
    
    /**
     * Gets the move service for direct access if needed.
     * @return the move service
     */
    public MoveService getMoveService() {
        return moveService;
    }
    
    /**
     * Gets the build service for direct access if needed.
     * @return the build service
     */
    public BuildService getBuildService() {
        return buildService;
    }
    
    /**
     * Gets the win condition service for direct access if needed.
     * @return the win condition service
     */
    public WinConditionService getWinConditionService() {
        return winConditionService;
    }
}