package edu.ie.bcsai.playlistmanager.song;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * The business logic for songs: the real implementation of the SongService contract.
 * Package-private class (no "public", Session 12): other packages only see the SongService interface.
 * @Service tells Spring to create one object of this class and inject it wherever a SongService is needed
 * (e.g. into Athul's PlaylistServiceImpl).
 */
@Service
class SongServiceImpl implements SongService {

    private final SongRepository songRepository;

    // Dependency injection through the constructor: Spring passes the repository in.
    SongServiceImpl(SongRepository songRepository) {
        this.songRepository = songRepository;
    }

    @Override
    public List<Song> findAll(Genre genre, String artist, String sortBy) {
        // Copy into our own list so we can remove and sort freely.
        List<Song> songs = new ArrayList<>(songRepository.findAll());

        // Filters: removeIf receives a lambda (a Predicate) that says which songs to throw away.
        if (genre != null) {
            songs.removeIf(song -> song.getGenre() != genre);
        }
        if (artist != null && !artist.isBlank()) {
            String text = artist.toLowerCase();   // effectively final -> the lambda can capture it
            songs.removeIf(song -> !song.getArtist().toLowerCase().contains(text));
        }

        // Sorting: sort receives a lambda (a Comparator) that compares two songs.
        if (sortBy != null) {
            if (sortBy.equals("title")) {
                songs.sort((a, b) -> a.getTitle().compareToIgnoreCase(b.getTitle()));
            } else if (sortBy.equals("artist")) {
                songs.sort((a, b) -> a.getArtist().compareToIgnoreCase(b.getArtist()));
            } else if (sortBy.equals("duration")) {
                songs.sort((a, b) -> Integer.compare(a.getDurationSeconds(), b.getDurationSeconds()));
            } else {
                throw new IllegalArgumentException("sort must be 'title', 'artist' or 'duration'");   // -> 400
            }
        }
        return songs;
    }

    @Override
    public Song findById(Long id) {
        // findById returns an Optional: either the song, or "empty". orElseThrow runs the lambda only if it's empty.
        return songRepository.findById(id)
                .orElseThrow(() -> new SongNotFoundException(id));
    }

    @Override
    public Song create(SongRequest request) {
        Song song = new Song(request.getTitle(), request.getArtist(),
                request.getGenre(), request.getDurationSeconds());
        return songRepository.save(song);   // save() returns the song with its new id
    }

    @Override
    public Song update(Long id, SongRequest request) {
        Song song = findById(id);           // throws 404 if it doesn't exist
        song.update(request.getTitle(), request.getArtist(),
                request.getGenre(), request.getDurationSeconds());
        return songRepository.save(song);
    }

    @Override
    public void delete(Long id) {
        if (!songRepository.existsById(id)) {
            throw new SongNotFoundException(id);
        }
        // If the song is still in a playlist, the database refuses -> GlobalExceptionHandler returns 409.
        songRepository.deleteById(id);
    }
}
