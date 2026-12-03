package edu.ie.bcsai.playlistmanager.song;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Automated tests for /api/songs (Session 18: JUnit). @SpringBootTest starts the whole app (with the seed data),
 * and MockMvc sends fake HTTP requests to it without opening a real port, then checks the status code and the JSON.
 * jsonPath("$.title") reads a field from the response JSON ("$" = the whole response).
 */
@SpringBootTest
@AutoConfigureMockMvc
class SongControllerTest {

    private static final String YELLOW_JSON =
            "{\"title\":\"Yellow\",\"artist\":\"Coldplay\",\"genre\":\"POP\",\"durationSeconds\":266}";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getAllSongsReturns200AndAList() throws Exception {
        mockMvc.perform(get("/api/songs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void getSongByIdReturnsThatSong() throws Exception {
        mockMvc.perform(get("/api/songs/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Bohemian Rhapsody"))
                .andExpect(jsonPath("$.formattedDuration").value("5:54"));
    }

    @Test
    void unknownSongReturns404WithMessage() throws Exception {
        mockMvc.perform(get("/api/songs/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Song with id 9999 not found"));
    }

    @Test
    void filterByGenreOnlyReturnsThatGenre() throws Exception {
        mockMvc.perform(get("/api/songs").param("genre", "ROCK"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].genre", everyItem(is("ROCK"))));
    }

    @Test
    void invalidSortReturns400() throws Exception {
        mockMvc.perform(get("/api/songs").param("sort", "banana"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createSongReturns201WithLocation() throws Exception {
        mockMvc.perform(post("/api/songs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(YELLOW_JSON))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").value("Yellow"));
    }

    @Test
    void createSongWithBlankTitleReturns400() throws Exception {
        mockMvc.perform(post("/api/songs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"\",\"artist\":\"Nobody\",\"genre\":\"OTHER\",\"durationSeconds\":100}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteUnknownSongReturns404() throws Exception {
        mockMvc.perform(delete("/api/songs/9999"))
                .andExpect(status().isNotFound());
    }
}
