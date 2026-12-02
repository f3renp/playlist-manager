package edu.ie.bcsai.playlistmanager.song;

import edu.ie.bcsai.playlistmanager.common.NotFoundException;

/**
 * Thrown when a song id does not exist. Because it extends NotFoundException,
 * the GlobalExceptionHandler automatically turns it into a 404 (inheritance + polymorphism).
 */
public class SongNotFoundException extends NotFoundException {

    public SongNotFoundException(Long id) {
        super("Song with id " + id + " not found");
    }
}
