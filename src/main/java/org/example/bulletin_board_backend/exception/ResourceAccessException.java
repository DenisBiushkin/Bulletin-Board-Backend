package org.example.bulletin_board_backend.exception;

public abstract class ResourceAccessException extends RuntimeException {
    protected ResourceAccessException(String message) {
        super(message);
    }
}