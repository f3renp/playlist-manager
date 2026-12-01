package edu.ie.bcsai.playlistmanager.playlist;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Database access for playlists. Spring writes the code for findAll, findById, save, delete... automatically.
 */
public interface PlaylistRepository extends JpaRepository<Playlist, Long> {
}