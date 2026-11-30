package edu.ie.bcsai.playlistmanager.song;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * The JSON body a client sends to create or edit a song (same idea as PersonForm in the prototype).
 * It is kept separate from Song so clients can't choose the id. @Valid in the controller checks these rules
 * and the GlobalExceptionHandler turns a broken rule into a 400 Bad Request.
 *
 * Example JSON: { "title": "Bohemian Rhapsody", "artist": "Queen", "genre": "ROCK", "durationSeconds": 354 }
 */
public class SongRequest {

    public static final int MAX_DURATION_SECONDS = 3600;

    @NotBlank(message = "title is required")
    @Size(max = 100)
    private String title;

    @NotBlank(message = "artist is required")
    @Size(max = 100)
    private String artist;

    @NotNull(message = "genre is required")
    private Genre genre;

    @Min(value = 1, message = "durationSeconds must be at least 1")
    @Max(value = MAX_DURATION_SECONDS, message = "durationSeconds must be at most 3600")
    private int durationSeconds;

    // Empty constructor + setters are needed so Spring (Jackson) can build this object from JSON.
    public SongRequest() {
    }

    public SongRequest(String title, String artist, Genre genre, int durationSeconds) {
        this.title = title;
        this.artist = artist;
        this.genre = genre;
        this.durationSeconds = durationSeconds;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getArtist() {
        return artist;
    }

    public void setArtist(String artist) {
        this.artist = artist;
    }

    public Genre getGenre() {
        return genre;
    }

    public void setGenre(Genre genre) {
        this.genre = genre;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(int durationSeconds) {
        this.durationSeconds = durationSeconds;
    }
}
