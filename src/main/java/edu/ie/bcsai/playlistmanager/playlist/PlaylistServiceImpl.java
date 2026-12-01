package edu.ie.bcsai.playlistmanager.playlist;

import edu.ie.bcsai.playlistmanager.song.Song;
import edu.ie.bcsai.playlistmanager.song.SongService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * The playlist logic: finds playlists, creates them and adds/removes songs.
 * Package-private (no "public") so only the PlaylistService interface is visible outside this package.
 */
@Service
class PlaylistServiceImpl implements PlaylistService {

    private final PlaylistRepository playlistRepository;
    private final SongService songService;

    // Spring passes both dependencies in through the constructor (dependency injection)
    PlaylistServiceImpl(PlaylistRepository playlistRepository, SongService songService) {
        this.playlistRepository = playlistRepository;
        this.songService = songService;
    }

    @Override
    public List<Playlist> findAll() {
        return playlistRepository.findAll();
    }

    @Override
    public Playlist findById(Long id) {
        return playlistRepository.findById(id).orElseThrow(() -> new PlaylistNotFoundException(id));
    }

    @Override
    public Playlist create(PlaylistRequest request) {
        Playlist playlist = new Playlist(request.getName(), request.getDescription());
        return playlistRepository.save(playlist);
    }

    @Override
    public Playlist update(Long id, PlaylistRequest request) {
        Playlist playlist = findById(id);
        playlist.update(request.getName(), request.getDescription());
        return playlistRepository.save(playlist);
    }

    @Override
    public void delete(Long id) {
        Playlist playlist = findById(id);
        playlistRepository.delete(playlist);
    }

    @Override
    public Playlist addSong(Long playlistId, Long songId) {
        Playlist playlist = findById(playlistId);
        Song song = songService.findById(songId);
        playlist.addSong(song);
        return playlistRepository.save(playlist);
    }

    @Override
    public Playlist removeSong(Long playlistId, Long songId) {
        Playlist playlist = findById(playlistId);
        Song song = songService.findById(songId);
        playlist.removeSong(song);
        return playlistRepository.save(playlist);
    }
}