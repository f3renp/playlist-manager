package edu.ie.bcsai.playlistmanager.song;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.util.Objects;

/**
 * A song stored in the database (one row of the SONG table).
 * SHARED CLASS: both the songs part and the playlists part use it, so don't change it without telling your partner.
 *
 * Encapsulation: fields are private, there is no setter for the id, and changes go through update().
 * Every public getter becomes a field of the JSON, so getFormattedDuration() appears as "formattedDuration".
 */
@Entity
public class Song {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String artist;

    @Enumerated(EnumType.STRING)   // store "ROCK" instead of a number in the database
    private Genre genre;

    private int durationSeconds;

    // JPA needs an empty constructor to rebuild objects from the database. Nobody else should use it.
    protected Song() {
    }

    public Song(String title, String artist, Genre genre, int durationSeconds) {
        this.title = title;
        this.artist = artist;
        this.genre = genre;
        this.durationSeconds = durationSeconds;
    }

    public void update(String title, String artist, Genre genre, int durationSeconds) {
        this.title = title;
        this.artist = artist;
        this.genre = genre;
        this.durationSeconds = durationSeconds;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getArtist() {
        return artist;
    }

    public Genre getGenre() {
        return genre;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    /** 225 seconds -> "3:45" */
    public String getFormattedDuration() {
        int minutes = durationSeconds / 60;
        int seconds = durationSeconds % 60;
        return minutes + ":" + String.format("%02d", seconds);
    }

    // Two Song objects are the same song if they have the same database id (Session 15: equals + hashCode).
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Song other)) {
            return false;
        }
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Song{id=" + id + ", title='" + title + "', artist='" + artist + "', genre=" + genre
                + ", duration=" + getFormattedDuration() + "}";
    }
}
