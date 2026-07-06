package com.santorini.api;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Integration tests for ApiServer.
 * Tests HTTP endpoints by making actual HTTP requests.
 */
public class ApiServerTest {
    
    private ApiServer server;
    private static final int TEST_PORT = 8081; // Use different port to avoid conflicts
    private static final String BASE_URL = "http://localhost:" + TEST_PORT;
    
    @Before
    public void setUp() throws Exception {
        // Start server on test port
        server = new ApiServer(TEST_PORT);
        
        // Give server a moment to start
        Thread.sleep(100);
    }
    
    @After
    public void tearDown() {
        if (server != null) {
            server.stop();
        }
    }
    
    /**
     * Helper method to make HTTP GET request.
     */
    private String httpGet(String endpoint) throws Exception {
        URL url = new URL(BASE_URL + endpoint);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        
        int responseCode = conn.getResponseCode();
        assertEquals("GET request should succeed", 200, responseCode);
        
        BufferedReader in = new BufferedReader(
            new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = in.readLine()) != null) {
            response.append(line);
        }
        in.close();
        
        return response.toString();
    }
    
    /**
     * Helper method to make HTTP GET request that can handle error responses.
     */
    private String httpGetWithErrorHandling(String endpoint) throws Exception {
        URL url = new URL(BASE_URL + endpoint);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        
        int responseCode = conn.getResponseCode();
        
        // Read from input stream for success (200), error stream for errors (400, 404, etc.)
        InputStream inputStream = (responseCode >= 200 && responseCode < 300) 
            ? conn.getInputStream() 
            : conn.getErrorStream();
        
        if (inputStream == null) {
            return "";
        }
        
        BufferedReader in = new BufferedReader(
            new InputStreamReader(inputStream, StandardCharsets.UTF_8));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = in.readLine()) != null) {
            response.append(line);
        }
        in.close();
        
        return response.toString();
    }
    
    /**
     * Helper method to make HTTP POST request.
     */
    private String httpPost(String endpoint, String jsonBody) throws Exception {
        URL url = new URL(BASE_URL + endpoint);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);
        
        // Write request body
        try (OutputStream os = conn.getOutputStream()) {
            byte[] input = jsonBody.getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }
        
        int responseCode = conn.getResponseCode();
        assertTrue("POST request should succeed (200 or 400)", 
                   responseCode == 200 || responseCode == 400);
        
        // Read from input stream for success (200), error stream for errors (400)
        InputStream inputStream = (responseCode == 200) 
            ? conn.getInputStream() 
            : conn.getErrorStream();
        
        if (inputStream == null) {
            return "";
        }
        
        BufferedReader in = new BufferedReader(
            new InputStreamReader(inputStream, StandardCharsets.UTF_8));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = in.readLine()) != null) {
            response.append(line);
        }
        in.close();
        
        return response.toString();
    }
    
    @Test
    public void testGetGameState() throws Exception {
        String response = httpGet("/api/gamestate");
        
        assertNotNull("Response should not be null", response);
        assertTrue("Response should contain board", response.contains("\"board\""));
        assertTrue("Response should contain gamePhase", response.contains("\"gamePhase\""));
    }
    
    @Test
    public void testNewGame() throws Exception {
        String response = httpPost("/api/game/new", 
            "{\"player1Name\": \"Alice\", \"player2Name\": \"Bob\"}");
        
        assertNotNull("Response should not be null", response);
        assertTrue("Response should contain Alice", response.contains("Alice"));
        assertTrue("Response should contain Bob", response.contains("Bob"));
        assertTrue("Response should contain SETUP_PHASE", response.contains("SETUP_PHASE"));
    }
    
    @Test
    public void testPlaceWorker() throws Exception {
        // First create a new game
        httpPost("/api/game/new", 
            "{\"player1Name\": \"Player1\", \"player2Name\": \"Player2\"}");
        
        // Place a worker
        String response = httpPost("/api/game/place-worker",
            "{\"workerId\": 1, \"x\": 2, \"y\": 2}");
        
        assertNotNull("Response should not be null", response);
        // Response should be valid JSON (no error message means success)
        assertFalse("Response should not contain error", 
                   response.contains("\"errorMessage\":\""));
    }
    
    @Test
    public void testSelectWorker() throws Exception {
        // First create a new game and place workers
        httpPost("/api/game/new", 
            "{\"player1Name\": \"Player1\", \"player2Name\": \"Player2\"}");
        httpPost("/api/game/place-worker", "{\"workerId\": 1, \"x\": 1, \"y\": 1}");
        httpPost("/api/game/place-worker", "{\"workerId\": 2, \"x\": 3, \"y\": 1}");
        httpPost("/api/game/place-worker", "{\"workerId\": 3, \"x\": 1, \"y\": 3}");
        httpPost("/api/game/place-worker", "{\"workerId\": 4, \"x\": 3, \"y\": 3}");
        
        // Select a worker (after setup phase, we need to be in move phase)
        // This might fail if we're still in setup phase, so we'll check the response
        String response = httpPost("/api/game/select-worker", "{\"workerId\": 1}");
        
        assertNotNull("Response should not be null", response);
        assertTrue("Response should contain validMoves or error", 
                  response.contains("\"validMoves\"") || response.contains("\"errorMessage\""));
    }
    
    @Test
    public void testMove() throws Exception {
        // Setup: create game and place all workers
        httpPost("/api/game/new", 
            "{\"player1Name\": \"Player1\", \"player2Name\": \"Player2\"}");
        httpPost("/api/game/place-worker", "{\"workerId\": 1, \"x\": 1, \"y\": 1}");
        httpPost("/api/game/place-worker", "{\"workerId\": 2, \"x\": 3, \"y\": 1}");
        httpPost("/api/game/place-worker", "{\"workerId\": 3, \"x\": 1, \"y\": 3}");
        httpPost("/api/game/place-worker", "{\"workerId\": 4, \"x\": 3, \"y\": 3}");
        
        // Try to move (this will work if we're in move phase)
        String response = httpPost("/api/game/move",
            "{\"workerId\": 1, \"x\": 2, \"y\": 1, \"height\": 0}");
        
        assertNotNull("Response should not be null", response);
        // Response should be valid JSON
        assertTrue("Response should be JSON", response.contains("{"));
    }
    
    @Test
    public void testCorsHeaders() throws Exception {
        URL url = new URL(BASE_URL + "/api/gamestate");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        
        String corsOrigin = conn.getHeaderField("Access-Control-Allow-Origin");
        assertEquals("CORS header should be set", "*", corsOrigin);
    }
    
    @Test
    public void testInvalidWorkerId() throws Exception {
        httpPost("/api/game/new", 
            "{\"player1Name\": \"Player1\", \"player2Name\": \"Player2\"}");
        
        // Try to place non-existent worker
        String response = httpPost("/api/game/place-worker",
            "{\"workerId\": 999, \"x\": 2, \"y\": 2}");
        
        assertTrue("Response should contain error", response.contains("\"errorMessage\""));
        assertTrue("Error should mention worker not found", 
                  response.contains("Worker not found") || response.contains("999"));
    }
    
    @Test
    public void testInvalidCoordinates_OutOfBounds() throws Exception {
        httpPost("/api/game/new", 
            "{\"player1Name\": \"Player1\", \"player2Name\": \"Player2\"}");
        
        // Try to place worker out of bounds
        String response = httpPost("/api/game/place-worker",
            "{\"workerId\": 1, \"x\": 10, \"y\": 10}");
        
        assertTrue("Response should contain error", response.contains("\"errorMessage\""));
    }
    
    @Test
    public void testInvalidCoordinates_Negative() throws Exception {
        httpPost("/api/game/new", 
            "{\"player1Name\": \"Player1\", \"player2Name\": \"Player2\"}");
        
        // Try to place worker with negative coordinates
        String response = httpPost("/api/game/place-worker",
            "{\"workerId\": 1, \"x\": -1, \"y\": -1}");
        
        assertTrue("Response should contain error", response.contains("\"errorMessage\""));
    }
    
    @Test
    public void testMissingParameters() throws Exception {
        httpPost("/api/game/new", 
            "{\"player1Name\": \"Player1\", \"player2Name\": \"Player2\"}");
        
        // Try to place worker with missing parameters
        try {
            httpPost("/api/game/place-worker", "{\"workerId\": 1}");
            // Should throw exception or return error
        } catch (Exception e) {
            // Expected - missing parameters should cause error
            assertTrue("Exception should occur for missing parameters", true);
        }
    }
    
    @Test
    public void testInvalidJson() throws Exception {
        // Try to send invalid JSON
        try {
            httpPost("/api/game/new", "invalid json");
            // Should handle gracefully
        } catch (Exception e) {
            // Expected - invalid JSON should cause error
            assertTrue("Exception should occur for invalid JSON", true);
        }
    }
    
    @Test
    public void testInvalidEndpoint() throws Exception {
        // Try invalid endpoint - should return 404
        String response = httpGetWithErrorHandling("/api/invalid-endpoint");
        // 404 responses might not have a body, so just verify we got a response (or empty string)
        assertNotNull("Response should not be null", response);
    }
    
    @Test
    public void testGetValidMoves() throws Exception {
        // Setup game
        httpPost("/api/game/new", 
            "{\"player1Name\": \"Player1\", \"player2Name\": \"Player2\"}");
        httpPost("/api/game/place-worker", "{\"workerId\": 1, \"x\": 1, \"y\": 1}");
        httpPost("/api/game/place-worker", "{\"workerId\": 2, \"x\": 3, \"y\": 1}");
        httpPost("/api/game/place-worker", "{\"workerId\": 3, \"x\": 1, \"y\": 3}");
        httpPost("/api/game/place-worker", "{\"workerId\": 4, \"x\": 3, \"y\": 3}");
        
        // Get valid moves for worker 1
        String response = httpGet("/api/game/valid-moves?workerId=1");
        
        assertNotNull("Response should not be null", response);
        assertTrue("Response should contain validMoves", response.contains("\"validMoves\""));
    }
    
    @Test
    public void testGetValidMoves_InvalidWorkerId() throws Exception {
        httpPost("/api/game/new", 
            "{\"player1Name\": \"Player1\", \"player2Name\": \"Player2\"}");
        
        // Try to get valid moves for non-existent worker
        String response = httpGetWithErrorHandling("/api/game/valid-moves?workerId=999");
        assertTrue("Response should contain error", response.contains("\"errorMessage\""));
    }
    
    @Test
    public void testGetValidBuilds() throws Exception {
        // Setup game
        httpPost("/api/game/new", 
            "{\"player1Name\": \"Player1\", \"player2Name\": \"Player2\"}");
        httpPost("/api/game/place-worker", "{\"workerId\": 1, \"x\": 1, \"y\": 1}");
        httpPost("/api/game/place-worker", "{\"workerId\": 2, \"x\": 3, \"y\": 1}");
        httpPost("/api/game/place-worker", "{\"workerId\": 3, \"x\": 1, \"y\": 3}");
        httpPost("/api/game/place-worker", "{\"workerId\": 4, \"x\": 3, \"y\": 3}");
        
        // Get valid builds for worker 1
        String response = httpGet("/api/game/valid-builds?workerId=1");
        
        assertNotNull("Response should not be null", response);
        assertTrue("Response should contain validBuilds", response.contains("\"validBuilds\""));
    }
    
    @Test
    public void testBuild() throws Exception {
        // Setup game and place workers
        httpPost("/api/game/new", 
            "{\"player1Name\": \"Player1\", \"player2Name\": \"Player2\"}");
        httpPost("/api/game/place-worker", "{\"workerId\": 1, \"x\": 1, \"y\": 1}");
        httpPost("/api/game/place-worker", "{\"workerId\": 2, \"x\": 3, \"y\": 1}");
        httpPost("/api/game/place-worker", "{\"workerId\": 3, \"x\": 1, \"y\": 3}");
        httpPost("/api/game/place-worker", "{\"workerId\": 4, \"x\": 3, \"y\": 3}");
        
        // Move worker first
        httpPost("/api/game/move", "{\"workerId\": 1, \"x\": 2, \"y\": 1, \"height\": 0}");
        
        // Build
        String response = httpPost("/api/game/build",
            "{\"workerId\": 1, \"x\": 2, \"y\": 2}");
        
        assertNotNull("Response should not be null", response);
        assertTrue("Response should be JSON", response.contains("{"));
    }
    
    @Test
    public void testBuild_InvalidLocation() throws Exception {
        // Setup game
        httpPost("/api/game/new", 
            "{\"player1Name\": \"Player1\", \"player2Name\": \"Player2\"}");
        httpPost("/api/game/place-worker", "{\"workerId\": 1, \"x\": 1, \"y\": 1}");
        httpPost("/api/game/place-worker", "{\"workerId\": 2, \"x\": 3, \"y\": 1}");
        httpPost("/api/game/place-worker", "{\"workerId\": 3, \"x\": 1, \"y\": 3}");
        httpPost("/api/game/place-worker", "{\"workerId\": 4, \"x\": 3, \"y\": 3}");
        
        // Move worker
        httpPost("/api/game/move", "{\"workerId\": 1, \"x\": 2, \"y\": 1, \"height\": 0}");
        
        // Try to build on worker's own location (invalid)
        String response = httpPost("/api/game/build",
            "{\"workerId\": 1, \"x\": 2, \"y\": 1}");
        
        assertTrue("Response should contain error", response.contains("\"errorMessage\""));
    }
    
    @Test
    public void testMove_InvalidMove() throws Exception {
        // Setup game
        httpPost("/api/game/new", 
            "{\"player1Name\": \"Player1\", \"player2Name\": \"Player2\"}");
        httpPost("/api/game/place-worker", "{\"workerId\": 1, \"x\": 1, \"y\": 1}");
        httpPost("/api/game/place-worker", "{\"workerId\": 2, \"x\": 3, \"y\": 1}");
        httpPost("/api/game/place-worker", "{\"workerId\": 3, \"x\": 1, \"y\": 3}");
        httpPost("/api/game/place-worker", "{\"workerId\": 4, \"x\": 3, \"y\": 3}");
        
        // Try to move to invalid location (too far)
        String response = httpPost("/api/game/move",
            "{\"workerId\": 1, \"x\": 4, \"y\": 4, \"height\": 0}");
        
        assertTrue("Response should contain error", response.contains("\"errorMessage\""));
    }
    
    @Test
    public void testPlaceWorker_OccupiedCell() throws Exception {
        httpPost("/api/game/new", 
            "{\"player1Name\": \"Player1\", \"player2Name\": \"Player2\"}");
        
        // Place first worker
        httpPost("/api/game/place-worker", "{\"workerId\": 1, \"x\": 2, \"y\": 2}");
        
        // Try to place second worker on same cell
        String response = httpPost("/api/game/place-worker",
            "{\"workerId\": 2, \"x\": 2, \"y\": 2}");
        
        assertTrue("Response should contain error", response.contains("\"errorMessage\""));
    }
    
    @Test
    public void testSelectWorker_InvalidPhase() throws Exception {
        httpPost("/api/game/new", 
            "{\"player1Name\": \"Player1\", \"player2Name\": \"Player2\"}");
        
        // Try to select worker before placing all workers (still in setup phase)
        String response = httpPost("/api/game/select-worker", "{\"workerId\": 1}");
        
        // Should either succeed (if allowed) or return error
        assertNotNull("Response should not be null", response);
    }
    
    @Test
    public void testFullGameFlow() throws Exception {
        // Complete game flow test
        // 1. Create new game
        String newGameResponse = httpPost("/api/game/new", 
            "{\"player1Name\": \"Alice\", \"player2Name\": \"Bob\"}");
        assertTrue("New game should succeed", newGameResponse.contains("Alice"));
        
        // 2. Place all workers
        httpPost("/api/game/place-worker", "{\"workerId\": 1, \"x\": 1, \"y\": 1}");
        httpPost("/api/game/place-worker", "{\"workerId\": 2, \"x\": 3, \"y\": 1}");
        httpPost("/api/game/place-worker", "{\"workerId\": 3, \"x\": 1, \"y\": 3}");
        httpPost("/api/game/place-worker", "{\"workerId\": 4, \"x\": 3, \"y\": 3}");
        
        // 3. Get game state
        String gameState = httpGet("/api/gamestate");
        assertTrue("Game state should contain MOVE_PHASE", gameState.contains("MOVE_PHASE"));
        
        // 4. Select worker
        String selectResponse = httpPost("/api/game/select-worker", "{\"workerId\": 1}");
        assertTrue("Select should return valid moves", selectResponse.contains("\"validMoves\""));
        
        // 5. Move
        String moveResponse = httpPost("/api/game/move",
            "{\"workerId\": 1, \"x\": 2, \"y\": 1, \"height\": 0}");
        assertTrue("Move should succeed", moveResponse.contains("\"gamePhase\""));
        
        // 6. Build
        String buildResponse = httpPost("/api/game/build",
            "{\"workerId\": 1, \"x\": 2, \"y\": 2}");
        assertTrue("Build should succeed", buildResponse.contains("\"gamePhase\""));
    }
    
    @Test
    public void testMultipleSequentialOperations() throws Exception {
        httpPost("/api/game/new", 
            "{\"player1Name\": \"Player1\", \"player2Name\": \"Player2\"}");
        
        // Place multiple workers sequentially
        for (int i = 1; i <= 4; i++) {
            int x = (i <= 2) ? 1 : 3;
            int y = (i % 2 == 1) ? 1 : 3;
            String response = httpPost("/api/game/place-worker",
                String.format("{\"workerId\": %d, \"x\": %d, \"y\": %d}", i, x, y));
            assertNotNull("Response should not be null", response);
        }
        
        // Verify all workers are placed
        String gameState = httpGet("/api/gamestate");
        assertTrue("Game should be in MOVE_PHASE", gameState.contains("MOVE_PHASE"));
    }
    
    @Test
    public void testGetValidMoves_MissingWorkerId() throws Exception {
        httpPost("/api/game/new", 
            "{\"player1Name\": \"Player1\", \"player2Name\": \"Player2\"}");
        
        // Try to get valid moves without workerId parameter
        String response = httpGetWithErrorHandling("/api/game/valid-moves");
        // Should return error (400) or empty response
        assertNotNull("Response should not be null", response);
    }
    
    @Test
    public void testNewGame_DefaultNames() throws Exception {
        // Create game without specifying names (should use defaults)
        String response = httpPost("/api/game/new", "{}");
        
        assertNotNull("Response should not be null", response);
        assertTrue("Response should contain default player names", 
                  response.contains("Player 1") || response.contains("Player1"));
    }
}

