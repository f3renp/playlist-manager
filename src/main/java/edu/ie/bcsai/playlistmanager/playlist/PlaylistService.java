package edu.ie.bcsai.playlistmanager.playlist;

import java.util.List;

/**
 * CONTRACT for everything you can do with playlists (same idea as SongService).
 * The controller only depends on this interface, not on the implementation.
 */
public interface PlaylistService {

    List<Playlist> findAll();

    /** Returns the playlist, or throws PlaylistNotFoundException (-> 404) if the id does not exist. */
    Playlist findById(Long id);

    Playlist create(PlaylistRequest request);

    Playlist update(Long id, PlaylistRequest request);

    void delete(Long id);

    /** Throws 404 if the playlist or song does not exist, 409 if the song is already in the playlist. */
    Playlist addSong(Long playlistId, Long songId);

    /** Throws 404 if the playlist or song does not exist, 400 if the song is not in the playlist. */
    Playlist removeSong(Long playlistId, Long songId);
}