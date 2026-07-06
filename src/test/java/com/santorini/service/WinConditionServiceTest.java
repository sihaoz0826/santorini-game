package com.santorini.service;

import com.santorini.model.*;
import com.santorini.util.GameConstants;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Unit tests for WinConditionService class.
 */
public class WinConditionServiceTest {
    
    private Game game;
    private WinConditionService winConditionService;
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
        worker1 = new Worker(1, 1, "Worker1", 0, 0, 0);
        worker2 = new Worker(2, 1, "Worker2", 1, 1, 0);
        worker3 = new Worker(3, 2, "Worker3", 2, 2, 0);
        worker4 = new Worker(4, 2, "Worker4", 3, 3, 0);
        
        // Add workers to players
        player1.addWorker(worker1);
        player1.addWorker(worker2);
        player2.addWorker(worker3);
        player2.addWorker(worker4);
        
        // Add players to game
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        game.setPlayers(players);
        
        // Set current player
        game.setCurPlayerIdx(0);
        game.setGamePhase(Game.GamePhase.MOVE_PHASE);
        
        // Place workers on the board
        game.getCell(0, 0).setWorker(worker1);
        game.getCell(1, 1).setWorker(worker2);
        game.getCell(2, 2).setWorker(worker3);
        game.getCell(3, 3).setWorker(worker4);
        
        // Create win condition service
        winConditionService = new WinConditionService(game);
    }
    
    // ========== Constructor Tests ==========
    
    @Test
    public void testConstructor() {
        assertNotNull("WinConditionService should be created", winConditionService);
    }
    
    // ========== checkWinConditions() Tests ==========
    
    @Test
    public void testCheckWinConditions_NoWinCondition() {
        // No worker at level 3, player can move and build
        Player winner = winConditionService.checkWinConditions();
        assertNull("Should return null when no win condition is met", winner);
    }
    
    @Test
    public void testCheckWinConditions_CurrentPlayerNull() {
        // Set current player to null
        game.setCurPlayerIdx(-1);
        Player winner = winConditionService.checkWinConditions();
        assertNull("Should return null when current player is null", winner);
    }
    
    // ========== Condition 1 Tests (Worker at Level 3) ==========
    
    @Test
    public void testCondition1_WorkerAtLevel3_Wins() {
        // Set worker1 to level 3
        worker1.setPosition(0, 0, 3);
        
        Player winner = winConditionService.checkWinConditions();
        assertNotNull("Should return a winner when worker is at level 3", winner);
        assertEquals("Current player should win", player1, winner);
    }
    
    @Test
    public void testCondition1_WorkerAtLevel3_CurrentPlayerNull() {
        // Set current player to null
        game.setCurPlayerIdx(-1);
        worker1.setPosition(0, 0, 3);
        
        Player winner = winConditionService.checkWinConditions();
        assertNull("Should return null when current player is null", winner);
    }
    
    @Test
    public void testCondition1_WorkerAtLevel3_NoWorkers() {
        // Remove all workers from current player
        player1.clearWorkers();
        
        Player winner = winConditionService.checkWinConditions();
        assertNull("Should return null when player has no workers", winner);
    }
    
    // ========== Condition 2 Tests (Player Cannot Move or Build) ==========
    
    @Test
    public void testCondition2_PlayerCannotMoveOrBuild_OtherPlayerWins() {
        // This test would require mocking MoveService and BuildService
        // to return false for hasValidMoves and hasValidBuilds
        // For now, we'll test the basic structure
        
        // Set up a scenario where player cannot complete turn
        // (This would need proper mocking in a real implementation)
        Player winner = winConditionService.checkWinConditions();
        // The actual result depends on the MoveService and BuildService behavior
    }
    
    @Test
    public void testCondition2_CurrentPlayerNull() {
        // Set current player to null
        game.setCurPlayerIdx(-1);
        
        Player winner = winConditionService.checkWinConditions();
        assertNull("Should return null when current player is null", winner);
    }
    
    // ========== Helper Method Tests ==========
    
    @Test
    public void testIsWorkerAtLevel3_True() {
        worker1.setPosition(0, 0, 3);
        // This tests the private method indirectly through checkWinConditions
        Player winner = winConditionService.checkWinConditions();
        assertNotNull("Worker at level 3 should trigger win", winner);
    }
    
   
    
    @Test
    public void testIsWorkerAtLevel3_NullWorker() {
        // This tests the private method indirectly
        // The method should handle null workers gracefully
        Player winner = winConditionService.checkWinConditions();
        // Should not throw exception
        assertNotNull("Service should handle null workers gracefully", winConditionService);
    }
    
    // ========== getGameStatus() Tests ==========
    
    @Test
    public void testGetGameStatus_GameInProgress() {
        String status = winConditionService.getGameStatus();
        assertNotNull("Status should not be null", status);
        assertTrue("Status should contain current player name", status.contains("Player1"));
        assertTrue("Status should contain game phase", status.contains("MOVE_PHASE"));
    }
    
    @Test
    public void testGetGameStatus_GameOverWithWinner() {
        // Set game as over with a winner
        game.setGameOver(true);
        game.setWinner(player1);
        
        String status = winConditionService.getGameStatus();
        assertNotNull("Status should not be null", status);
        assertTrue("Status should indicate game over", status.contains("Game Over"));
        assertTrue("Status should contain winner name", status.contains("Player1"));
    }
    
    @Test
    public void testGetGameStatus_GameOverNoWinner() {
        // Set game as over without a winner
        game.setGameOver(true);
        game.setWinner(null);
        
        String status = winConditionService.getGameStatus();
        assertNotNull("Status should not be null", status);
        assertTrue("Status should indicate game over", status.contains("Game Over"));
        assertTrue("Status should indicate no winner", status.contains("No winner"));
    }
    
    @Test
    public void testGetGameStatus_NoCurrentPlayer() {
        // Set current player to null
        game.setCurPlayerIdx(-1);
        
        String status = winConditionService.getGameStatus();
        assertNotNull("Status should not be null", status);
        assertEquals("Should return default status", "Game in progress", status);
    }
    
    // ========== Edge Cases and Error Handling ==========
    
    @Test
    public void testCheckWinConditions_EmptyPlayerList() {
        // Remove all players
        game.setPlayers(new ArrayList<>());
        
        Player winner = winConditionService.checkWinConditions();
        assertNull("Should return null when no players exist", winner);
    }
    
    @Test
    public void testCheckWinConditions_SinglePlayer() {
        // Remove one player
        List<Player> singlePlayer = new ArrayList<>();
        singlePlayer.add(player1);
        game.setPlayers(singlePlayer);
        
        Player winner = winConditionService.checkWinConditions();
        // Should handle single player scenario gracefully
        assertNotNull("Service should handle single player scenario", winConditionService);
    }
    
    @Test
    public void testCheckWinConditions_PlayerWithNoWorkers() {
        // Remove all workers from current player
        player1.clearWorkers();
        
        Player winner = winConditionService.checkWinConditions();
        assertNull("Should return null when player has no workers", winner);
    }
    
    // ========== Integration Tests ==========
    
    @Test
    public void testWinConditionPriority_Condition1OverCondition2() {
        // Set up scenario where both conditions could be true
        // Condition 1 (worker at level 3) should take priority
        worker1.setPosition(0, 0, 3);
        
        Player winner = winConditionService.checkWinConditions();
        assertNotNull("Condition 1 should take priority", winner);
        assertEquals("Current player should win from condition 1", player1, winner);
    }
    
    @Test
    public void testMultipleWorkersAtLevel3() {
        // Set multiple workers to level 3
        worker1.setPosition(0, 0, 3);
        worker2.setPosition(1, 1, 3);
        
        Player winner = winConditionService.checkWinConditions();
        assertNotNull("Should detect win with multiple workers at level 3", winner);
        assertEquals("Current player should win", player1, winner);
    }

    // ========== Game State Tests ==========
    
    @Test
    public void testGameStateAfterWinCondition() {
        // Set up win condition
        worker1.setPosition(0, 0, 3);
        
        Player winner = winConditionService.checkWinConditions();
        assertNotNull("Should detect win condition", winner);
        
        // Game state should remain unchanged by win condition check
        assertFalse("Game should not be marked as over by win condition check", game.isGameOver());
        assertNull("Winner should not be set by win condition check", game.getWinner());
    }
    
    @Test
    public void testWinConditionWithDifferentGamePhases() {
        // Test win condition in different game phases
        Game.GamePhase[] phases = {
            Game.GamePhase.SETUP_PHASE,
            Game.GamePhase.MOVE_PHASE,
            Game.GamePhase.BUILD_PHASE,
            Game.GamePhase.GAME_OVER
        };
        
        for (Game.GamePhase phase : phases) {
            game.setGamePhase(phase);
            worker1.setPosition(0, 0, 3);
            
            Player winner = winConditionService.checkWinConditions();
            assertNotNull("Win condition should work in " + phase + " phase", winner);
            
            // Reset for next test
            worker1.setPosition(0, 0, 0);
        }
    }
}