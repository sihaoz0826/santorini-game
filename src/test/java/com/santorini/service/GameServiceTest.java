package com.santorini.service;

import com.santorini.model.Game;
import com.santorini.model.Player;
import com.santorini.model.Worker;
import com.santorini.exception.GameOverException;
import com.santorini.exception.InvalidMoveException;

import org.junit.Before;
import org.junit.Test;
import org.junit.Assert;

import java.util.List;
import java.util.ArrayList;

/**
 * Unit tests for GameService class.
 */
public class GameServiceTest {
    
    private Game game;
    private GameService gameService;
    private Player player1;
    private Player player2;
    private Worker worker1;
    private Worker worker2;
    private Worker worker3;
    private Worker worker4;
    
    @Before
    public void setUp() {
        game = new Game();
        gameService = new GameService(game);
        
        // Create players
        player1 = new Player(1, "Player1");
        player2 = new Player(2, "Player2");
        
        // Create workers
        worker1 = new Worker(1, 1, "Worker1", -1, -1, 0);
        worker2 = new Worker(2, 1, "Worker2", -1, -1, 0);
        worker3 = new Worker(3, 2, "Worker3", -1, -1, 0);
        worker4 = new Worker(4, 2, "Worker4", -1, -1, 0);
        
        // Add workers to players
        player1.addWorker(worker1);
        player1.addWorker(worker2);
        player2.addWorker(worker3);
        player2.addWorker(worker4);
    }
    
    @Test
    public void testConstructor() {
        Assert.assertNotNull("GameService should be created", gameService);
        Assert.assertNotNull("MoveService should be initialized", gameService.getMoveService());
        Assert.assertNotNull("BuildService should be initialized", gameService.getBuildService());
        Assert.assertNotNull("WinConditionService should be initialized", gameService.getWinConditionService());
    }
    
    @Test
    public void testStartGame_ValidPlayers() {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        
        gameService.startGame(players);
        
        Assert.assertEquals("Game should have 2 players", 2, game.getPlayers().size());
        Assert.assertEquals("Game phase should be SETUP_PHASE", Game.GamePhase.SETUP_PHASE, game.getGamePhase());
        Assert.assertEquals("Current player index should be 0", 0, game.getCurPlayerIdx());
        Assert.assertEquals("Turn number should be 1", 1, game.getTurnNum());
        Assert.assertFalse("Game should not be over", game.isGameOver());
        Assert.assertNull("Winner should be null", game.getWinner());
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testStartGame_NullPlayers() {
        gameService.startGame(null);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testStartGame_TooFewPlayers() {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        gameService.startGame(players);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testStartGame_TooManyPlayers() {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        players.add(new Player(3, "Player3"));
        gameService.startGame(players);
    }
    
    @Test
    public void testPlaceWorker_ValidPlacement() throws InvalidMoveException, GameOverException {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        gameService.startGame(players);
        
        gameService.placeWorker(player1, worker1, 0, 0);
        
        Assert.assertEquals("Worker should be placed at (0,0)", 0, worker1.getX());
        Assert.assertEquals("Worker should be placed at (0,0)", 0, worker1.getY());
        Assert.assertEquals("Worker height should be 0", 0, worker1.getHeight());
        Assert.assertEquals("Cell should contain the worker", worker1, game.getCell(0, 0).getWorker());
    }
    
    @Test(expected = GameOverException.class)
    public void testPlaceWorker_GameOver() throws InvalidMoveException, GameOverException {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        gameService.startGame(players);
        
        game.setGameOver(true);
        gameService.placeWorker(player1, worker1, 0, 0);
    }
    
    @Test(expected = InvalidMoveException.class)
    public void testPlaceWorker_WrongPhase() throws InvalidMoveException, GameOverException {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        gameService.startGame(players);
        
        game.setGamePhase(Game.GamePhase.MOVE_PHASE);
        gameService.placeWorker(player1, worker1, 0, 0);
    }
    
    @Test(expected = InvalidMoveException.class)
    public void testPlaceWorker_WrongPlayer() throws InvalidMoveException, GameOverException {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        gameService.startGame(players);
        
        gameService.placeWorker(player2, worker1, 0, 0);
    }
    
    @Test(expected = InvalidMoveException.class)
    public void testPlaceWorker_WorkerNotOwned() throws InvalidMoveException, GameOverException {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        gameService.startGame(players);
        
        Worker otherWorker = new Worker(99, 99, "OtherWorker", -1, -1, 0);
        gameService.placeWorker(player1, otherWorker, 0, 0);
    }
    
    @Test(expected = InvalidMoveException.class)
    public void testPlaceWorker_OutOfBounds() throws InvalidMoveException, GameOverException {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        gameService.startGame(players);
        
        gameService.placeWorker(player1, worker1, -1, 0);
    }
    
    @Test(expected = InvalidMoveException.class)
    public void testPlaceWorker_CellOccupied() throws InvalidMoveException, GameOverException {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        gameService.startGame(players);
        
        // Place first worker
        gameService.placeWorker(player1, worker1, 0, 0);
        
        // Try to place second worker in same cell
        gameService.placeWorker(player1, worker2, 0, 0);
    }
    
    @Test
    public void testPlaceWorker_SetupComplete() throws InvalidMoveException, GameOverException {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        gameService.startGame(players);
        
        // Place all workers
        gameService.placeWorker(player1, worker1, 0, 0);
        gameService.placeWorker(player1, worker2, 1, 1);
        gameService.placeWorker(player2, worker3, 2, 2);
        gameService.placeWorker(player2, worker4, 3, 3);
        
        Assert.assertEquals("Game phase should transition to MOVE_PHASE", 
                          Game.GamePhase.MOVE_PHASE, game.getGamePhase());
    }
    
    @Test
    public void testExecuteMove_ValidMove() throws InvalidMoveException, GameOverException {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        gameService.startGame(players);
        
        // Complete setup
        gameService.placeWorker(player1, worker1, 0, 0);
        gameService.placeWorker(player1, worker2, 1, 1);
        gameService.placeWorker(player2, worker3, 2, 2);
        gameService.placeWorker(player2, worker4, 3, 3);
        
        // Execute move
        gameService.executeMove(worker1, 1, 0, 0);
        
        Assert.assertEquals("Worker should be at new position", 1, worker1.getX());
        Assert.assertEquals("Worker should be at new position", 0, worker1.getY());
        Assert.assertEquals("Game phase should be BUILD_PHASE", 
                          Game.GamePhase.BUILD_PHASE, game.getGamePhase());
    }
    
    @Test(expected = GameOverException.class)
    public void testExecuteMove_GameOver() throws InvalidMoveException, GameOverException {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        gameService.startGame(players);
        
        game.setGameOver(true);
        gameService.executeMove(worker1, 1, 0, 0);
    }
    
    @Test(expected = InvalidMoveException.class)
    public void testExecuteMove_WrongPhase() throws InvalidMoveException, GameOverException {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        gameService.startGame(players);
        
        game.setGamePhase(Game.GamePhase.SETUP_PHASE);
        gameService.executeMove(worker1, 1, 0, 0);
    }
    
    @Test
    public void testExecuteBuild_ValidBuild() throws InvalidMoveException, GameOverException {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        gameService.startGame(players);
        
        // Complete setup with better positioning
        gameService.placeWorker(player1, worker1, 0, 0);
        gameService.placeWorker(player1, worker2, 2, 2);
        gameService.placeWorker(player2, worker3, 4, 4);
        gameService.placeWorker(player2, worker4, 1, 3);
        
        // Move to build phase and ensure it's player1's turn
        game.setGamePhase(Game.GamePhase.BUILD_PHASE);
        game.setCurPlayerIdx(0); // Ensure it's player1's turn
        
        // Execute build at an unoccupied adjacent position
        gameService.executeBuild(worker1, 0, 1);
        
        Assert.assertEquals("Game phase should be MOVE_PHASE for next player", 
                          Game.GamePhase.MOVE_PHASE, game.getGamePhase());
        Assert.assertEquals("Current player should switch", 1, game.getCurPlayerIdx());
    }
    
    @Test(expected = GameOverException.class)
    public void testExecuteBuild_GameOver() throws InvalidMoveException, GameOverException {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        gameService.startGame(players);
        
        game.setGameOver(true);
        gameService.executeBuild(worker1, 1, 1);
    }
    
    @Test(expected = InvalidMoveException.class)
    public void testExecuteBuild_WrongPhase() throws InvalidMoveException, GameOverException {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        gameService.startGame(players);
        
        game.setGamePhase(Game.GamePhase.MOVE_PHASE);
        gameService.executeBuild(worker1, 1, 1);
    }
    
    @Test
    public void testEndTurn() {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        gameService.startGame(players);
        
        Assert.assertEquals("Initial player should be 0", 0, game.getCurPlayerIdx());
        
        gameService.endTurn();
        
        Assert.assertEquals("Should switch to player 1", 1, game.getCurPlayerIdx());
        Assert.assertEquals("Game phase should be MOVE_PHASE", 
                          Game.GamePhase.MOVE_PHASE, game.getGamePhase());
    }
    
    @Test
    public void testEndTurn_TurnIncrement() {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        gameService.startGame(players);
        
        Assert.assertEquals("Initial turn should be 1", 1, game.getTurnNum());
        
        // End turn for player 1
        gameService.endTurn();
        Assert.assertEquals("Turn should still be 1", 1, game.getTurnNum());
        
        // End turn for player 2 (back to player 1)
        gameService.endTurn();
        Assert.assertEquals("Turn should increment to 2", 2, game.getTurnNum());
        Assert.assertEquals("Should be back to player 1", 0, game.getCurPlayerIdx());
    }
    
    @Test
    public void testEndTurn_GameOver() {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        gameService.startGame(players);
        
        game.setGameOver(true);
        gameService.endTurn();
        
        // Should not change anything when game is over
        Assert.assertTrue("Game should still be over", game.isGameOver());
    }
    
    @Test
    public void testEndGame() {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        gameService.startGame(players);
        
        gameService.endGame(player1);
        
        Assert.assertTrue("Game should be over", game.isGameOver());
        Assert.assertEquals("Winner should be player1", player1, game.getWinner());
        Assert.assertEquals("Game phase should be GAME_OVER", 
                          Game.GamePhase.GAME_OVER, game.getGamePhase());
    }
    
    @Test
    public void testGetGameStatus() {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        gameService.startGame(players);
        
        String status = gameService.getGameStatus();
        Assert.assertNotNull("Game status should not be null", status);
        Assert.assertFalse("Game status should not be empty", status.isEmpty());
    }
    
    @Test
    public void testGetCurrentPlayer() {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        gameService.startGame(players);
        
        Assert.assertEquals("Current player should be player1", player1, gameService.getCurrentPlayer());
    }
    
    @Test
    public void testGetGamePhase() {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        gameService.startGame(players);
        
        Assert.assertEquals("Game phase should be SETUP_PHASE", 
                          Game.GamePhase.SETUP_PHASE, gameService.getGamePhase());
    }
    
    @Test
    public void testIsGameOver() {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        gameService.startGame(players);
        
        Assert.assertFalse("Game should not be over initially", gameService.isGameOver());
        
        game.setGameOver(true);
        Assert.assertTrue("Game should be over after setting", gameService.isGameOver());
    }
    
    @Test
    public void testGetWinner() {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        gameService.startGame(players);
        
        Assert.assertNull("Winner should be null initially", gameService.getWinner());
        
        gameService.endGame(player1);
        Assert.assertEquals("Winner should be player1", player1, gameService.getWinner());
    }
    
    @Test
    public void testGetTurnNumber() {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        gameService.startGame(players);
        
        Assert.assertEquals("Turn number should be 1", 1, gameService.getTurnNumber());
    }
    
    @Test
    public void testGetValidMoves() throws InvalidMoveException, GameOverException {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        gameService.startGame(players);
        
        // Complete setup
        gameService.placeWorker(player1, worker1, 0, 0);
        gameService.placeWorker(player1, worker2, 1, 1);
        gameService.placeWorker(player2, worker3, 2, 2);
        gameService.placeWorker(player2, worker4, 3, 3);
        
        List<List<Integer>> validMoves = gameService.getValidMoves(worker1);
        Assert.assertNotNull("Valid moves should not be null", validMoves);
    }
    
    @Test
    public void testGetValidBuilds() throws InvalidMoveException, GameOverException {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        gameService.startGame(players);
        
        // Complete setup
        gameService.placeWorker(player1, worker1, 0, 0);
        gameService.placeWorker(player1, worker2, 1, 1);
        gameService.placeWorker(player2, worker3, 2, 2);
        gameService.placeWorker(player2, worker4, 3, 3);
        
        List<List<Integer>> validBuilds = gameService.getValidBuilds(worker1);
        Assert.assertNotNull("Valid builds should not be null", validBuilds);
    }
    
    @Test
    public void testHasValidMoves() throws InvalidMoveException, GameOverException {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        gameService.startGame(players);
        
        // Complete setup
        gameService.placeWorker(player1, worker1, 0, 0);
        gameService.placeWorker(player1, worker2, 1, 1);
        gameService.placeWorker(player2, worker3, 2, 2);
        gameService.placeWorker(player2, worker4, 3, 3);
        
        boolean hasMoves = gameService.hasValidMoves(worker1);
        Assert.assertTrue("Worker should have valid moves", hasMoves);
    }
    
    @Test
    public void testHasValidBuilds() throws InvalidMoveException, GameOverException {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        gameService.startGame(players);
        
        // Complete setup with better positioning to ensure valid builds
        gameService.placeWorker(player1, worker1, 0, 0);
        gameService.placeWorker(player1, worker2, 2, 2);
        gameService.placeWorker(player2, worker3, 4, 4);
        gameService.placeWorker(player2, worker4, 1, 3);
        
        // Set to build phase and ensure it's player1's turn
        game.setGamePhase(Game.GamePhase.BUILD_PHASE);
        game.setCurPlayerIdx(0);
        
        boolean hasBuilds = gameService.hasValidBuilds(worker1);
        Assert.assertTrue("Worker should have valid builds", hasBuilds);
    }
    
    @Test
    public void testGetMoveService() {
        Assert.assertNotNull("MoveService should not be null", gameService.getMoveService());
    }
    
    @Test
    public void testGetBuildService() {
        Assert.assertNotNull("BuildService should not be null", gameService.getBuildService());
    }
    
    @Test
    public void testGetWinConditionService() {
        Assert.assertNotNull("WinConditionService should not be null", gameService.getWinConditionService());
    }
}
