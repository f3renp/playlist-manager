package edu.ie.bcsai.playlistmanager.playlist;

import edu.ie.bcsai.playlistmanager.song.Song;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * A playlist stored in the database (one row of the PLAYLIST table).
 * A playlist HAS songs (composition). Songs are only added or removed through addSong() and removeSong().
 */
@Entity
public class Playlist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String description;
    private LocalDateTime createdAt;

    // EAGER: load the songs together with the playlist (open-in-view is off, so lazy loading would crash)
    @ManyToMany(fetch = FetchType.EAGER)
    private List<Song> songs = new ArrayList<>();

    // JPA needs an empty constructor to rebuild objects from the database. Nobody else should use it.
    protected Playlist() {
    }

    public Playlist(String name, String description) {
        this.name = name;
        this.description = description;
        this.createdAt = LocalDateTime.now();
    }

    public void update(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public void addSong(Song song) {
        if (songs.contains(song)) {
            throw new IllegalStateException("Song '" + song.getTitle() + "' is already in playlist '" + name + "'");
        }
        songs.add(song);
    }

    public void removeSong(Song song) {
        if (!songs.contains(song)) {
            throw new IllegalArgumentException("Song '" + song.getTitle() + "' is not in playlist '" + name + "'");
        }
        songs.remove(song);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // Defensive copy: whoever calls this can't change our list directly
    public List<Song> getSongs() {
        return new ArrayList<>(songs);
    }

    public int getSongCount() {
        return songs.size();
    }

    public int getTotalDurationSeconds() {
        int total = 0;
        for (Song song : songs) {
            total += song.getDurationSeconds();
        }
        return total;
    }

    /** 580 seconds -> "9:40" */
    public String getFormattedTotalDuration() {
        int totalSeconds = getTotalDurationSeconds();
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return minutes + ":" + String.format("%02d", seconds);
    }
}