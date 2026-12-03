package edu.ie.bcsai.playlistmanager.playlist;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * The HTTP endpoints for playlists (/api/playlists). It only receives requests and returns responses;
 * the logic is in PlaylistService and errors are handled by GlobalExceptionHandler.
 */
@RestController
@RequestMapping("/api/playlists")
public class PlaylistController {

    private final PlaylistService playlistService;

    public PlaylistController(PlaylistService playlistService) {
        this.playlistService = playlistService;
    }

    // GET /api/playlists -> 200 + list of playlists
    @GetMapping
    public List<Playlist> getAll() {
        return playlistService.findAll();
    }

    // GET /api/playlists/1 -> 200 + playlist, or 404
    @GetMapping("/{id}")
    public ResponseEntity<Playlist> getById(@PathVariable Long id) {
        return ResponseEntity.ok(playlistService.findById(id));
    }

    // POST /api/playlists -> 201 Created + playlist + Location header, or 400 if the name is blank
    @PostMapping
    public ResponseEntity<Playlist> create(@RequestBody @Valid PlaylistRequest request) {
        Playlist playlist = playlistService.create(request);
        return ResponseEntity.created(URI.create("/api/playlists/" + playlist.getId())).body(playlist);
    }

    // PUT /api/playlists/1 -> 200 + updated playlist
    @PutMapping("/{id}")
    public ResponseEntity<Playlist> update(@PathVariable Long id, @RequestBody @Valid PlaylistRequest request) {
        return ResponseEntity.ok(playlistService.update(id, request));
    }

    // DELETE /api/playlists/1 -> 204 No Content
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        playlistService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // POST /api/playlists/1/songs/3 -> 200 + updated playlist (409 if the song is already there)
    @PostMapping("/{id}/songs/{songId}")
    public ResponseEntity<Playlist> addSong(@PathVariable Long id, @PathVariable Long songId) {
        return ResponseEntity.ok(playlistService.addSong(id, songId));
    }

    // DELETE /api/playlists/1/songs/3 -> 200 + updated playlist (400 if the song is not there)
    @DeleteMapping("/{id}/songs/{songId}")
    public ResponseEntity<Playlist> removeSong(@PathVariable Long id, @PathVariable Long songId) {
        return ResponseEntity.ok(playlistService.removeSong(id, songId));
    }
}