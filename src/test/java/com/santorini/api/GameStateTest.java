package com.santorini.api;

import com.santorini.controller.GameController;
import com.santorini.model.Game;
import com.santorini.model.Player;
import com.santorini.model.Worker;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import java.util.List;
import java.util.ArrayList;

/**
 * Unit tests for GameState class.
 * Tests JSON serialization and DTO conversion.
 */
public class GameStateTest {
    
    private Game game;
    private GameController controller;
    private Player player1;
    private Player player2;
    
    @Before
    public void setUp() {
        game = new Game();
        controller = new GameController(game);
        
        player1 = new Player(1, "Player1");
        player2 = new Player(2, "Player2");
        
        player1.addWorker(new Worker(1, 1, "Worker A", -1, -1, 0));
        player1.addWorker(new Worker(2, 1, "Worker B", -1, -1, 0));
        player2.addWorker(new Worker(3, 2, "Worker C", -1, -1, 0));
        player2.addWorker(new Worker(4, 2, "Worker D", -1, -1, 0));
    }
    
    @Test
    public void testForGame_InitialState() {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        controller.startGame(players);
        
        GameState gameState = GameState.forGame(game, controller);
        assertNotNull("GameState should not be null", gameState);
        
        String json = gameState.toString();
        assertNotNull("JSON should not be null", json);
        assertTrue("JSON should contain board", json.contains("\"board\""));
        assertTrue("JSON should contain gamePhase", json.contains("\"gamePhase\""));
        assertTrue("JSON should contain players", json.contains("\"players\""));
    }
    
    @Test
    public void testForGame_WithPlayers() {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        controller.startGame(players);
        
        GameState gameState = GameState.forGame(game, controller);
        String json = gameState.toString();
        
        assertTrue("JSON should contain player1 name", json.contains("Player1"));
        assertTrue("JSON should contain player2 name", json.contains("Player2"));
        assertTrue("JSON should contain SETUP_PHASE", json.contains("SETUP_PHASE"));
    }
    
    @Test
    public void testForGameWithSelection() throws Exception {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        controller.startGame(players);
        
        // Place workers first
        controller.placeWorker(player1, player1.getWorkers().get(0), 1, 1);
        controller.placeWorker(player1, player1.getWorkers().get(1), 3, 1);
        controller.placeWorker(player2, player2.getWorkers().get(0), 1, 3);
        controller.placeWorker(player2, player2.getWorkers().get(1), 3, 3);
        
        // Move to move phase
        Worker selectedWorker = player1.getWorkers().get(0);
        
        GameState gameState = GameState.forGameWithSelection(game, controller, selectedWorker);
        assertNotNull("GameState should not be null", gameState);
        
        String json = gameState.toString();
        assertTrue("JSON should contain validMoves", json.contains("\"validMoves\""));
        assertTrue("JSON should contain validBuilds", json.contains("\"validBuilds\""));
    }
    
    @Test
    public void testWithError() {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        controller.startGame(players);
        
        String errorMsg = "Test error message";
        GameState gameState = GameState.withError(game, controller, errorMsg);
        
        String json = gameState.toString();
        assertTrue("JSON should contain error message", json.contains("errorMessage"));
        assertTrue("JSON should contain error text", json.contains(errorMsg));
    }
    
    @Test
    public void testJsonContainsRequiredFields() {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        controller.startGame(players);
        
        GameState gameState = GameState.forGame(game, controller);
        String json = gameState.toString();
        
        // Check all required fields are present
        assertTrue("Should contain board", json.contains("\"board\""));
        assertTrue("Should contain currentPlayer", json.contains("\"currentPlayer\""));
        assertTrue("Should contain gamePhase", json.contains("\"gamePhase\""));
        assertTrue("Should contain players", json.contains("\"players\""));
        assertTrue("Should contain isGameOver", json.contains("\"isGameOver\""));
        assertTrue("Should contain winner", json.contains("\"winner\""));
        assertTrue("Should contain selectedWorkerId", json.contains("\"selectedWorkerId\""));
        assertTrue("Should contain validMoves", json.contains("\"validMoves\""));
        assertTrue("Should contain validBuilds", json.contains("\"validBuilds\""));
        assertTrue("Should contain errorMessage", json.contains("\"errorMessage\""));
    }
    
    @Test
    public void testForGameWithSelection_NullWorker() {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        controller.startGame(players);
        
        // Test with null worker (should return base game state)
        GameState gameState = GameState.forGameWithSelection(game, controller, null);
        assertNotNull("GameState should not be null even with null worker", gameState);
        
        String json = gameState.toString();
        assertTrue("JSON should still be valid", json.contains("\"board\""));
    }
    
    @Test
    public void testForGame_GameOverState() throws Exception {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        controller.startGame(players);
        
        // Place all workers
        controller.placeWorker(player1, player1.getWorkers().get(0), 1, 1);
        controller.placeWorker(player1, player1.getWorkers().get(1), 3, 1);
        controller.placeWorker(player2, player2.getWorkers().get(0), 1, 3);
        controller.placeWorker(player2, player2.getWorkers().get(1), 3, 3);
        
        // Just test that game state can be serialized
        // We don't need to actually trigger game over for this test
        GameState gameState = GameState.forGame(game, controller);
        String json = gameState.toString();
        
        assertTrue("JSON should contain isGameOver field", json.contains("\"isGameOver\""));
        // Game might not be over, but the field should exist in JSON
        assertTrue("JSON should be valid", json.contains("\"gamePhase\""));
    }
    
    @Test
    public void testForGame_WithTowersAndDomes() throws Exception {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        controller.startGame(players);
        
        // Place workers
        controller.placeWorker(player1, player1.getWorkers().get(0), 1, 1);
        controller.placeWorker(player1, player1.getWorkers().get(1), 3, 1);
        controller.placeWorker(player2, player2.getWorkers().get(0), 1, 3);
        controller.placeWorker(player2, player2.getWorkers().get(1), 3, 3);
        
        // Move and build to create towers
        Worker worker = player1.getWorkers().get(0);
        controller.executeMove(worker, 2, 1, 0);
        controller.executeBuild(worker, 2, 2);
        
        GameState gameState = GameState.forGame(game, controller);
        String json = gameState.toString();
        
        // Should contain tower information
        assertTrue("JSON should contain tower data", json.contains("\"towerLevel\""));
        assertTrue("JSON should contain dome data", json.contains("\"hasDome\""));
    }
    
    @Test
    public void testWithError_NullError() {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        controller.startGame(players);
        
        // Test with null error message
        GameState gameState = GameState.withError(game, controller, null);
        String json = gameState.toString();
        
        assertTrue("JSON should contain errorMessage field", json.contains("errorMessage"));
    }
    
    @Test
    public void testWithError_SpecialCharacters() {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        controller.startGame(players);
        
        // Test with special characters that need JSON escaping
        String errorMsg = "Error with \"quotes\" and \\backslashes\\ and\nnewlines";
        GameState gameState = GameState.withError(game, controller, errorMsg);
        String json = gameState.toString();
        
        assertTrue("JSON should contain escaped error message", json.contains("errorMessage"));
        // The JSON should be valid (no unescaped quotes)
        assertFalse("JSON should not contain unescaped quotes", 
                   json.contains("\"Error with \"quotes\""));
    }
    
    @Test
    public void testForGame_EmptyGame() {
        // Test with game that hasn't been started
        GameState gameState = GameState.forGame(game, controller);
        assertNotNull("GameState should not be null even for empty game", gameState);
        
        String json = gameState.toString();
        assertTrue("JSON should be valid", json.contains("\"board\""));
        assertTrue("JSON should contain gamePhase", json.contains("\"gamePhase\""));
    }
    
    @Test
    public void testForGame_AllPhases() throws Exception {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        controller.startGame(players);
        
        // Test SETUP_PHASE
        GameState setupState = GameState.forGame(game, controller);
        String setupJson = setupState.toString();
        assertTrue("Should be in SETUP_PHASE", setupJson.contains("SETUP_PHASE"));
        
        // Place all workers to move to MOVE_PHASE
        controller.placeWorker(player1, player1.getWorkers().get(0), 1, 1);
        controller.placeWorker(player1, player1.getWorkers().get(1), 3, 1);
        controller.placeWorker(player2, player2.getWorkers().get(0), 1, 3);
        controller.placeWorker(player2, player2.getWorkers().get(1), 3, 3);
        
        // Test MOVE_PHASE
        GameState moveState = GameState.forGame(game, controller);
        String moveJson = moveState.toString();
        assertTrue("Should be in MOVE_PHASE", moveJson.contains("MOVE_PHASE"));
        
        // Move to BUILD_PHASE
        Worker worker = player1.getWorkers().get(0);
        controller.executeMove(worker, 2, 1, 0);
        
        // Test BUILD_PHASE
        GameState buildState = GameState.forGame(game, controller);
        String buildJson = buildState.toString();
        assertTrue("Should be in BUILD_PHASE", buildJson.contains("BUILD_PHASE"));
    }
    
    @Test
    public void testForGameWithSelection_NoValidMoves() throws Exception {
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        controller.startGame(players);
        
        // Place workers in corners
        controller.placeWorker(player1, player1.getWorkers().get(0), 0, 0);
        controller.placeWorker(player1, player1.getWorkers().get(1), 4, 0);
        controller.placeWorker(player2, player2.getWorkers().get(0), 0, 4);
        controller.placeWorker(player2, player2.getWorkers().get(1), 4, 4);
        
        Worker worker = player1.getWorkers().get(0);
        GameState gameState = GameState.forGameWithSelection(game, controller, worker);
        String json = gameState.toString();
        
        // Should still contain validMoves array (even if empty)
        assertTrue("JSON should contain validMoves", json.contains("\"validMoves\""));
    }
}

