package com.venturasecurities.easeapi.http.exception;

/**
 * Base exception class representing an EaseApi client exception.
 * 
 * Every specific EaseApi client exception is a subclass of this
 */
public class EaseApiException extends Exception {
    private final int code;

    /**
     * Initialize the exception with a message.
     */
    public EaseApiException(String message) {
        super(message);
        this.code = 0; // Default code if not provided
    }

    /**
     * Initialize the exception with a message and error code.
     */
    public EaseApiException(String message, int code) {
        super(message);
        this.code = code;
    }

    /**
     * Get the HTTP error code.
     */
    public int getCode() {
        return code;
    }
}
