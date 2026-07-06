package com.santorini.exception;

/**
 * Exception thrown when game operations are attempted after game is over.
 */
public class GameOverException extends Exception {
    
    /**
     * Constructor with message.
     * @param message the detail message
     */
    public GameOverException(String message) {
        super(message);
    }
}
