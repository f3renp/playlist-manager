package edu.ie.bcsai.playlistmanager.song;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * SERVES the HTTP calls for songs. Every method = one endpoint (URL + HTTP method).
 * @RestController: whatever a method returns is converted to JSON and sent back as the response body.
 * The controller only translates HTTP <-> Java; all the logic lives in SongService (Single Responsibility).
 */
@RestController
@RequestMapping("/api/songs")
public class SongController {

    private final SongService songService;

    public SongController(SongService songService) {
        this.songService = songService;
    }

    // GET /api/songs                          -> all songs
    // GET /api/songs?genre=ROCK&artist=queen&sort=title   (every parameter is optional)
    @GetMapping
    public List<Song> getAll(@RequestParam(name = "genre", required = false) Genre genre,
                             @RequestParam(name = "artist", required = false) String artist,
                             @RequestParam(name = "sort", required = false) String sort) {
        return songService.findAll(genre, artist, sort);       // 200 OK + JSON list
    }

    // GET /api/songs/3
    @GetMapping("/{id}")
    public Song getById(@PathVariable("id") Long id) {
        return songService.findById(id);                       // 200 OK, or 404 if it doesn't exist
    }

    // POST /api/songs   body: {"title": "...", "artist": "...", "genre": "POP", "durationSeconds": 200}
    @PostMapping
    public ResponseEntity<Song> create(@Valid @RequestBody SongRequest request) {
        Song song = songService.create(request);
        URI location = URI.create("/api/songs/" + song.getId());
        return ResponseEntity.created(location).body(song);   // 201 Created + Location header
    }

    // PUT /api/songs/3   body: same as POST
    @PutMapping("/{id}")
    public Song update(@PathVariable("id") Long id, @Valid @RequestBody SongRequest request) {
        return songService.update(id, request);                // 200 OK, 400 or 404
    }

    // DELETE /api/songs/3
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        songService.delete(id);
        return ResponseEntity.noContent().build();             // 204 No Content (no body)
    }
}
