package edu.ie.bcsai.playlistmanager.playlist;

import edu.ie.bcsai.playlistmanager.song.Genre;
import edu.ie.bcsai.playlistmanager.song.Song;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Plain JUnit tests for the Playlist class (no Spring, no database).
 */
class PlaylistTest {

    @Test
    void totalDurationIsTheSumOfAllSongs() {
        Playlist playlist = new Playlist("Gym", "Heavy stuff");
        playlist.addSong(new Song("Song A", "Artist A", Genre.ROCK, 200));
        playlist.addSong(new Song("Song B", "Artist B", Genre.POP, 380));

        assertEquals(2, playlist.getSongCount());
        assertEquals(580, playlist.getTotalDurationSeconds());
        assertEquals("9:40", playlist.getFormattedTotalDuration());
    }

    @Test
    void addingTheSameSongTwiceThrowsException() {
        Playlist playlist = new Playlist("Gym", "Heavy stuff");
        Song song = new Song("Song A", "Artist A", Genre.ROCK, 200);
        playlist.addSong(song);

        assertThrows(IllegalStateException.class, () -> playlist.addSong(song));
    }

    @Test
    void removingASongThatIsNotInThePlaylistThrowsException() {
        Playlist playlist = new Playlist("Gym", "Heavy stuff");
        Song song = new Song("Song A", "Artist A", Genre.ROCK, 200);

        assertThrows(IllegalArgumentException.class, () -> playlist.removeSong(song));
    }

    @Test
    void getSongsReturnsACopy() {
        Playlist playlist = new Playlist("Gym", "Heavy stuff");
        playlist.addSong(new Song("Song A", "Artist A", Genre.ROCK, 200));

        List<Song> copy = playlist.getSongs();
        copy.clear();

        assertEquals(1, playlist.getSongCount());
    }
}