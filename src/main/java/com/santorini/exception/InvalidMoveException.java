package com.santorini.exception;

/**
 * Exception thrown when an invalid move is attempted.
 */
public class InvalidMoveException extends Exception {
    
    /**
     * Constructor for InvalidMoveException with a message.
     * @param message the error message
     */
    public InvalidMoveException(String message) {
        super(message);
    }
    
    /**
     * Constructor for InvalidMoveException with a message and cause.
     * @param message the error message
     * @param cause the cause of the exception
     */
    public InvalidMoveException(String message, Throwable cause) {
        super(message, cause);
    }
}
