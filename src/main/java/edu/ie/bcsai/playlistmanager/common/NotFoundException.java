package edu.ie.bcsai.playlistmanager.common;

/**
 * Parent of every "this thing does not exist" error (SongNotFoundException, PlaylistNotFoundException).
 * Abstract (Session 16) because nobody should throw a generic NotFoundException: always a specific one.
 * Unchecked (extends RuntimeException, Session 20) so services don't need "throws" everywhere.
 * The GlobalExceptionHandler catches this parent type, so every subclass becomes a 404 (polymorphism, Session 15).
 */
public abstract class NotFoundException extends RuntimeException {

    protected NotFoundException(String message) {
        super(message);
    }
}
