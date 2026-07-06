package com.santorini;

import com.santorini.controller.GameController;
import com.santorini.model.Game;
import com.santorini.model.Player;
import com.santorini.model.Worker;
import com.santorini.exception.GameOverException;
import com.santorini.exception.InvalidMoveException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Main application class for the Santorini game.
 * Provides a command-line interface for playing the game.
 */
public class App {
    
    private static Scanner scanner = new Scanner(System.in);
    private static GameController gameController;
    
    public static void main(String[] args) {
        System.out.println("=== Welcome to Santorini Game ===");
        System.out.println("A strategic board game where players build towers and move workers.");
        System.out.println();
        
        try {
            // Initialize the game
            Game game = new Game();
            gameController = new GameController(game);
            
            // Start the game
            startNewGame();
            
        } catch (Exception e) {
            System.err.println("An error occurred: " + e.getMessage());
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }
    
    /**
     * Starts a new game with two players.
     */
    private static void startNewGame() {
        System.out.println("Setting up a new game...");
        
        // Create players
        List<Player> players = createPlayers();
        
        // Start the game
        gameController.startGame(players);
        
        System.out.println("Game started! Let's begin with the setup phase.");
        System.out.println();
        
        // Play the game
        playGame();
    }
    
    /**
     * Creates two players for the game.
     * @return list of players
     */
    private static List<Player> createPlayers() {
        List<Player> players = new ArrayList<>();
        
        System.out.print("Enter name for Player 1: ");
        String player1Name = scanner.nextLine().trim();
        if (player1Name.isEmpty()) {
            player1Name = "Player 1";
        }
        
        System.out.print("Enter name for Player 2: ");
        String player2Name = scanner.nextLine().trim();
        if (player2Name.isEmpty()) {
            player2Name = "Player 2";
        }
        
        // Create players with workers
        Player player1 = new Player(1, player1Name);
        Player player2 = new Player(2, player2Name);
        
        // Add workers to each player
        player1.addWorker(new Worker(1, 1, "Worker A", -1, -1, 0));
        player1.addWorker(new Worker(2, 1, "Worker B", -1, -1, 0));
        player2.addWorker(new Worker(3, 2, "Worker C", -1, -1, 0));
        player2.addWorker(new Worker(4, 2, "Worker D", -1, -1, 0));
        
        players.add(player1);
        players.add(player2);
        
        System.out.println("Players created:");
        System.out.println("- " + player1.getName() + " (ID: " + player1.getPlayerId() + ")");
        System.out.println("- " + player2.getName() + " (ID: " + player2.getPlayerId() + ")");
        System.out.println();
        
        return players;
    }
    
    /**
     * Main game loop that handles the game phases.
     */
    private static void playGame() {
        while (gameController.getGamePhase() != Game.GamePhase.GAME_OVER) {
            try {
                switch (gameController.getGamePhase()) {
                    case SETUP_PHASE:
                        handleSetupPhase();
                        break;
                    case MOVE_PHASE:
                        handleMovePhase();
                        break;
                    case BUILD_PHASE:
                        handleBuildPhase();
                        break;
                    case GAME_OVER:
                        handleGameOver();
                        break;
                }
            } catch (GameOverException e) {
                System.out.println("Game over: " + e.getMessage());
                break;
            } catch (Exception e) {
                System.out.println("An error occurred: " + e.getMessage());
                break;
            }
        }
        
        // Ensure we handle game over even if we break out of the loop
        if (gameController.isGameOver()) {
            handleGameOver();
        }
    }
    
    /**
     * Handles the setup phase where players place their workers.
     */
    private static void handleSetupPhase() {
        Player currentPlayer = gameController.getCurrentPlayer();
        System.out.println("=== SETUP PHASE ===");
        System.out.println("Current player: " + currentPlayer.getName());
        System.out.println("Place your workers on the board.");
        System.out.println();
        
        // Get available workers for current player
        List<Worker> availableWorkers = getAvailableWorkers(currentPlayer);
        
        if (availableWorkers.isEmpty()) {
            System.out.println("All workers have been placed. Moving to next phase...");
            return;
        }
        
        // Display available workers
        System.out.println("Available workers:");
        for (int i = 0; i < availableWorkers.size(); i++) {
            Worker worker = availableWorkers.get(i);
            System.out.println((i + 1) + ". " + worker.getName() + " (ID: " + worker.getWorkerId() + ")");
        }
        
        // Get worker selection
        System.out.print("Select a worker to place (1-" + availableWorkers.size() + "): ");
        int workerIndex = getIntInput(1, availableWorkers.size()) - 1;
        Worker selectedWorker = availableWorkers.get(workerIndex);
        
        // Get placement coordinates
        System.out.print("Enter X coordinate (0-4): ");
        int x = getIntInput(0, 4);
        System.out.print("Enter Y coordinate (0-4): ");
        int y = getIntInput(0, 4);
        
        // Place the worker
        try {
            gameController.placeWorker(currentPlayer, selectedWorker, x, y);
            System.out.println("Worker " + selectedWorker.getName() + " placed at (" + x + ", " + y + ")");
        } catch (InvalidMoveException | GameOverException e) {
            if (e instanceof GameOverException) {
                System.out.println("Game over: " + e.getMessage());
            } else {
                System.out.println("Invalid placement: " + e.getMessage());
                System.out.println("Please try again.");
            }
        }
        System.out.println();
    }
    
    /**
     * Handles the move phase where players move their workers.
     */
    private static void handleMovePhase() {
        Player currentPlayer = gameController.getCurrentPlayer();
        System.out.println("=== MOVE PHASE ===");
        System.out.println("Current player: " + currentPlayer.getName());
        System.out.println("Turn: " + gameController.getTurnNumber());
        System.out.println();
        
        // Get workers for current player
        List<Worker> workers = getPlacedWorkers(currentPlayer);
        
        if (workers.isEmpty()) {
            System.out.println("No workers available to move.");
            return;
        }
        
        // Display workers
        System.out.println("Your workers:");
        for (int i = 0; i < workers.size(); i++) {
            Worker worker = workers.get(i);
            System.out.println((i + 1) + ". " + worker.getName() + 
                             " at (" + worker.getX() + ", " + worker.getY() + ", " + worker.getHeight() + ")");
        }
        
        // Get worker selection
        System.out.print("Select a worker to move (1-" + workers.size() + "): ");
        int workerIndex = getIntInput(1, workers.size()) - 1;
        Worker selectedWorker = workers.get(workerIndex);
        
        // Get valid moves
        List<List<Integer>> validMoves = gameController.getValidMoves(selectedWorker);
        
        if (validMoves.isEmpty()) {
            System.out.println("No valid moves available for this worker.");
            return;
        }
        
        // Display valid moves
        System.out.println("Valid moves for " + selectedWorker.getName() + ":");
        for (int i = 0; i < validMoves.size(); i++) {
            List<Integer> move = validMoves.get(i);
            System.out.println((i + 1) + ". (" + move.get(0) + ", " + move.get(1) + ", " + move.get(2) + ")");
        }
        
        // Get move selection
        System.out.print("Select a move (1-" + validMoves.size() + "): ");
        int moveIndex = getIntInput(1, validMoves.size()) - 1;
        List<Integer> selectedMove = validMoves.get(moveIndex);
        
        // Execute the move
        try {
            gameController.executeMove(selectedWorker, selectedMove.get(0), selectedMove.get(1), selectedMove.get(2));
            System.out.println("Worker " + selectedWorker.getName() + " moved to (" + 
                             selectedMove.get(0) + ", " + selectedMove.get(1) + ", " + selectedMove.get(2) + ")");
        } catch (InvalidMoveException | GameOverException e) {
            if (e instanceof GameOverException) {
                System.out.println("Game over: " + e.getMessage());
            } else {
                System.out.println("Invalid move: " + e.getMessage());
                System.out.println("Please try again.");
            }
        }
        System.out.println();
    }
    
    /**
     * Handles the build phase where players build towers.
     */
    private static void handleBuildPhase() throws GameOverException {
        Player currentPlayer = gameController.getCurrentPlayer();
        System.out.println("=== BUILD PHASE ===");
        System.out.println("Current player: " + currentPlayer.getName());
        System.out.println();
        
        // Get workers for current player
        List<Worker> workers = getPlacedWorkers(currentPlayer);
        
        if (workers.isEmpty()) {
            System.out.println("No workers available to build.");
            return;
        }
        
        // Display workers
        System.out.println("Your workers:");
        for (int i = 0; i < workers.size(); i++) {
            Worker worker = workers.get(i);
            System.out.println((i + 1) + ". " + worker.getName() + 
                             " at (" + worker.getX() + ", " + worker.getY() + ", " + worker.getHeight() + ")");
        }
        
        // Get worker selection
        System.out.print("Select a worker to build with (1-" + workers.size() + "): ");
        int workerIndex = getIntInput(1, workers.size()) - 1;
        Worker selectedWorker = workers.get(workerIndex);
        
        // Get valid builds
        List<List<Integer>> validBuilds = gameController.getValidBuilds(selectedWorker);
        
        if (validBuilds.isEmpty()) {
            System.out.println("No valid builds available for this worker.");
            return;
        }
        
        // Display valid builds
        System.out.println("Valid build locations for " + selectedWorker.getName() + ":");
        for (int i = 0; i < validBuilds.size(); i++) {
            List<Integer> build = validBuilds.get(i);
            System.out.println((i + 1) + ". (" + build.get(0) + ", " + build.get(1) + ")");
        }
        
        // Get build selection
        System.out.print("Select a build location (1-" + validBuilds.size() + "): ");
        int buildIndex = getIntInput(1, validBuilds.size()) - 1;
        List<Integer> selectedBuild = validBuilds.get(buildIndex);
        
        // Execute the build
        try {
            gameController.executeBuild(selectedWorker, selectedBuild.get(0), selectedBuild.get(1));
            System.out.println("Built at (" + selectedBuild.get(0) + ", " + selectedBuild.get(1) + ")");
        } catch (InvalidMoveException | GameOverException e) {
            if (e instanceof GameOverException) {
                System.out.println("Game over: " + e.getMessage());
                // throw e; // Re-throw to be handled by the main game loop
            } else {
                System.out.println("Invalid build: " + e.getMessage());
                System.out.println("Please try again.");
            }
        }
        System.out.println();
    }
    
    /**
     * Handles the game over state.
     */
    private static void handleGameOver() {
        System.out.println("=== GAME OVER ===");
        Player winner = gameController.getWinner();
        if (winner != null) {
            System.out.println("Congratulations! " + winner.getName() + " wins!");
        } else {
            System.out.println("Game ended without a winner.");
        }
        System.out.println();
        System.out.println("Thank you for playing Santorini!");
    }
    
    /**
     * Gets available workers for a player (workers not yet placed).
     * @param player the player
     * @return list of available workers
     */
    private static List<Worker> getAvailableWorkers(Player player) {
        List<Worker> available = new ArrayList<>();
        for (Worker worker : player.getWorkers()) {
            if (worker.getX() == -1 && worker.getY() == -1) {
                available.add(worker);
            }
        }
        return available;
    }
    
    /**
     * Gets placed workers for a player (workers that have been placed on the board).
     * @param player the player
     * @return list of placed workers
     */
    private static List<Worker> getPlacedWorkers(Player player) {
        List<Worker> placed = new ArrayList<>();
        for (Worker worker : player.getWorkers()) {
            if (worker.getX() != -1 && worker.getY() != -1) {
                placed.add(worker);
            }
        }
        return placed;
    }
    
    /**
     * Gets integer input from the user within a specified range.
     * @param min minimum value (inclusive)
     * @param max maximum value (inclusive)
     * @return the integer input
     */
    private static int getIntInput(int min, int max) {
        while (true) {
            try {
                String input = scanner.nextLine().trim();
                int value = Integer.parseInt(input);
                if (value >= min && value <= max) {
                    return value;
                } else {
                    System.out.print("Please enter a number between " + min + " and " + max + ": ");
                }
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid number: ");
            }
        }
    }
}