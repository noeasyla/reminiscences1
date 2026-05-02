package com.memoryjournal.mediaservice.exception;

/**
 * Exception thrown when media file validation fails.
 * This exception indicates that a media file (image or video) does not meet
 * the required validation criteria such as format, size, dimensions, or duration.
 */
public class InvalidMediaException extends RuntimeException {

    /**
     * Constructs a new InvalidMediaException with the specified detail message.
     *
     * @param message the detail message
     */
    public InvalidMediaException(String message) {
        super(message);
    }

    /**
     * Constructs a new InvalidMediaException with the specified detail message and cause.
     *
     * @param message the detail message
     * @param cause the cause of the exception
     */
    public InvalidMediaException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs a new InvalidMediaException with the specified cause.
     *
     * @param cause the cause of the exception
     */
    public InvalidMediaException(Throwable cause) {
        super(cause);
    }
}