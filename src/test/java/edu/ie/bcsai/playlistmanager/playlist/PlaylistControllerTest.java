package edu.ie.bcsai.playlistmanager.playlist;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests the playlist endpoints through HTTP with MockMvc (the whole app starts, with the seed data).
 */
@SpringBootTest
@AutoConfigureMockMvc
class PlaylistControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getAllPlaylistsReturns200() throws Exception {
        mockMvc.perform(get("/api/playlists"))
                .andExpect(status().isOk());
    }

    @Test
    void getPlaylistByIdReturnsThePlaylist() throws Exception {
        mockMvc.perform(get("/api/playlists/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Favourites"));
    }

    @Test
    void unknownPlaylistReturns404() throws Exception {
        mockMvc.perform(get("/api/playlists/9999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createPlaylistReturns201() throws Exception {
        mockMvc.perform(post("/api/playlists")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Test playlist\", \"description\": \"made by a test\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.name").value("Test playlist"));
    }

    @Test
    void createPlaylistWithBlankNameReturns400() throws Exception {
        mockMvc.perform(post("/api/playlists")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addingASongThatIsAlreadyThereReturns409() throws Exception {
        // Song 1 (Bohemian Rhapsody) is already in playlist 1 (Favourites) from the seed data
        mockMvc.perform(post("/api/playlists/1/songs/1"))
                .andExpect(status().isConflict());
    }
}
