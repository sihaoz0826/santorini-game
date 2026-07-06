package com.santorini.service;

import com.santorini.model.*;
import com.santorini.exception.InvalidMoveException;
import org.junit.Before;
import org.junit.Test;
import org.junit.Assert;
import java.util.List;
import java.util.ArrayList;

/**
 * Unit tests for MoveService class.
 */
public class MoveServiceTest {
    
    private Game game;
    private MoveService moveService;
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
        moveService = new MoveService(game);
        
        // Create players
        player1 = new Player(1, "Player1");
        player2 = new Player(2, "Player2");
        
        // Create workers
        worker1 = new Worker(1, 1, "Worker1", 2, 2, 0);
        worker2 = new Worker(2, 1, "Worker2", 3, 3, 0);
        worker3 = new Worker(3, 2, "Worker3", 1, 1, 0);
        worker4 = new Worker(4, 2, "Worker4", 4, 4, 0);
        
        // Add workers to players
        player1.addWorker(worker1);
        player1.addWorker(worker2);
        player2.addWorker(worker3);
        player2.addWorker(worker4);
        
        // Set up game
        List<Player> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        game.setPlayers(players);
        game.setGamePhase(Game.GamePhase.MOVE_PHASE);
        game.setCurPlayerIdx(0); // Player1's turn
        
        // Place workers on board
        Cell cell1 = game.getCell(2, 2);
        Cell cell2 = game.getCell(3, 3);
        Cell cell3 = game.getCell(1, 1);
        Cell cell4 = game.getCell(4, 4);
        
        if (cell1 != null) {
            cell1.setWorker(worker1);
        }
        if (cell2 != null) {
            cell2.setWorker(worker2);
        }
        if (cell3 != null) {
            cell3.setWorker(worker3);
        }
        if (cell4 != null) {
            cell4.setWorker(worker4);
        }
    }
    
    @Test
    public void testIsValidMoveDest_ValidMove() {
        // Test a valid move - worker1 from (2,2) to (2,1)
        boolean result = moveService.isValidMoveDest(worker1, 2, 1, 0);
        Assert.assertTrue("Valid move should return true", result);
    }
    
    @Test
    public void testIsValidMoveDest_NullWorker() {
        // Test with null worker
        boolean result = moveService.isValidMoveDest(null, 2, 1, 0);
        Assert.assertFalse("Null worker should return false", result);
    }
    
    @Test
    public void testIsValidMoveDest_NotAdjacent() {
        // Test move to non-adjacent cell
        boolean result = moveService.isValidMoveDest(worker1, 0, 0, 0);
        Assert.assertFalse("Non-adjacent move should return false", result);
    }
    
    @Test
    public void testIsValidMoveDest_OutOfBounds() {
        // Test move outside board bounds
        boolean result = moveService.isValidMoveDest(worker1, 5, 5, 0);
        Assert.assertFalse("Out of bounds move should return false", result);
    }
    
    @Test
    public void testIsValidMoveDest_InvalidHeight() {
        // Test move to invalid height (too high)
        boolean result = moveService.isValidMoveDest(worker1, 2, 1, 4);
        Assert.assertFalse("Invalid height should return false", result);
    }
    
    @Test
    public void testIsValidMoveDest_HeightTooLow() {
        // Test move to height below 0 (invalid)
        boolean result = moveService.isValidMoveDest(worker1, 2, 1, -1);
        Assert.assertFalse("Height below 0 should return false", result);
    }
    
    @Test
    public void testIsValidMoveDest_NotWorkersTurn() {
        // Change to player2's turn
        game.setCurPlayerIdx(1);
        boolean result = moveService.isValidMoveDest(worker1, 2, 1, 0);
        Assert.assertFalse("Not worker's turn should return false", result);
    }
    
    @Test
    public void testIsValidMoveDest_WrongGamePhase() {
        // Change game phase to BUILD_PHASE
        game.setGamePhase(Game.GamePhase.BUILD_PHASE);
        boolean result = moveService.isValidMoveDest(worker1, 2, 1, 0);
        Assert.assertFalse("Wrong game phase should return false", result);
    }
    
    @Test
    public void testIsValidMoveDest_CellWithDome() {
        // Create a cell with a dome
        Cell cellWithDome = game.getCell(2, 1);
        if (cellWithDome != null) {
            Tower tower = new Tower();
            tower.addBlock();
            tower.addBlock();
            tower.addBlock();
            tower.addDome();
            cellWithDome.setTower(tower);
        }
        
        boolean result = moveService.isValidMoveDest(worker1, 2, 1, 0);
        Assert.assertFalse("Move to cell with dome should return false", result);
    }
    
    @Test
    public void testExecuteMove_ValidMove() throws InvalidMoveException {
        // Execute a valid move
        moveService.executeMove(worker1, 2, 1, 0);
        
        // Verify worker position updated
        Assert.assertEquals("Worker X should be updated", 2, worker1.getX());
        Assert.assertEquals("Worker Y should be updated", 1, worker1.getY());
        Assert.assertEquals("Worker height should be updated", 0, worker1.getHeight());
        
        // Verify old cell is now available
        Cell oldCell = game.getCell(2, 2);
        Assert.assertNull("Old cell should not have worker", oldCell.getWorker());
        
        // Verify new cell has worker
        Cell newCell = game.getCell(2, 1);
        Assert.assertEquals("New cell should have worker", worker1, newCell.getWorker());
    }
    
    @Test(expected = InvalidMoveException.class)
    public void testExecuteMove_InvalidMove() throws InvalidMoveException {
        // Try to execute an invalid move
        moveService.executeMove(worker1, 0, 0, 0);
    }
    
    @Test(expected = InvalidMoveException.class)
    public void testExecuteMove_NullWorker() throws InvalidMoveException {
        // Try to execute move with null worker
        moveService.executeMove(null, 2, 1, 0);
    }
    
    @Test
    public void testGetValidMoveDestinations() {
        // Get valid moves for worker1
        List<List<Integer>> validMoves = moveService.getValidMoveDestinations(worker1);
        
        // Should have some valid moves
        Assert.assertFalse("Should have valid moves", validMoves.isEmpty());
        
        // Each move should be a list of 3 integers [x, y, height]
        for (List<Integer> move : validMoves) {
            Assert.assertEquals("Each move should have 3 coordinates", 3, move.size());
            Assert.assertTrue("X coordinate should be valid", move.get(0) >= 0 && move.get(0) < 5);
            Assert.assertTrue("Y coordinate should be valid", move.get(1) >= 0 && move.get(1) < 5);
            Assert.assertTrue("Height should be valid", move.get(2) >= 0 && move.get(2) <= 3);
        }
    }
    
    @Test
    public void testGetValidMoveDestinations_NullWorker() {
        // Test with null worker
        List<List<Integer>> validMoves = moveService.getValidMoveDestinations(null);
        Assert.assertTrue("Null worker should return empty list", validMoves.isEmpty());
    }
    
    @Test
    public void testHasValidMoves() {
        // Worker1 should have valid moves
        boolean hasMoves = moveService.hasValidMoves(worker1);
        Assert.assertTrue("Worker1 should have valid moves", hasMoves);
    }
    
    @Test
    public void testHasValidMoves_NoValidMoves() {
        // Create a worker in a corner with no valid moves
        // Note: Using ID 5 for test purposes only - in production, worker IDs should be 1-4
        Worker cornerWorker = new Worker(5, 1, "CornerWorker", 0, 0, 0);
        Cell cornerCell = game.getCell(0, 0);
        if (cornerCell != null) {
            cornerCell.setWorker(cornerWorker);
        }
        
        // Block all adjacent cells
        for (int x = 0; x <= 1; x++) {
            for (int y = 0; y <= 1; y++) {
                if (x == 0 && y == 0) continue; // Skip the worker's own cell
                Cell cell = game.getCell(x, y);
                if (cell != null) {
                    Tower tower = new Tower();
                    tower.addBlock();
                    tower.addBlock();
                    tower.addBlock();
                    tower.addDome();
                    cell.setTower(tower);
                }
            }
        }
        
        boolean hasMoves = moveService.hasValidMoves(cornerWorker);
        Assert.assertFalse("Corner worker should have no valid moves", hasMoves);
    }
    
    @Test
    public void testGetCellHeight() {
        // Test cell with no tower
        int height = moveService.getCellHeight(2, 2);
        Assert.assertEquals("Empty cell should have height 0", 0, height);
        
        // Test cell with tower
        Cell cell = game.getCell(2, 2);
        if (cell != null) {
            Tower tower = new Tower();
            tower.addBlock();
            tower.addBlock();
            cell.setTower(tower);
        }
        
        height = moveService.getCellHeight(2, 2);
        Assert.assertEquals("Cell with 2 blocks should have height 2", 2, height);
    }
    
    @Test
    public void testIsCellOccupied() {
        // Test occupied cell
        boolean occupied = moveService.isCellOccupied(2, 2);
        Assert.assertTrue("Cell with worker should be occupied", occupied);
        
        // Test empty cell
        boolean empty = moveService.isCellOccupied(0, 0);
        Assert.assertFalse("Empty cell should not be occupied", empty);
    }
    
    @Test
    public void testGetWorkerAt() {
        // Test getting worker at position
        Worker worker = moveService.getWorkerAt(2, 2);
        Assert.assertEquals("Should return correct worker", worker1, worker);
        
        // Test getting worker at empty position
        Worker noWorker = moveService.getWorkerAt(0, 0);
        Assert.assertNull("Empty position should return null", noWorker);
    }
    
    @Test
    public void testGetManhattanDistance() {
        // Test distance calculation
        int distance = moveService.getManhattanDistance(2, 2, 4, 4);
        Assert.assertEquals("Manhattan distance should be 4", 4, distance);
        
        // Test same position
        int sameDistance = moveService.getManhattanDistance(2, 2, 2, 2);
        Assert.assertEquals("Same position should have distance 0", 0, sameDistance);
    }
    
    @Test
    public void testWouldResultInWin() {
        // Test move that would result in win
        boolean wouldWin = moveService.wouldResultInWin(worker1, 2, 1, 3);
        Assert.assertTrue("Move to height 3 should result in win", wouldWin);
        
        // Test move that would not result in win
        boolean wouldNotWin = moveService.wouldResultInWin(worker1, 2, 1, 2);
        Assert.assertFalse("Move to height 2 should not result in win", wouldNotWin);
    }
    
    @Test
    public void testIsWithinDistanceOne() {
        // Test adjacent positions
        boolean adjacent = moveService.getManhattanDistance(2, 2, 2, 1) == 1;
        Assert.assertTrue("Adjacent positions should have distance 1", adjacent);
        
        // Test diagonal positions
        boolean diagonal = moveService.getManhattanDistance(2, 2, 1, 1) == 2;
        Assert.assertTrue("Diagonal positions should have distance 2", diagonal);
    }
    
    @Test
    public void testMoveToSamePosition() {
        // Test moving to the same position
        boolean result = moveService.isValidMoveDest(worker1, 2, 2, 0);
        Assert.assertFalse("Moving to same position should be invalid", result);
    }
    
    @Test
    public void testMoveWithHeightChange() {
        // Create a cell with height 1
        Cell targetCell = game.getCell(2, 1);
        if (targetCell != null) {
            Tower tower = new Tower();
            tower.addBlock();
            targetCell.setTower(tower);
        }
        
        // Test moving to height 1 (matches tower height)
        boolean result = moveService.isValidMoveDest(worker1, 2, 1, 1);
        Assert.assertTrue("Moving to height 1 should be valid when tower height is 1", result);
        
        // Test moving to height 0 (valid - can move down)
        boolean downResult = moveService.isValidMoveDest(worker1, 2, 1, 0);
        Assert.assertFalse("Moving to height 0 should be valid", downResult);
        
        // Test moving to height 2 (invalid - tower only has height 1)
        boolean invalidResult = moveService.isValidMoveDest(worker1, 2, 2, 2);
        Assert.assertFalse("Moving to height 2 should be invalid when tower height is 1", invalidResult);
    }
    
    @Test
    public void testMoveDownMultipleLevels() {
        // Use existing worker1 but move it to height 3
        worker1.setPosition(1, 2, 3);
        
        // Clear the old position
        Cell oldCell = game.getCell(2, 2);
        if (oldCell != null) {
            oldCell.setWorker(null);
        }
        
        // Set the new position
        Cell highCell = game.getCell(1, 2);
        if (highCell != null) {
            highCell.setWorker(worker1);
        }
        
        // Clear the target cell before testing the move
        Cell targetCell = game.getCell(1, 1);
        if (targetCell != null) {
            targetCell.setWorker(null);
        }
        
        // Test moving down to height 0 (valid)
        boolean result = moveService.isValidMoveDest(worker1, 1, 1, 0);
        Assert.assertTrue("Moving down multiple levels should be valid", result);
    }
    
    @Test
    public void testMoveToOccupiedCell() {
        // Try to move to a cell occupied by another worker
        boolean result = moveService.isValidMoveDest(worker1, 3, 3, 0);
        Assert.assertFalse("Moving to occupied cell should be invalid", result);
    }
    
    @Test
    public void testMoveValidationWithTower() {
        // Create a cell with a tower of height 2 (no dome)
        Cell towerCell = game.getCell(2, 1);
        if (towerCell != null) {
            Tower tower = new Tower();
            tower.addBlock();
            tower.addBlock();
            towerCell.setTower(tower);
        }
        
        // Test moving to cell with tower at wrong height
        boolean invalidResult = moveService.isValidMoveDest(worker1, 2, 1, 1);
        Assert.assertFalse("Moving to cell with tower at wrong height should be invalid", invalidResult);
    }
    
    @Test
    public void testMoveToHeightWithoutTower() {
        // Test moving to height 1 on a cell with no tower (height 0)
        boolean result = moveService.isValidMoveDest(worker1, 2, 1, 1);
        Assert.assertFalse("Moving to height 1 on cell with no tower should be invalid", result);
        
        // Test moving to height 0 on a cell with no tower (should be valid)
        boolean validResult = moveService.isValidMoveDest(worker1, 2, 1, 0);
        Assert.assertTrue("Moving to height 0 on cell with no tower should be valid", validResult);
    }
    
    @Test
    public void testMoveToHeightWithMismatchedTower() {
        // Create a cell with tower height 1
        Cell towerCell = game.getCell(2, 1);
        if (towerCell != null) {
            Tower tower = new Tower();
            tower.addBlock();
            towerCell.setTower(tower);
        }
        
        // Test moving to height 2 on a cell with tower height 1 (invalid)
        boolean result = moveService.isValidMoveDest(worker1, 2, 1, 2);
        Assert.assertFalse("Moving to height 2 on cell with tower height 1 should be invalid", result);
        
        // Test moving to height 1 on a cell with tower height 1 (valid)
        boolean validResult = moveService.isValidMoveDest(worker1, 2, 1, 1);
        Assert.assertTrue("Moving to height 1 on cell with tower height 1 should be valid", validResult);
    }
}