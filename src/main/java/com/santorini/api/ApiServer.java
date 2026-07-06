package com.santorini.api;

import com.santorini.controller.GameController;
import com.santorini.model.Game;
import com.santorini.model.Player;
import com.santorini.model.Worker;
import com.santorini.exception.GameOverException;
import com.santorini.exception.InvalidMoveException;
import fi.iki.elonen.NanoHTTPD;
import java.io.IOException;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;

/**
 * HTTP API server for the Santorini game.
 * Extends NanoHTTPD following lab11 reference pattern.
 * Provides REST endpoints for game operations.
 */
public class ApiServer extends NanoHTTPD {
    
    private Game game;
    private GameController controller;
    private Worker selectedWorker;
    
    /**
     * Main method to start the server.
     */
    public static void main(String[] args) {
        try {
            new ApiServer();
        } catch (IOException ioe) {
            System.err.println("Couldn't start server:\n" + ioe);
        }
    }
    
    /**
     * Constructor - starts the server on port 8080.
     * @throws IOException if server cannot start
     */
    public ApiServer() throws IOException {
        this(8080);
    }
    
    /**
     * Constructor - starts the server on specified port.
     * @param port the port to start the server on
     * @throws IOException if server cannot start
     */
    public ApiServer(int port) throws IOException {
        super(port);
        
        // Initialize with a new game
        this.game = new Game();
        this.controller = new GameController(game);
        this.selectedWorker = null;
        
        start(NanoHTTPD.SOCKET_READ_TIMEOUT, false);
        System.out.println("\nSantorini API Server running on http://localhost:" + port + "\n");
    }
    
    /**
     * Handles HTTP requests and routes to appropriate endpoints.
     * Following lab11 reference pattern.
     */
    @Override
    public Response serve(IHTTPSession session) {
        String uri = session.getUri();
        Method method = session.getMethod();
        Map<String, String> params = session.getParms();
        
        // Add CORS headers
        Response response;
        
        try {
            // Route requests
            if (uri.equals("/api/gamestate") && method == Method.GET) {
                response = handleGetGameState();
            } else if (uri.equals("/api/game/new") && method == Method.POST) {
                response = handleNewGame(session);
            } else if (uri.equals("/api/game/place-worker") && method == Method.POST) {
                response = handlePlaceWorker(session);
            } else if (uri.equals("/api/game/select-worker") && method == Method.POST) {
                response = handleSelectWorker(session);
            } else if (uri.equals("/api/game/move") && method == Method.POST) {
                response = handleMove(session);
            } else if (uri.equals("/api/game/build") && method == Method.POST) {
                response = handleBuild(session);
            } else if (uri.equals("/api/game/valid-moves") && method == Method.GET) {
                response = handleGetValidMoves(params);
            } else if (uri.equals("/api/game/valid-builds") && method == Method.GET) {
                response = handleGetValidBuilds(params);
            } else {
                response = newFixedLengthResponse(Response.Status.NOT_FOUND, 
                    MIME_PLAINTEXT, "Not Found");
            }
        } catch (Exception e) {
            response = handleError(e);
        }
        
        // Add CORS headers to response
        response.addHeader("Access-Control-Allow-Origin", "*");
        response.addHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        response.addHeader("Access-Control-Allow-Headers", "Content-Type");
        
        return response;
    }
    
    /**
     * GET /api/gamestate - Returns current game state.
     */
    private Response handleGetGameState() {
        GameState gameState;
        if (selectedWorker != null) {
            gameState = GameState.forGameWithSelection(game, controller, selectedWorker);
        } else {
            gameState = GameState.forGame(game, controller);
        }
        return newFixedLengthResponse(Response.Status.OK, "application/json", 
            gameState.toString());
    }
    
    /**
     * POST /api/game/new - Starts a new game.
     */
    private Response handleNewGame(IHTTPSession session) throws IOException {
        Map<String, String> body = parseRequestBody(session);
        
        String player1Name = body.getOrDefault("player1Name", "Player 1");
        String player2Name = body.getOrDefault("player2Name", "Player 2");
        
        // Create new game
        this.game = new Game();
        this.controller = new GameController(game);
        this.selectedWorker = null;
        
        // Create players with workers
        List<Player> players = new ArrayList<>();
        Player player1 = new Player(1, player1Name);
        Player player2 = new Player(2, player2Name);
        
        player1.addWorker(new Worker(1, 1, "Worker A", -1, -1, 0));
        player1.addWorker(new Worker(2, 1, "Worker B", -1, -1, 0));
        player2.addWorker(new Worker(3, 2, "Worker C", -1, -1, 0));
        player2.addWorker(new Worker(4, 2, "Worker D", -1, -1, 0));
        
        players.add(player1);
        players.add(player2);
        
        // Start the game
        controller.startGame(players);
        
        GameState gameState = GameState.forGame(game, controller);
        return newFixedLengthResponse(Response.Status.OK, "application/json", 
            gameState.toString());
    }
    
    /**
     * POST /api/game/place-worker - Places a worker during setup phase.
     */
    private Response handlePlaceWorker(IHTTPSession session) throws IOException {
        Map<String, String> body = parseRequestBody(session);
        
        int workerId = Integer.parseInt(body.get("workerId"));
        int x = Integer.parseInt(body.get("x"));
        int y = Integer.parseInt(body.get("y"));
        
        // Find worker
        Worker worker = findWorkerById(workerId);
        if (worker == null) {
            return errorResponse("Worker not found: " + workerId);
        }
        
        // Find player
        Player player = findPlayerByWorkerId(workerId);
        if (player == null) {
            return errorResponse("Player not found for worker: " + workerId);
        }
        
        try {
            controller.placeWorker(player, worker, x, y);
            GameState gameState = GameState.forGame(game, controller);
            return newFixedLengthResponse(Response.Status.OK, "application/json", 
                gameState.toString());
        } catch (InvalidMoveException | GameOverException e) {
            return errorResponse(e.getMessage());
        }
    }
    
    /**
     * POST /api/game/select-worker - Selects a worker for move/build actions.
     */
    private Response handleSelectWorker(IHTTPSession session) throws IOException {
        Map<String, String> body = parseRequestBody(session);
        
        int workerId = Integer.parseInt(body.get("workerId"));
        
        // Find worker
        Worker worker = findWorkerById(workerId);
        if (worker == null) {
            return errorResponse("Worker not found: " + workerId);
        }
        
        this.selectedWorker = worker;
        worker.setSelected(true);
        
        GameState gameState = GameState.forGameWithSelection(game, controller, worker);
        return newFixedLengthResponse(Response.Status.OK, "application/json", 
            gameState.toString());
    }
    
    /**
     * POST /api/game/move - Executes a move action.
     */
    private Response handleMove(IHTTPSession session) throws IOException {
        Map<String, String> body = parseRequestBody(session);
        
        int workerId = Integer.parseInt(body.get("workerId"));
        int x = Integer.parseInt(body.get("x"));
        int y = Integer.parseInt(body.get("y"));
        int height = Integer.parseInt(body.get("height"));
        
        // Find worker
        Worker worker = findWorkerById(workerId);
        if (worker == null) {
            return errorResponse("Worker not found: " + workerId);
        }
        
        try {
            controller.executeMove(worker, x, y, height);
            // Keep worker selected after move so valid builds are available in BUILD_PHASE
            this.selectedWorker = worker;
            worker.setSelected(true);
            GameState gameState = GameState.forGameWithSelection(game, controller, worker);
            return newFixedLengthResponse(Response.Status.OK, "application/json", 
                gameState.toString());
        } catch (InvalidMoveException | GameOverException e) {
            return errorResponse(e.getMessage());
        }
    }
    
    /**
     * POST /api/game/build - Executes a build action.
     */
    private Response handleBuild(IHTTPSession session) throws IOException {
        Map<String, String> body = parseRequestBody(session);
        
        int workerId = Integer.parseInt(body.get("workerId"));
        int x = Integer.parseInt(body.get("x"));
        int y = Integer.parseInt(body.get("y"));
        
        // Find worker
        Worker worker = findWorkerById(workerId);
        if (worker == null) {
            return errorResponse("Worker not found: " + workerId);
        }
        
        try {
            controller.executeBuild(worker, x, y);
            this.selectedWorker = null; // Clear selection after build
            GameState gameState = GameState.forGame(game, controller);
            return newFixedLengthResponse(Response.Status.OK, "application/json", 
                gameState.toString());
        } catch (InvalidMoveException | GameOverException e) {
            return errorResponse(e.getMessage());
        }
    }
    
    /**
     * GET /api/game/valid-moves?workerId=X - Gets valid moves for a worker.
     */
    private Response handleGetValidMoves(Map<String, String> params) {
        int workerId = Integer.parseInt(params.get("workerId"));
        
        Worker worker = findWorkerById(workerId);
        if (worker == null) {
            return errorResponse("Worker not found: " + workerId);
        }
        
        List<List<Integer>> validMoves = controller.getValidMoves(worker);
        int[][] movesArray = new int[validMoves.size()][];
        for (int i = 0; i < validMoves.size(); i++) {
            List<Integer> move = validMoves.get(i);
            movesArray[i] = new int[]{move.get(0), move.get(1), move.get(2)};
        }
        
        String json = "{\"validMoves\": " + java.util.Arrays.deepToString(movesArray) + "}";
        return newFixedLengthResponse(Response.Status.OK, "application/json", json);
    }
    
    /**
     * GET /api/game/valid-builds?workerId=X - Gets valid builds for a worker.
     */
    private Response handleGetValidBuilds(Map<String, String> params) {
        int workerId = Integer.parseInt(params.get("workerId"));
        
        Worker worker = findWorkerById(workerId);
        if (worker == null) {
            return errorResponse("Worker not found: " + workerId);
        }
        
        List<List<Integer>> validBuilds = controller.getValidBuilds(worker);
        int[][] buildsArray = new int[validBuilds.size()][];
        for (int i = 0; i < validBuilds.size(); i++) {
            List<Integer> build = validBuilds.get(i);
            buildsArray[i] = new int[]{build.get(0), build.get(1)};
        }
        
        String json = "{\"validBuilds\": " + java.util.Arrays.deepToString(buildsArray) + "}";
        return newFixedLengthResponse(Response.Status.OK, "application/json", json);
    }
    
    /**
     * Parses JSON request body into a Map.
     */
    private Map<String, String> parseRequestBody(IHTTPSession session) throws IOException {
        Map<String, String> body = new HashMap<>();
        
        // Read request body
        int contentLength = Integer.parseInt(session.getHeaders().get("content-length"));
        byte[] buffer = new byte[contentLength];
        session.getInputStream().read(buffer, 0, contentLength);
        String bodyString = new String(buffer);
        
        // Simple JSON parsing (assuming simple key-value pairs)
        // For production, consider using a JSON library
        bodyString = bodyString.trim().replace("{", "").replace("}", "");
        String[] pairs = bodyString.split(",");
        for (String pair : pairs) {
            String[] keyValue = pair.split(":");
            if (keyValue.length == 2) {
                String key = keyValue[0].trim().replace("\"", "");
                String value = keyValue[1].trim().replace("\"", "");
                body.put(key, value);
            }
        }
        
        return body;
    }
    
    /**
     * Finds a worker by ID across all players.
     */
    private Worker findWorkerById(int workerId) {
        for (Player player : game.getPlayers()) {
            for (Worker worker : player.getWorkers()) {
                if (worker.getWorkerId() == workerId) {
                    return worker;
                }
            }
        }
        return null;
    }
    
    /**
     * Finds a player by worker ID.
     */
    private Player findPlayerByWorkerId(int workerId) {
        for (Player player : game.getPlayers()) {
            for (Worker worker : player.getWorkers()) {
                if (worker.getWorkerId() == workerId) {
                    return player;
                }
            }
        }
        return null;
    }
    
    /**
     * Creates an error response with JSON format.
     */
    private Response errorResponse(String errorMessage) {
        GameState errorState = GameState.withError(game, controller, errorMessage);
        return newFixedLengthResponse(Response.Status.BAD_REQUEST, "application/json", 
            errorState.toString());
    }
    
    /**
     * Handles exceptions and returns error response.
     */
    private Response handleError(Exception e) {
        String errorMsg = e.getMessage() != null ? e.getMessage() : "Internal server error";
        return errorResponse(errorMsg);
    }
}

