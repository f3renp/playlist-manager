package edu.ie.bcsai.playlistmanager.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.ie.bcsai.playlistmanager.playlist.PlaylistRequest;
import edu.ie.bcsai.playlistmanager.song.Genre;
import edu.ie.bcsai.playlistmanager.song.SongRequest;

import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.function.Consumer;

/**
 * CALLS our REST API over real HTTP, exactly like any external program would (the other half of the assignment:
 * "how to call it"). It is NOT part of the Spring app: it's a normal Java program with its own main().
 *
 * How to run: 1) start PlaylistManagerApplication  2) run this class's main() (green arrow).
 * Each step prints the request it sends (-->) and the status code it gets back (<--).
 * At the end it deletes everything it created, so you can run it as many times as you want.
 */
public class PlaylistApiClient {

    private static final String BASE_URL = "http://localhost:8080";

    private final HttpClient httpClient = HttpClient.newHttpClient();   // sends the HTTP requests
    private final ObjectMapper objectMapper = new ObjectMapper();       // converts Java <-> JSON (Jackson)

    public static void main(String[] args) {
        PlaylistApiClient client = new PlaylistApiClient();
        try {
            client.runDemo();
        } catch (ConnectException e) {
            System.out.println("Could not connect to " + BASE_URL + ". Start PlaylistManagerApplication first!");
        } catch (IOException e) {
            System.out.println("Network or JSON error: " + e.getMessage());
        } catch (InterruptedException e) {
            System.out.println("The request was interrupted");
        }
    }

    private void runDemo() throws IOException, InterruptedException {

        step("1. List all songs");
        forEachItem(get("/api/songs"), song -> printSong(song));

        step("2. Filter and sort: rock songs, shortest first");
        forEachItem(get("/api/songs?genre=ROCK&sort=duration"), song -> printSong(song));

        step("3. Create a new song");
        SongRequest yellow = new SongRequest("Yellow", "Coldplay", Genre.POP, 266);
        HttpResponse<String> response = post("/api/songs", objectMapper.writeValueAsString(yellow));
        JsonNode createdSong = objectMapper.readTree(response.body());
        long songId = createdSong.get("id").asLong();      // the server chose the id, we read it from the response
        System.out.println("   Location header: " + response.headers().firstValue("Location").orElse("(none)"));
        printSong(createdSong);

        step("4. Update the song (fix its duration)");
        SongRequest fixedYellow = new SongRequest("Yellow", "Coldplay", Genre.POP, 269);
        response = put("/api/songs/" + songId, objectMapper.writeValueAsString(fixedYellow));
        printSong(objectMapper.readTree(response.body()));

        step("5. Ask for a song that does not exist -> 404");
        printError(get("/api/songs/9999"));

        step("6. Send an invalid song (blank title) -> 400");
        SongRequest invalid = new SongRequest("", "Nobody", Genre.OTHER, 100);
        printError(post("/api/songs", objectMapper.writeValueAsString(invalid)));

        step("7. List all playlists");
        forEachItem(get("/api/playlists"), playlist -> printPlaylist(playlist));

        step("8. Create a playlist");
        PlaylistRequest roadTrip = new PlaylistRequest("Road Trip", "Songs for the car");
        response = post("/api/playlists", objectMapper.writeValueAsString(roadTrip));
        long playlistId = objectMapper.readTree(response.body()).get("id").asLong();
        printPlaylist(objectMapper.readTree(response.body()));

        step("9. Add the new song to the playlist");
        response = post("/api/playlists/" + playlistId + "/songs/" + songId, null);
        printPlaylist(objectMapper.readTree(response.body()));

        step("10. Add the same song again -> 409");
        printError(post("/api/playlists/" + playlistId + "/songs/" + songId, null));

        step("11. Delete a song that is still in a playlist -> 409");
        printError(delete("/api/songs/" + songId));

        step("12. Clean up everything we created");
        delete("/api/playlists/" + playlistId + "/songs/" + songId);
        delete("/api/songs/" + songId);
        delete("/api/playlists/" + playlistId);

        System.out.println();
        System.out.println("Done! Every endpoint was called over HTTP.");
    }

    // ---------- HTTP helpers: one per HTTP method ----------

    private HttpResponse<String> get(String path) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(BASE_URL + path))
                .GET()
                .build();
        return send(request, null);
    }

    // json can be null for endpoints that need no body (e.g. adding a song to a playlist)
    private HttpResponse<String> post(String path, String json) throws IOException, InterruptedException {
        HttpRequest.BodyPublisher body;
        if (json == null) {
            body = HttpRequest.BodyPublishers.noBody();
        } else {
            body = HttpRequest.BodyPublishers.ofString(json);
        }
        HttpRequest request = HttpRequest.newBuilder(URI.create(BASE_URL + path))
                .header("Content-Type", "application/json")
                .POST(body)
                .build();
        return send(request, json);
    }

    private HttpResponse<String> put(String path, String json) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(BASE_URL + path))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();
        return send(request, json);
    }

    private HttpResponse<String> delete(String path) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(BASE_URL + path))
                .DELETE()
                .build();
        return send(request, null);
    }

    // Sends any request, prints what goes out and what comes back. HttpResponse<String> = generics: the body is read as a String.
    private HttpResponse<String> send(HttpRequest request, String json) throws IOException, InterruptedException {
        System.out.println("--> " + request.method() + " " + request.uri());
        if (json != null) {
            System.out.println("    body: " + json);
        }
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        System.out.println("<-- " + response.statusCode() + " " + statusText(response.statusCode()));
        return response;
    }

    // ---------- Printing helpers ----------

    // Runs the given action (a lambda, Session 21) on every element of a JSON array response.
    private void forEachItem(HttpResponse<String> response, Consumer<JsonNode> action) throws IOException {
        JsonNode array = objectMapper.readTree(response.body());
        for (JsonNode item : array) {
            action.accept(item);
        }
    }

    private void printSong(JsonNode song) {
        System.out.println("   #" + song.get("id").asLong() + "  " + song.get("title").asText()
                + " - " + song.get("artist").asText()
                + "  [" + song.get("genre").asText() + ", " + song.get("formattedDuration").asText() + "]");
    }

    private void printPlaylist(JsonNode playlist) {
        System.out.println("   #" + playlist.get("id").asLong() + "  " + playlist.get("name").asText()
                + "  (" + playlist.get("songCount").asInt() + " songs, "
                + playlist.get("formattedTotalDuration").asText() + ")");
    }

    // Error responses are ApiError JSON: we print its "message"
    private void printError(HttpResponse<String> response) throws IOException {
        JsonNode error = objectMapper.readTree(response.body());
        System.out.println("   Error message: " + error.path("message").asText());
    }

    private void step(String title) {
        System.out.println();
        System.out.println("=== " + title + " ===");
    }

    private String statusText(int code) {
        if (code == 200) {
            return "OK";
        } else if (code == 201) {
            return "Created";
        } else if (code == 204) {
            return "No Content";
        } else if (code == 400) {
            return "Bad Request";
        } else if (code == 404) {
            return "Not Found";
        } else if (code == 409) {
            return "Conflict";
        }
        return "";
    }
}
