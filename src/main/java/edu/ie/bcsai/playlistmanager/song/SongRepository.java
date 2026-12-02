package edu.ie.bcsai.playlistmanager.song;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Talks to the SONG table. We only write the interface: Spring creates the class behind it on startup
 * and gives us findAll(), findById(), save(), deleteById(), existsById(), count()... for free.
 * JpaRepository<Song, Long> = generics (Session 21): "a repository of Song objects whose id is a Long".
 */
public interface SongRepository extends JpaRepository<Song, Long> {
}
