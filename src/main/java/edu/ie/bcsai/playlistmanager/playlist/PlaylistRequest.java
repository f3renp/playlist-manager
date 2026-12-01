package edu.ie.bcsai.playlistmanager.playlist;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * The JSON body a client sends to create or edit a playlist (same idea as SongRequest).
 * Kept separate from Playlist so clients can't choose the id or the songs.
 *
 * Example JSON: { "name": "Gym", "description": "Songs to lift heavy things" }
 */
public class PlaylistRequest {

    @NotBlank(message = "name is required")
    @Size(max = 50, message = "name must be at most 50 characters")
    private String name;

    @Size(max = 200, message = "description must be at most 200 characters")
    private String description;

    // Empty constructor + setters are needed so Spring (Jackson) can build this object from JSON.
    public PlaylistRequest() {
    }

    public PlaylistRequest(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}