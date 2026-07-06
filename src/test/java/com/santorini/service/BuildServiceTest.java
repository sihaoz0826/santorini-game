package com.santorini.service;

import com.santorini.model.*;
import com.santorini.exception.InvalidMoveException;
import org.junit.Before;
import org.junit.Test;
import org.junit.Assert;
import java.util.List;
import java.util.ArrayList;

/**
 * Unit tests for BuildService class.
 */
public class BuildServiceTest {
    
    private Game game;
    private BuildService buildService;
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
        buildService = new BuildService(game);
        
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
        game.setGamePhase(Game.GamePhase.BUILD_PHASE);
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
    public void testIsValidBuildDest_ValidBuild() {
        // Test a valid build - worker1 building adjacent to (2,2)
        boolean result = buildService.isValidBuildDest(worker1, 2, 1);
        Assert.assertTrue("Valid build should return true", result);
    }
    
    @Test
    public void testIsValidBuildDest_NullWorker() {
        // Test with null worker
        boolean result = buildService.isValidBuildDest(null, 2, 1);
        Assert.assertFalse("Null worker should return false", result);
    }
    
    @Test
    public void testIsValidBuildDest_NotAdjacent() {
        // Test build to non-adjacent cell
        boolean result = buildService.isValidBuildDest(worker1, 0, 0);
        Assert.assertFalse("Non-adjacent build should return false", result);
    }
    
    @Test
    public void testIsValidBuildDest_OutOfBounds() {
        // Test build outside board bounds
        boolean result = buildService.isValidBuildDest(worker1, 5, 5);
        Assert.assertFalse("Out of bounds build should return false", result);
    }
    
    @Test
    public void testIsValidBuildDest_NotWorkersTurn() {
        // Change to player2's turn
        game.setCurPlayerIdx(1);
        boolean result = buildService.isValidBuildDest(worker1, 2, 1);
        Assert.assertFalse("Not worker's turn should return false", result);
    }
    
    @Test
    public void testIsValidBuildDest_WrongGamePhase() {
        // Change game phase to MOVE_PHASE
        game.setGamePhase(Game.GamePhase.MOVE_PHASE);
        boolean result = buildService.isValidBuildDest(worker1, 2, 1);
        Assert.assertFalse("Wrong game phase should return false", result);
    }
    
    @Test
    public void testIsValidBuildDest_CellWithWorker() {
        // Try to build on a cell occupied by another worker
        boolean result = buildService.isValidBuildDest(worker1, 3, 3);
        Assert.assertFalse("Build on cell with worker should return false", result);
    }
    
    @Test
    public void testIsValidBuildDest_CellWithDome() {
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
        
        boolean result = buildService.isValidBuildDest(worker1, 2, 1);
        Assert.assertFalse("Build on cell with dome should return false", result);
    }
    
    @Test
    public void testIsValidBuildDest_WorkerNotOnBoard() {
        // Create a worker not placed on the board
        Worker offBoardWorker = new Worker(5, 1, "OffBoardWorker", -1, -1, 0);
        boolean result = buildService.isValidBuildDest(offBoardWorker, 2, 1);
        Assert.assertFalse("Worker not on board should return false", result);
    }
    
    @Test
    public void testExecuteBuild_ValidBuild() throws InvalidMoveException {
        // Execute a valid build
        buildService.executeBuild(worker1, 2, 1);
        
        // Verify tower was created and has one block
        Cell targetCell = game.getCell(2, 1);
        Assert.assertNotNull("Target cell should have a tower", targetCell.getTower());
        Assert.assertEquals("Tower should have 1 block", 1, targetCell.getTower().getNumBlocks());
        Assert.assertFalse("Tower should not have dome", targetCell.getTower().hasDome());
    }
    
    @Test
    public void testExecuteBuild_BuildOnExistingTower() throws InvalidMoveException {
        // Create a cell with existing tower
        Cell targetCell = game.getCell(2, 1);
        if (targetCell != null) {
            Tower existingTower = new Tower();
            existingTower.addBlock();
            targetCell.setTower(existingTower);
        }
        
        // Execute build on existing tower
        buildService.executeBuild(worker1, 2, 1);
        
        // Verify tower now has 2 blocks
        Assert.assertEquals("Tower should have 2 blocks", 2, targetCell.getTower().getNumBlocks());
    }
    
    @Test
    public void testExecuteBuild_BuildDome() throws InvalidMoveException {
        // Create a cell with tower that has 3 blocks
        Cell targetCell = game.getCell(2, 1);
        if (targetCell != null) {
            Tower tower = new Tower();
            tower.addBlock();
            tower.addBlock();
            tower.addBlock();
            targetCell.setTower(tower);
        }
        
        // Execute build to add dome
        buildService.executeBuild(worker1, 2, 1);
        
        // Verify tower now has dome
        Assert.assertTrue("Tower should have dome", targetCell.getTower().hasDome());
        Assert.assertEquals("Tower should still have 3 blocks", 3, targetCell.getTower().getNumBlocks());
    }
    
    @Test(expected = InvalidMoveException.class)
    public void testExecuteBuild_InvalidBuild() throws InvalidMoveException {
        // Try to execute an invalid build
        buildService.executeBuild(worker1, 0, 0);
    }
    
    @Test(expected = InvalidMoveException.class)
    public void testExecuteBuild_NullWorker() throws InvalidMoveException {
        // Try to execute build with null worker
        buildService.executeBuild(null, 2, 1);
    }
    
    @Test(expected = InvalidMoveException.class)
    public void testExecuteBuild_NonExistentCell() throws InvalidMoveException {
        // Try to build on non-existent cell
        buildService.executeBuild(worker1, 5, 5);
    }
    
    @Test(expected = InvalidMoveException.class)
    public void testExecuteBuild_OnCellWithDome() throws InvalidMoveException {
        // Create a cell with dome
        Cell cellWithDome = game.getCell(2, 1);
        if (cellWithDome != null) {
            Tower tower = new Tower();
            tower.addBlock();
            tower.addBlock();
            tower.addBlock();
            tower.addDome();
            cellWithDome.setTower(tower);
        }
        
        // Try to build on cell with dome
        buildService.executeBuild(worker1, 2, 1);
    }
    
    @Test
    public void testBuildSequence() throws InvalidMoveException {
        // Test building a complete tower from scratch
        Cell targetCell = game.getCell(2, 1);
        
        // Build first block
        buildService.executeBuild(worker1, 2, 1);
        Assert.assertEquals("First build should create 1 block", 1, targetCell.getTower().getNumBlocks());
        Assert.assertFalse("First build should not have dome", targetCell.getTower().hasDome());
        
        // Build second block
        buildService.executeBuild(worker1, 2, 1);
        Assert.assertEquals("Second build should have 2 blocks", 2, targetCell.getTower().getNumBlocks());
        Assert.assertFalse("Second build should not have dome", targetCell.getTower().hasDome());
        
        // Build third block
        buildService.executeBuild(worker1, 2, 1);
        Assert.assertEquals("Third build should have 3 blocks", 3, targetCell.getTower().getNumBlocks());
        Assert.assertFalse("Third build should not have dome", targetCell.getTower().hasDome());
        
        // Build dome
        buildService.executeBuild(worker1, 2, 1);
        Assert.assertEquals("Dome build should still have 3 blocks", 3, targetCell.getTower().getNumBlocks());
        Assert.assertTrue("Dome build should have dome", targetCell.getTower().hasDome());
    }
    
    @Test
    public void testBuildOnEmptyCell() throws InvalidMoveException {
        // Test building on completely empty cell
        Cell emptyCell = game.getCell(2, 1);
        Assert.assertNull("Cell should start with no tower", emptyCell.getTower());
        
        buildService.executeBuild(worker1, 2, 1);
        
        Assert.assertNotNull("Cell should now have tower", emptyCell.getTower());
        Assert.assertEquals("New tower should have 1 block", 1, emptyCell.getTower().getNumBlocks());
    }
    
    @Test
    public void testBuildValidationWithDifferentWorkers() {
        // Test that only current player's workers can build
        game.setCurPlayerIdx(1); // Player2's turn
        
        // Player1's worker should not be able to build
        boolean player1WorkerResult = buildService.isValidBuildDest(worker1, 2, 1);
        Assert.assertFalse("Player1's worker should not build during Player2's turn", player1WorkerResult);
        
        // Player2's worker should be able to build
        boolean player2WorkerResult = buildService.isValidBuildDest(worker3, 1, 2);
        Assert.assertTrue("Player2's worker should be able to build", player2WorkerResult);
    }
    
    @Test
    public void testBuildValidationWithAdjacentCells() {
        // Test building on all adjacent cells to worker1 at (2,2)
        // Adjacent cells should be: (1,1), (1,2), (1,3), (2,1), (2,3), (3,1), (3,2), (3,3)
        
        // Valid adjacent builds (excluding occupied cells)
        Assert.assertFalse("Build at (1,1) should be invalid (occupied by worker3)", buildService.isValidBuildDest(worker1, 1, 1));
        Assert.assertTrue("Build at (1,2) should be valid", buildService.isValidBuildDest(worker1, 1, 2));
        Assert.assertTrue("Build at (1,3) should be valid", buildService.isValidBuildDest(worker1, 1, 3));
        Assert.assertTrue("Build at (2,1) should be valid", buildService.isValidBuildDest(worker1, 2, 1));
        Assert.assertTrue("Build at (2,3) should be valid", buildService.isValidBuildDest(worker1, 2, 3));
        Assert.assertTrue("Build at (3,1) should be valid", buildService.isValidBuildDest(worker1, 3, 1));
        Assert.assertTrue("Build at (3,2) should be valid", buildService.isValidBuildDest(worker1, 3, 2));
        Assert.assertFalse("Build at (3,3) should be invalid (occupied by worker2)", buildService.isValidBuildDest(worker1, 3, 3));
        
        // Invalid non-adjacent builds
        Assert.assertFalse("Build at (0,0) should be invalid", buildService.isValidBuildDest(worker1, 0, 0));
        Assert.assertFalse("Build at (4,4) should be invalid", buildService.isValidBuildDest(worker1, 4, 4));
    }
    
    @Test
    public void testBuildValidationWithOccupiedCells() {
        // Test building on cells occupied by other workers
        Assert.assertFalse("Build on worker2's cell should be invalid", 
                          buildService.isValidBuildDest(worker1, 3, 3));
        Assert.assertFalse("Build on worker3's cell should be invalid", 
                          buildService.isValidBuildDest(worker1, 1, 1));
        Assert.assertFalse("Build on worker4's cell should be invalid", 
                          buildService.isValidBuildDest(worker1, 4, 4));
    }
    
    @Test
    public void testBuildValidationWithMaxHeightTower() {
        // Create a tower at maximum height (3 blocks + dome)
        Cell targetCell = game.getCell(2, 1);
        if (targetCell != null) {
            Tower maxTower = new Tower();
            maxTower.addBlock();
            maxTower.addBlock();
            maxTower.addBlock();
            maxTower.addDome();
            targetCell.setTower(maxTower);
        }
        
        // Should not be able to build on max height tower
        boolean result = buildService.isValidBuildDest(worker1, 2, 1);
        Assert.assertFalse("Build on max height tower should be invalid", result);
    }
    
    @Test
    public void testBuildValidationWithThreeBlockTower() {
        // Create a tower with 3 blocks (no dome)
        Cell targetCell = game.getCell(2, 1);
        if (targetCell != null) {
            Tower tower = new Tower();
            tower.addBlock();
            tower.addBlock();
            tower.addBlock();
            targetCell.setTower(tower);
        }
        
        // Should be able to build dome on 3-block tower
        boolean result = buildService.isValidBuildDest(worker1, 2, 1);
        Assert.assertTrue("Build dome on 3-block tower should be valid", result);
    }
    
    @Test
    public void testBuildValidationWithTwoBlockTower() {
        // Create a tower with 2 blocks
        Cell targetCell = game.getCell(2, 1);
        if (targetCell != null) {
            Tower tower = new Tower();
            tower.addBlock();
            tower.addBlock();
            targetCell.setTower(tower);
        }
        
        // Should be able to build block on 2-block tower
        boolean result = buildService.isValidBuildDest(worker1, 2, 1);
        Assert.assertTrue("Build block on 2-block tower should be valid", result);
    }
    
    @Test
    public void testBuildValidationWithOneBlockTower() {
        // Create a tower with 1 block
        Cell targetCell = game.getCell(2, 1);
        if (targetCell != null) {
            Tower tower = new Tower();
            tower.addBlock();
            targetCell.setTower(tower);
        }
        
        // Should be able to build block on 1-block tower
        boolean result = buildService.isValidBuildDest(worker1, 2, 1);
        Assert.assertTrue("Build block on 1-block tower should be valid", result);
    }
    
    @Test
    public void testBuildValidationWithEmptyTower() {
        // Create an empty tower
        Cell targetCell = game.getCell(2, 1);
        if (targetCell != null) {
            Tower tower = new Tower();
            targetCell.setTower(tower);
        }
        
        // Should be able to build block on empty tower
        boolean result = buildService.isValidBuildDest(worker1, 2, 1);
        Assert.assertTrue("Build block on empty tower should be valid", result);
    }
    
    @Test
    public void testBuildValidationWithNoTower() {
        // Test building on cell with no tower
        Cell targetCell = game.getCell(2, 1);
        Assert.assertNull("Cell should have no tower initially", targetCell.getTower());
        
        // Should be able to build on cell with no tower
        boolean result = buildService.isValidBuildDest(worker1, 2, 1);
        Assert.assertTrue("Build on cell with no tower should be valid", result);
    }
    
    @Test
    public void testBuildValidationWithSamePosition() {
        // Test building on the same position as the worker
        boolean result = buildService.isValidBuildDest(worker1, 2, 2);
        Assert.assertFalse("Building on same position should be invalid", result);
    }
    
    @Test
    public void testBuildValidationWithDistanceOne() {
        // Test that build validation correctly checks distance
        // Worker1 is at (2,2), so valid builds should be at distance 1
        
        // Valid distances (adjacent and not occupied)
        Assert.assertFalse("Build at (1,1) should be invalid (occupied by worker3)", buildService.isValidBuildDest(worker1, 1, 1));
        Assert.assertTrue("Build at (2,1) should be valid", buildService.isValidBuildDest(worker1, 2, 1));
        Assert.assertTrue("Build at (3,2) should be valid", buildService.isValidBuildDest(worker1, 3, 2));
        Assert.assertFalse("Build at (3,3) should be invalid (occupied by worker2)", buildService.isValidBuildDest(worker1, 3, 3));
        
        // Invalid distances (not adjacent)
        Assert.assertFalse("Build at (0,0) should be invalid", buildService.isValidBuildDest(worker1, 0, 0));
        Assert.assertFalse("Build at (4,4) should be invalid", buildService.isValidBuildDest(worker1, 4, 4));
    }
}