package edu.ie.bcsai.playlistmanager.playlist;

import edu.ie.bcsai.playlistmanager.common.NotFoundException;

/**
 * Thrown when a playlist id does not exist. Because it extends NotFoundException,
 * the GlobalExceptionHandler turns it into a 404 Not Found.
 */
public class PlaylistNotFoundException extends NotFoundException {

    public PlaylistNotFoundException(Long id) {
        super("Playlist with id " + id + " not found");
    }
}