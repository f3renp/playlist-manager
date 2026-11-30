package edu.ie.bcsai.playlistmanager.song;

import java.util.List;

/**
 * CONTRACT for everything you can do with songs (Session 16 interfaces + Session 17 Dependency Inversion).
 * Fer implements it in SongServiceImpl. The playlists part only depends on this interface,
 * so both halves can be written at the same time.
 */
public interface SongService {

    /**
     * Returns the songs, optionally filtered and sorted. Any parameter can be null (= no filter / sort by id).
     * @param genre  only songs of this genre
     * @param artist only songs whose artist contains this text (ignoring upper/lower case)
     * @param sortBy "title", "artist" or "duration"
     */
    List<Song> findAll(Genre genre, String artist, String sortBy);

    /** Returns the song, or throws SongNotFoundException (-> 404) if the id does not exist. */
    Song findById(Long id);

    Song create(SongRequest request);

    /** Throws SongNotFoundException (-> 404) if the id does not exist. */
    Song update(Long id, SongRequest request);

    /** Throws SongNotFoundException (-> 404) if the id does not exist. */
    void delete(Long id);
}
