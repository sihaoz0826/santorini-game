package com.santorini.api;

import com.santorini.controller.GameController;
import com.santorini.model.Game;
import com.santorini.model.Player;
import com.santorini.model.Worker;
import com.santorini.model.Cell;
import com.santorini.model.Tower;
import com.santorini.util.GameConstants;
import java.util.List;
import java.util.Arrays;

/**
 * Data transfer object for game state.
 * Converts Game model to JSON-serializable format for the frontend.
 * Following lab11 reference pattern with toString() for JSON serialization.
 */
public class GameState {
    
    private final CellDTO[] board;
    private final PlayerDTO currentPlayer;
    private final String gamePhase;
    private final PlayerDTO[] players;
    private final boolean isGameOver;
    private final PlayerDTO winner;
    private final Integer selectedWorkerId;
    private final int[][] validMoves;
    private final int[][] validBuilds;
    private final String errorMessage;
    
    private GameState(CellDTO[] board, PlayerDTO currentPlayer, String gamePhase,
                     PlayerDTO[] players, boolean isGameOver, PlayerDTO winner,
                     Integer selectedWorkerId, int[][] validMoves, int[][] validBuilds,
                     String errorMessage) {
        this.board = board;
        this.currentPlayer = currentPlayer;
        this.gamePhase = gamePhase;
        this.players = players;
        this.isGameOver = isGameOver;
        this.winner = winner;
        this.selectedWorkerId = selectedWorkerId;
        this.validMoves = validMoves;
        this.validBuilds = validBuilds;
        this.errorMessage = errorMessage;
    }
    
    /**
     * Factory method to create GameState from Game and GameController.
     * Following lab11 reference pattern.
     */
    public static GameState forGame(Game game, GameController controller) {
        // Convert board to flat array
        CellDTO[] boardCells = getBoardCells(game);
        
        // Get current player
        Player currentPlayerObj = controller.getCurrentPlayer();
        PlayerDTO currentPlayerDTO = currentPlayerObj != null 
            ? convertPlayer(currentPlayerObj) : null;
        
        // Get game phase
        String phase = game.getGamePhase().toString();
        
        // Convert all players
        List<Player> playerList = game.getPlayers();
        PlayerDTO[] playersArray = new PlayerDTO[playerList.size()];
        for (int i = 0; i < playerList.size(); i++) {
            playersArray[i] = convertPlayer(playerList.get(i));
        }
        
        // Get game over status
        boolean gameOver = controller.isGameOver();
        
        // Get winner
        Player winnerObj = controller.getWinner();
        PlayerDTO winnerDTO = winnerObj != null ? convertPlayer(winnerObj) : null;
        
        // Get selected worker (if any) - we'll track this in ApiServer
        Integer selectedWorkerId = null;
        
        // Get valid moves and builds for selected worker (if any)
        int[][] validMoves = new int[0][];
        int[][] validBuilds = new int[0][];
        
        // No error message by default
        String errorMessage = null;
        
        return new GameState(boardCells, currentPlayerDTO, phase, playersArray,
                           gameOver, winnerDTO, selectedWorkerId, validMoves,
                           validBuilds, errorMessage);
    }
    
    /**
     * Creates GameState with selected worker and valid actions.
     */
    public static GameState forGameWithSelection(Game game, GameController controller,
                                                 Worker selectedWorker) {
        GameState base = forGame(game, controller);
        
        if (selectedWorker == null) {
            return base;
        }
        
        // Get valid moves and builds for selected worker
        List<List<Integer>> movesList = controller.getValidMoves(selectedWorker);
        int[][] validMoves = new int[movesList.size()][];
        for (int i = 0; i < movesList.size(); i++) {
            List<Integer> move = movesList.get(i);
            validMoves[i] = new int[]{move.get(0), move.get(1), move.get(2)};
        }
        
        List<List<Integer>> buildsList = controller.getValidBuilds(selectedWorker);
        int[][] validBuilds = new int[buildsList.size()][];
        for (int i = 0; i < buildsList.size(); i++) {
            List<Integer> build = buildsList.get(i);
            validBuilds[i] = new int[]{build.get(0), build.get(1)};
        }
        
        return new GameState(base.board, base.currentPlayer, base.gamePhase,
                           base.players, base.isGameOver, base.winner,
                           selectedWorker.getWorkerId(), validMoves, validBuilds,
                           base.errorMessage);
    }
    
    /**
     * Creates GameState with error message.
     */
    public static GameState withError(Game game, GameController controller, String error) {
        GameState base = forGame(game, controller);
        return new GameState(base.board, base.currentPlayer, base.gamePhase,
                           base.players, base.isGameOver, base.winner,
                           base.selectedWorkerId, base.validMoves, base.validBuilds,
                           error);
    }
    
    /**
     * Converts the game board to a flat array of CellDTOs.
     */
    private static CellDTO[] getBoardCells(Game game) {
        CellDTO[] cells = new CellDTO[GameConstants.BOARD_SIZE * GameConstants.BOARD_SIZE];
        Cell[][] board = game.getBoard();
        
        for (int x = 0; x < GameConstants.BOARD_SIZE; x++) {
            for (int y = 0; y < GameConstants.BOARD_SIZE; y++) {
                Cell cell = board[x][y];
                cells[y * GameConstants.BOARD_SIZE + x] = convertCell(cell);
            }
        }
        
        return cells;
    }
    
    /**
     * Converts a Cell to CellDTO.
     */
    private static CellDTO convertCell(Cell cell) {
        int x = cell.getX();
        int y = cell.getY();
        int towerLevel = 0;
        boolean hasDome = false;
        WorkerDTO worker = null;
        
        Tower tower = cell.getTower();
        if (tower != null) {
            towerLevel = tower.getNumBlocks();
            hasDome = tower.hasDome();
        }
        
        Worker cellWorker = cell.getWorker();
        if (cellWorker != null) {
            worker = convertWorker(cellWorker);
        }
        
        return new CellDTO(x, y, towerLevel, hasDome, worker);
    }
    
    /**
     * Converts a Worker to WorkerDTO.
     */
    private static WorkerDTO convertWorker(Worker worker) {
        return new WorkerDTO(
            worker.getWorkerId(),
            worker.getPlayerId(),
            worker.getName(),
            worker.getX(),
            worker.getY(),
            worker.getHeight()
        );
    }
    
    /**
     * Converts a Player to PlayerDTO.
     */
    private static PlayerDTO convertPlayer(Player player) {
        List<Worker> workers = player.getWorkers();
        WorkerDTO[] workerDTOs = new WorkerDTO[workers.size()];
        for (int i = 0; i < workers.size(); i++) {
            workerDTOs[i] = convertWorker(workers.get(i));
        }
        
        return new PlayerDTO(
            player.getPlayerId(),
            player.getName(),
            workerDTOs
        );
    }
    
    /**
     * Serializes GameState to JSON string.
     * Following lab11 reference pattern using toString().
     */
    @Override
    public String toString() {
        StringBuilder json = new StringBuilder();
        json.append("{\n");
        
        // Board
        json.append("  \"board\": ");
        json.append(Arrays.toString(board));
        json.append(",\n");
        
        // Current player
        json.append("  \"currentPlayer\": ");
        if (currentPlayer != null) {
            json.append(currentPlayer.toString());
        } else {
            json.append("null");
        }
        json.append(",\n");
        
        // Game phase
        json.append("  \"gamePhase\": \"").append(gamePhase).append("\",\n");
        
        // Players
        json.append("  \"players\": ");
        json.append(Arrays.toString(players));
        json.append(",\n");
        
        // Is game over
        json.append("  \"isGameOver\": ").append(isGameOver).append(",\n");
        
        // Winner
        json.append("  \"winner\": ");
        if (winner != null) {
            json.append(winner.toString());
        } else {
            json.append("null");
        }
        json.append(",\n");
        
        // Selected worker ID
        json.append("  \"selectedWorkerId\": ");
        if (selectedWorkerId != null) {
            json.append(selectedWorkerId);
        } else {
            json.append("null");
        }
        json.append(",\n");
        
        // Valid moves
        json.append("  \"validMoves\": ");
        json.append(Arrays.deepToString(validMoves));
        json.append(",\n");
        
        // Valid builds
        json.append("  \"validBuilds\": ");
        json.append(Arrays.deepToString(validBuilds));
        json.append(",\n");
        
        // Error message
        json.append("  \"errorMessage\": ");
        if (errorMessage != null) {
            json.append("\"").append(escapeJson(errorMessage)).append("\"");
        } else {
            json.append("null");
        }
        json.append("\n");
        
        json.append("}");
        return json.toString();
    }
    
    /**
     * Escapes special characters in JSON strings.
     */
    private static String escapeJson(String str) {
        return str.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t");
    }
    
    /**
     * Data transfer object for a cell on the board.
     */
    static class CellDTO {
        private final int x;
        private final int y;
        private final int towerLevel;
        private final boolean hasDome;
        private final WorkerDTO worker;
        
        CellDTO(int x, int y, int towerLevel, boolean hasDome, WorkerDTO worker) {
            this.x = x;
            this.y = y;
            this.towerLevel = towerLevel;
            this.hasDome = hasDome;
            this.worker = worker;
        }
        
        @Override
        public String toString() {
            StringBuilder json = new StringBuilder();
            json.append("{\n");
            json.append("      \"x\": ").append(x).append(",\n");
            json.append("      \"y\": ").append(y).append(",\n");
            json.append("      \"towerLevel\": ").append(towerLevel).append(",\n");
            json.append("      \"hasDome\": ").append(hasDome).append(",\n");
            json.append("      \"worker\": ");
            if (worker != null) {
                json.append(worker.toString());
            } else {
                json.append("null");
            }
            json.append("\n    }");
            return json.toString();
        }
    }
    
    /**
     * Data transfer object for a worker.
     */
    static class WorkerDTO {
        private final int id;
        private final int playerId;
        private final String name;
        private final int x;
        private final int y;
        private final int height;
        
        WorkerDTO(int id, int playerId, String name, int x, int y, int height) {
            this.id = id;
            this.playerId = playerId;
            this.name = name;
            this.x = x;
            this.y = y;
            this.height = height;
        }
        
        @Override
        public String toString() {
            return String.format(
                "{\"id\": %d, \"playerId\": %d, \"name\": \"%s\", \"x\": %d, \"y\": %d, \"height\": %d}",
                id, playerId, escapeJson(name), x, y, height
            );
        }
        
        private static String escapeJson(String str) {
            return str.replace("\\", "\\\\")
                      .replace("\"", "\\\"")
                      .replace("\n", "\\n")
                      .replace("\r", "\\r")
                      .replace("\t", "\\t");
        }
    }
    
    /**
     * Data transfer object for a player.
     */
    static class PlayerDTO {
        private final Integer id;
        private final String name;
        private final WorkerDTO[] workers;
        
        PlayerDTO(Integer id, String name, WorkerDTO[] workers) {
            this.id = id;
            this.name = name;
            this.workers = workers;
        }
        
        @Override
        public String toString() {
            StringBuilder json = new StringBuilder();
            json.append("{\n");
            json.append("    \"id\": ").append(id).append(",\n");
            json.append("    \"name\": \"").append(escapeJson(name)).append("\",\n");
            json.append("    \"workers\": ");
            json.append(Arrays.toString(workers));
            json.append("\n  }");
            return json.toString();
        }
        
        private static String escapeJson(String str) {
            return str.replace("\\", "\\\\")
                      .replace("\"", "\\\"")
                      .replace("\n", "\\n")
                      .replace("\r", "\\r")
                      .replace("\t", "\\t");
        }
    }
}

