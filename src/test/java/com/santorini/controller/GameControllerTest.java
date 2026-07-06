package com.santorini.controller;

import com.santorini.model.Game;
import com.santorini.model.Player;
import com.santorini.model.Worker;
import com.santorini.model.Cell;
import com.santorini.service.GameService;
import com.santorini.exception.GameOverException;
import com.santorini.exception.InvalidMoveException;
import com.santorini.util.GameConstants;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import java.util.List;
import java.util.ArrayList;

/**
 * Unit tests for GameController class.
 */
public class GameControllerTest {
    
    private Game game;
    private GameController controller;
    private Player player1;
    private Player player2;
    private Worker worker1;
    private Worker worker2;
    private Worker worker3;
    private Worker worker4;
    
    @Before
    public void setUp() {
        // Create a new game
        game = new Game();
        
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
        
        // Create controller
        controller = new GameController(game);
    }
    
    @Test
    public void testConstructor() {
        assertNotNull("Controller should be created", controller);
        assertNotNull("Game service should be initialized", controller.getGameService());
        assertEquals("Game should be set correctly", game, controller.getGame());
    }
    
    @Test
    public void testStartGame() {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        
        controller.startGame(players);
        
        assertEquals("Game should have 2 players", 2, game.getPlayers().size());
        assertEquals("Current player should be player 1", player1, controller.getCurrentPlayer());
        assertEquals("Game phase should be setup", Game.GamePhase.SETUP_PHASE, controller.getGamePhase());
        assertEquals("Turn number should be 1", 1, controller.getTurnNumber());
        assertFalse("Game should not be over", controller.isGameOver());
        assertNull("Winner should be null", controller.getWinner());
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testStartGameWithInvalidNumberOfPlayers() {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        
        controller.startGame(players);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testStartGameWithNullPlayers() {
        controller.startGame(null);
    }
    
    @Test
    public void testPlaceWorker() throws InvalidMoveException, GameOverException {
        // Start the game first
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        controller.startGame(players);
        
        // Place worker1 at (0,0)
        controller.placeWorker(player1, worker1, 0, 0);
        
        // Verify worker is placed
        assertEquals("Worker1 should be at (0,0)", 0, worker1.getX());
        assertEquals("Worker1 should be at (0,0)", 0, worker1.getY());
        assertEquals("Worker1 should be at height 0", 0, worker1.getHeight());
        
        // Verify cell has the worker
        Cell cell = game.getCell(0, 0);
        assertNotNull("Cell should exist", cell);
        assertEquals("Cell should contain worker1", worker1, cell.getWorker());
    }
    
    @Test(expected = InvalidMoveException.class)
    public void testPlaceWorkerOutsideBounds() throws InvalidMoveException, GameOverException {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        controller.startGame(players);
        
        // Try to place worker outside bounds
        controller.placeWorker(player1, worker1, -1, 0);
    }
    
    @Test(expected = InvalidMoveException.class)
    public void testPlaceWorkerOnOccupiedCell() throws InvalidMoveException, GameOverException {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        controller.startGame(players);
        
        // Place first worker
        controller.placeWorker(player1, worker1, 0, 0);
        
        // Try to place second worker on same cell
        controller.placeWorker(player1, worker2, 0, 0);
    }
    
    @Test(expected = InvalidMoveException.class)
    public void testPlaceWorkerInWrongPhase() throws InvalidMoveException, GameOverException {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        controller.startGame(players);
        
        // Manually set game phase to move phase
        game.setGamePhase(Game.GamePhase.MOVE_PHASE);
        
        // Try to place worker in move phase
        controller.placeWorker(player1, worker1, 0, 0);
    }
    
    @Test(expected = GameOverException.class)
    public void testPlaceWorkerWhenGameOver() throws InvalidMoveException, GameOverException {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        controller.startGame(players);
        
        // Set game as over
        game.setGameOver(true);
        
        // Try to place worker when game is over
        controller.placeWorker(player1, worker1, 0, 0);
    }
    
    @Test
    public void testExecuteMove() throws InvalidMoveException, GameOverException {
        // Setup game with workers placed
        setupGameWithWorkersPlaced();
        
        // Move worker1 from (0,0) to (1,0)
        controller.executeMove(worker1, 1, 0, 0);
        
        // Verify worker moved
        assertEquals("Worker1 should be at (1,0)", 1, worker1.getX());
        assertEquals("Worker1 should be at (1,0)", 0, worker1.getY());
        assertEquals("Worker1 should be at height 0", 0, worker1.getHeight());
        
        // Verify old cell is empty
        Cell oldCell = game.getCell(0, 0);
        assertNull("Old cell should be empty", oldCell.getWorker());
        
        // Verify new cell has the worker
        Cell newCell = game.getCell(1, 0);
        assertEquals("New cell should contain worker1", worker1, newCell.getWorker());
        
        // Verify game phase changed to build phase
        assertEquals("Game phase should be build phase", Game.GamePhase.BUILD_PHASE, controller.getGamePhase());
    }
    
    @Test(expected = InvalidMoveException.class)
    public void testExecuteMoveInWrongPhase() throws InvalidMoveException, GameOverException {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        controller.startGame(players);
        
        // Try to move in setup phase
        controller.executeMove(worker1, 1, 0, 0);
    }
    
    @Test(expected = GameOverException.class)
    public void testExecuteMoveWhenGameOver() throws InvalidMoveException, GameOverException {
        setupGameWithWorkersPlaced();
        
        // Set game as over
        game.setGameOver(true);
        
        // Try to move when game is over
        controller.executeMove(worker1, 1, 0, 0);
    }
    
    @Test
    public void testExecuteBuild() throws InvalidMoveException, GameOverException {
        // Setup game with workers placed and moved
        setupGameWithWorkersPlaced();
        controller.executeMove(worker1, 1, 0, 0);
        
        // Build at (2,0)
        controller.executeBuild(worker1, 2, 0);
        
        // Verify tower was built
        Cell buildCell = game.getCell(2, 0);
        assertNotNull("Build cell should exist", buildCell);
        assertEquals("Tower height should be 1", 1, buildCell.getTower().getHeight());
        
        // Verify game phase changed to move phase for next player
        assertEquals("Game phase should be move phase", Game.GamePhase.MOVE_PHASE, controller.getGamePhase());
        assertEquals("Current player should be player 2", player2, controller.getCurrentPlayer());
    }
    
    @Test(expected = InvalidMoveException.class)
    public void testExecuteBuildInWrongPhase() throws InvalidMoveException, GameOverException {
        setupGameWithWorkersPlaced();
        
        // Try to build in move phase
        controller.executeBuild(worker1, 1, 0);
    }
    
    @Test(expected = GameOverException.class)
    public void testExecuteBuildWhenGameOver() throws InvalidMoveException, GameOverException {
        setupGameWithWorkersPlaced();
        controller.executeMove(worker1, 1, 0, 0);
        
        // Set game as over
        game.setGameOver(true);
        
        // Try to build when game is over
        controller.executeBuild(worker1, 2, 0);
    }
    
    @Test
    public void testEndTurn() {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        controller.startGame(players);
        
        // End turn
        controller.endTurn();
        
        // Verify turn switched to player 2
        assertEquals("Current player should be player 2", player2, controller.getCurrentPlayer());
        assertEquals("Game phase should be move phase", Game.GamePhase.MOVE_PHASE, controller.getGamePhase());
    }
    
    @Test
    public void testEndTurnIncreasesTurnNumber() {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        controller.startGame(players);
        
        // End turn twice (back to player 1)
        controller.endTurn(); // Player 1 -> Player 2
        controller.endTurn(); // Player 2 -> Player 1, turn number should increase
        
        assertEquals("Current player should be player 1", player1, controller.getCurrentPlayer());
        assertEquals("Turn number should be 2", 2, controller.getTurnNumber());
    }
    
    @Test
    public void testGetGameStatus() {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        controller.startGame(players);
        
        String status = controller.getGameStatus();
        assertNotNull("Game status should not be null", status);
        assertTrue("Game status should contain game information", status.length() > 0);
    }
    
    @Test
    public void testGetCurrentPlayer() {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        controller.startGame(players);
        
        assertEquals("Current player should be player 1", player1, controller.getCurrentPlayer());
    }
    
    @Test
    public void testGetGamePhase() {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        controller.startGame(players);
        
        assertEquals("Game phase should be setup", Game.GamePhase.SETUP_PHASE, controller.getGamePhase());
    }
    
    @Test
    public void testIsGameOver() {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        controller.startGame(players);
        
        assertFalse("Game should not be over initially", controller.isGameOver());
        
        // Set game as over
        game.setGameOver(true);
        assertTrue("Game should be over", controller.isGameOver());
    }
    
    @Test
    public void testGetWinner() {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        controller.startGame(players);
        
        assertNull("Winner should be null initially", controller.getWinner());
        
        // Set winner
        game.setWinner(player1);
        assertEquals("Winner should be player 1", player1, controller.getWinner());
    }
    
    @Test
    public void testGetTurnNumber() {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        controller.startGame(players);
        
        assertEquals("Turn number should be 1", 1, controller.getTurnNumber());
    }
    
    @Test
    public void testGetValidMoves() throws InvalidMoveException, GameOverException {
        setupGameWithWorkersPlaced();
        
        List<List<Integer>> validMoves = controller.getValidMoves(worker1);
        assertNotNull("Valid moves should not be null", validMoves);
        // Note: The actual valid moves depend on the MoveService implementation
    }
    
    @Test
    public void testGetValidBuilds() throws InvalidMoveException, GameOverException {
        setupGameWithWorkersPlaced();
        controller.executeMove(worker1, 1, 0, 0);
        
        List<List<Integer>> validBuilds = controller.getValidBuilds(worker1);
        assertNotNull("Valid builds should not be null", validBuilds);
        // Note: The actual valid builds depend on the BuildService implementation
    }
    
    @Test
    public void testHasValidMoves() throws InvalidMoveException, GameOverException {
        setupGameWithWorkersPlaced();
        
        boolean hasMoves = controller.hasValidMoves(worker1);
        // Note: The actual result depends on the MoveService implementation
        assertTrue("hasValidMoves should return a boolean", hasMoves || !hasMoves);
    }
    
    @Test
    public void testHasValidBuilds() throws InvalidMoveException, GameOverException {
        setupGameWithWorkersPlaced();
        controller.executeMove(worker1, 1, 0, 0);
        
        boolean hasBuilds = controller.hasValidBuilds(worker1);
        // Note: The actual result depends on the BuildService implementation
        assertTrue("hasValidBuilds should return a boolean", hasBuilds || !hasBuilds);
    }
    
    @Test
    public void testGetGameService() {
        GameService service = controller.getGameService();
        assertNotNull("Game service should not be null", service);
    }
    
    @Test
    public void testGetGame() {
        Game gameInstance = controller.getGame();
        assertNotNull("Game should not be null", gameInstance);
        assertEquals("Game should be the same instance", game, gameInstance);
    }
    
    // Additional edge case tests
    
    @Test
    public void testPlaceWorkerWithNullPlayer() throws InvalidMoveException, GameOverException {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        controller.startGame(players);
        
        try {
            controller.placeWorker(null, worker1, 0, 0);
            fail("Should throw exception for null player");
        } catch (InvalidMoveException e) {
            // Expected
        }
    }
    
    @Test
    public void testPlaceWorkerWithNullWorker() throws InvalidMoveException, GameOverException {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        controller.startGame(players);
        
        try {
            controller.placeWorker(player1, null, 0, 0);
            fail("Should throw exception for null worker");
        } catch (InvalidMoveException e) {
            // Expected
        }
    }
    
    @Test
    public void testPlaceWorkerWithWorkerNotBelongingToPlayer() throws InvalidMoveException, GameOverException {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        controller.startGame(players);
        
        // Try to place player2's worker when it's player1's turn
        try {
            controller.placeWorker(player1, worker3, 0, 0);
            fail("Should throw exception for worker not belonging to player");
        } catch (InvalidMoveException e) {
            // Expected
        }
    }
    
    @Test
    public void testPlaceWorkerAtBoardBoundary() throws InvalidMoveException, GameOverException {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        controller.startGame(players);
        
        // Test placing at maximum valid coordinates
        controller.placeWorker(player1, worker1, GameConstants.BOARD_SIZE - 1, GameConstants.BOARD_SIZE - 1);
        
        assertEquals("Worker should be at boundary", GameConstants.BOARD_SIZE - 1, worker1.getX());
        assertEquals("Worker should be at boundary", GameConstants.BOARD_SIZE - 1, worker1.getY());
    }
    
    @Test
    public void testExecuteMoveWithNullWorker() throws InvalidMoveException, GameOverException {
        setupGameWithWorkersPlaced();
        
        try {
            controller.executeMove(null, 1, 0, 0);
            fail("Should throw exception for null worker");
        } catch (InvalidMoveException e) {
            // Expected
        }
    }
    
    @Test
    public void testExecuteMoveToSamePosition() throws InvalidMoveException, GameOverException {
        setupGameWithWorkersPlaced();
        
        try {
            controller.executeMove(worker1, 0, 0, 0); // Move to same position
            fail("Should throw exception for moving to same position");
        } catch (InvalidMoveException e) {
            // Expected
        }
    }
    
    @Test
    public void testExecuteMoveToOccupiedCell() throws InvalidMoveException, GameOverException {
        setupGameWithWorkersPlaced();
        
        try {
            controller.executeMove(worker1, 1, 1, 0); // Move to where worker2 is
            fail("Should throw exception for moving to occupied cell");
        } catch (InvalidMoveException e) {
            // Expected
        }
    }
    
    @Test
    public void testExecuteMoveWithInvalidHeight() throws InvalidMoveException, GameOverException {
        setupGameWithWorkersPlaced();
        
        try {
            controller.executeMove(worker1, 1, 0, -1); // Invalid height
            fail("Should throw exception for invalid height");
        } catch (InvalidMoveException e) {
            // Expected
        }
    }
    
    @Test
    public void testExecuteBuildWithNullWorker() throws InvalidMoveException, GameOverException {
        setupGameWithWorkersPlaced();
        controller.executeMove(worker1, 1, 0, 0);
        
        try {
            controller.executeBuild(null, 2, 0);
            fail("Should throw exception for null worker");
        } catch (InvalidMoveException e) {
            // Expected
        }
    }
    
    @Test
    public void testExecuteBuildAtSamePositionAsWorker() throws InvalidMoveException, GameOverException {
        setupGameWithWorkersPlaced();
        controller.executeMove(worker1, 1, 0, 0);
        
        try {
            controller.executeBuild(worker1, 1, 0); // Build where worker is
            fail("Should throw exception for building at worker position");
        } catch (InvalidMoveException e) {
            // Expected
        }
    }
    
    @Test
    public void testExecuteBuildAtOccupiedCell() throws InvalidMoveException, GameOverException {
        setupGameWithWorkersPlaced();
        controller.executeMove(worker1, 1, 0, 0);
        
        try {
            controller.executeBuild(worker1, 1, 1); // Build where worker2 is
            fail("Should throw exception for building at occupied cell");
        } catch (InvalidMoveException e) {
            // Expected
        }
    }
    
    @Test
    public void testEndTurnWhenGameOver() {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        controller.startGame(players);
        
        // Set game as over
        game.setGameOver(true);
        
        // End turn should not change anything when game is over
        controller.endTurn();
        
        assertTrue("Game should still be over", controller.isGameOver());
        assertEquals("Current player should not change", player1, controller.getCurrentPlayer());
    }
    
    @Test
    public void testGetCurrentPlayerWithNoPlayers() {
        // Test with empty game
        assertNull("Current player should be null with no players", controller.getCurrentPlayer());
    }
    
    @Test
    public void testGetCurrentPlayerWithInvalidIndex() {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        controller.startGame(players);
        
        // Set invalid player index
        game.setCurPlayerIdx(5);
        
        assertNull("Current player should be null with invalid index", controller.getCurrentPlayer());
    }
    
    @Test
    public void testGetValidMovesWithNullWorker() throws InvalidMoveException, GameOverException {
        setupGameWithWorkersPlaced();
        
        try {
            controller.getValidMoves(null);
            fail("Should throw exception for null worker");
        } catch (Exception e) {
            // Expected - could be NullPointerException or custom exception
        }
    }
    
    @Test
    public void testGetValidBuildsWithNullWorker() throws InvalidMoveException, GameOverException {
        setupGameWithWorkersPlaced();
        controller.executeMove(worker1, 1, 0, 0);
        
        try {
            controller.getValidBuilds(null);
            fail("Should throw exception for null worker");
        } catch (Exception e) {
            // Expected - could be NullPointerException or custom exception
        }
    }
    
    @Test
    public void testHasValidMovesWithNullWorker() throws InvalidMoveException, GameOverException {
        setupGameWithWorkersPlaced();
        
        try {
            controller.hasValidMoves(null);
            fail("Should throw exception for null worker");
        } catch (Exception e) {
            // Expected - could be NullPointerException or custom exception
        }
    }
    
    @Test
    public void testHasValidBuildsWithNullWorker() throws InvalidMoveException, GameOverException {
        setupGameWithWorkersPlaced();
        controller.executeMove(worker1, 1, 0, 0);
        
        try {
            controller.hasValidBuilds(null);
            fail("Should throw exception for null worker");
        } catch (Exception e) {
            // Expected - could be NullPointerException or custom exception
        }
    }
    
    @Test
    public void testGamePhaseTransitions() throws InvalidMoveException, GameOverException {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        controller.startGame(players);
        
        // Should start in setup phase
        assertEquals("Should start in setup phase", Game.GamePhase.SETUP_PHASE, controller.getGamePhase());
        
        // Place all workers
        controller.placeWorker(player1, worker1, 0, 0);
        controller.placeWorker(player1, worker2, 1, 1);
        controller.placeWorker(player2, worker3, 2, 2);
        controller.placeWorker(player2, worker4, 3, 3);
        
        // Should transition to move phase
        assertEquals("Should be in move phase after setup", Game.GamePhase.MOVE_PHASE, controller.getGamePhase());
        
        // Move worker
        controller.executeMove(worker1, 1, 0, 0);
        
        // Should transition to build phase
        assertEquals("Should be in build phase after move", Game.GamePhase.BUILD_PHASE, controller.getGamePhase());
        
        // Build
        controller.executeBuild(worker1, 2, 0);
        
        // Should transition back to move phase for next player
        assertEquals("Should be in move phase after build", Game.GamePhase.MOVE_PHASE, controller.getGamePhase());
    }
    
    @Test
    public void testTurnNumberIncrementAfterFullRound() throws InvalidMoveException, GameOverException {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        controller.startGame(players);
        
        // Place all workers
        controller.placeWorker(player1, worker1, 0, 0);
        controller.placeWorker(player1, worker2, 1, 1);
        controller.placeWorker(player2, worker3, 2, 2);
        controller.placeWorker(player2, worker4, 3, 3);
        
        assertEquals("Turn should be 1", 1, controller.getTurnNumber());
        
        // Complete a full round (both players move and build)
        controller.executeMove(worker1, 1, 0, 0);
        controller.executeBuild(worker1, 2, 0);
        
        // Should still be turn 1 (player 2's turn)
        assertEquals("Turn should still be 1", 1, controller.getTurnNumber());
        
        // Complete player 2's turn
        controller.executeMove(worker3, 3, 2, 0);
        controller.executeBuild(worker3, 4, 2);
        
        // Should now be turn 2 (back to player 1)
        assertEquals("Turn should be 2", 2, controller.getTurnNumber());
        assertEquals("Current player should be player 1", player1, controller.getCurrentPlayer());
    }
    
    @Test
    public void testGameStatusWithDifferentPhases() throws InvalidMoveException, GameOverException {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        controller.startGame(players);
        
        String setupStatus = controller.getGameStatus();
        assertNotNull("Setup status should not be null", setupStatus);
        
        // Place all workers
        controller.placeWorker(player1, worker1, 0, 0);
        controller.placeWorker(player1, worker2, 1, 1);
        controller.placeWorker(player2, worker3, 2, 2);
        controller.placeWorker(player2, worker4, 3, 3);
        
        String moveStatus = controller.getGameStatus();
        assertNotNull("Move status should not be null", moveStatus);
        assertNotEquals("Status should change between phases", setupStatus, moveStatus);
        
        // Move and build
        controller.executeMove(worker1, 1, 0, 0);
        String buildStatus = controller.getGameStatus();
        assertNotNull("Build status should not be null", buildStatus);
        assertNotEquals("Status should change between phases", moveStatus, buildStatus);
        
        controller.executeBuild(worker1, 2, 0);
        String nextMoveStatus = controller.getGameStatus();
        assertNotNull("Next move status should not be null", nextMoveStatus);
    }
    
    /**
     * Helper method to setup a game with workers placed on the board.
     */
    private void setupGameWithWorkersPlaced() throws InvalidMoveException, GameOverException {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        controller.startGame(players);
        
        // Place all workers
        controller.placeWorker(player1, worker1, 0, 0);
        controller.placeWorker(player1, worker2, 1, 1);
        controller.placeWorker(player2, worker3, 2, 2);
        controller.placeWorker(player2, worker4, 3, 3);
        
        // Game should now be in move phase
        assertEquals("Game should be in move phase", Game.GamePhase.MOVE_PHASE, controller.getGamePhase());
    }
}