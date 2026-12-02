package edu.ie.bcsai.playlistmanager.song;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Fills the (empty, in-memory) database with songs every time the app starts, so the API has data straight away.
 * CommandLineRunner = "run this right after startup". @Order(1) makes it run BEFORE Athul's PlaylistDataLoader (@Order(2)),
 * which needs these songs to build its playlists.
 */
@Component
@Order(1)
public class SongDataLoader implements CommandLineRunner {

    private final SongRepository songRepository;

    public SongDataLoader(SongRepository songRepository) {
        this.songRepository = songRepository;
    }

    @Override
    public void run(String... args) {
        Song[] songs = {
                new Song("Bohemian Rhapsody", "Queen", Genre.ROCK, 354),
                new Song("Blinding Lights", "The Weeknd", Genre.POP, 200),
                new Song("Smells Like Teen Spirit", "Nirvana", Genre.ROCK, 301),
                new Song("Lose Yourself", "Eminem", Genre.HIP_HOP, 326),
                new Song("Despacito", "Luis Fonsi", Genre.REGGAETON, 229),
                new Song("Titi Me Pregunto", "Bad Bunny", Genre.REGGAETON, 243),
                new Song("One More Time", "Daft Punk", Genre.ELECTRONIC, 320),
                new Song("Take Five", "The Dave Brubeck Quartet", Genre.JAZZ, 324),
                new Song("Clair de Lune", "Claude Debussy", Genre.CLASSICAL, 300),
                new Song("Mr. Brightside", "The Killers", Genre.INDIE, 222),
                new Song("Shape of You", "Ed Sheeran", Genre.POP, 233),
                new Song("HUMBLE.", "Kendrick Lamar", Genre.HIP_HOP, 177)
        };

        for (Song song : songs) {
            songRepository.save(song);
        }
        System.out.println("SongDataLoader: loaded " + songs.length + " songs");
    }
}
