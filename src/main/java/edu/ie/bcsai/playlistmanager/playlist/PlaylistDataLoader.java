package edu.ie.bcsai.playlistmanager.playlist;

import edu.ie.bcsai.playlistmanager.song.Genre;
import edu.ie.bcsai.playlistmanager.song.Song;
import edu.ie.bcsai.playlistmanager.song.SongService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Seed data: creates a few playlists when the app starts.
 * @Order(2) makes it run AFTER SongDataLoader (@Order(1)), so the songs already exist.
 */
@Component
@Order(2)
public class PlaylistDataLoader implements CommandLineRunner {

    private final PlaylistRepository playlistRepository;
    private final SongService songService;

    public PlaylistDataLoader(PlaylistRepository playlistRepository, SongService songService) {
        this.playlistRepository = playlistRepository;
        this.songService = songService;
    }

    @Override
    public void run(String... args) {
        List<Song> songs = songService.findAll(null, null, null);

        // Playlist 1: the first 4 songs of the library
        Playlist favourites = new Playlist("Favourites", "My most played songs");
        for (int i = 0; i < 4 && i < songs.size(); i++) {
            favourites.addSong(songs.get(i));
        }
        playlistRepository.save(favourites);

        // Playlist 2: every rock song
        Playlist rock = new Playlist("Rock Classics", "Guitars, drums and big choruses");
        for (Song song : songs) {
            if (song.getGenre() == Genre.ROCK) {
                rock.addSong(song);
            }
        }
        playlistRepository.save(rock);

        // Playlist 3: calm songs for studying
        Playlist study = new Playlist("Study Session", "Calm music to focus");
        for (Song song : songs) {
            if (song.getGenre() == Genre.JAZZ || song.getGenre() == Genre.CLASSICAL || song.getGenre() == Genre.INDIE) {
                study.addSong(song);
            }
        }
        playlistRepository.save(study);
    }
}