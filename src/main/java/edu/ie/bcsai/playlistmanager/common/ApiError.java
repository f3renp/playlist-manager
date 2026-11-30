package edu.ie.bcsai.playlistmanager.common;

import java.time.LocalDateTime;

/**
 * The JSON body sent back whenever something goes wrong. Immutable (Session 11): final class, private final fields, no setters.
 * Example: { "status": 404, "error": "Not Found", "message": "Song with id 99 not found", "timestamp": "2026-12-02T10:15:30" }
 */
public final class ApiError {

    private final int status;
    private final String error;
    private final String message;
    private final LocalDateTime timestamp;

    public ApiError(int status, String error, String message) {
        this.status = status;
        this.error = error;
        this.message = message;
        this.timestamp = LocalDateTime.now();
    }

    public int getStatus() {
        return status;
    }

    public String getError() {
        return error;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}
