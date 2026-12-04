# 🎵 Playlist Manager

A **Spring Boot REST API** (Java 17+, Maven, H2) to manage a song library and playlists, plus three ways of **calling** it: a Java client, a curl script and a web page.
Final project for **Computer Programming 2**, IE University.

> The original plan, API contract and work split are in [`docs/PLAN.md`](docs/PLAN.md).

## Run it

**IntelliJ:** open the project folder, wait for Maven to download the dependencies, then run `PlaylistManagerApplication`.
The console shows `SongDataLoader: loaded 12 songs` and `Tomcat started on port 8080`.

**Command line** (needs Maven):

```bash
mvn spring-boot:run
# or build the executable JAR and run it
mvn package
java -jar target/playlist-manager-1.0.0.jar
```

| What | Where |
|---|---|
| Web page | http://localhost:8080/ |
| Songs API | http://localhost:8080/api/songs |
| Playlists API | http://localhost:8080/api/playlists |
| Database console | http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:playlistdb`, user `sa`, no password) |

The database is **in memory**: it is rebuilt on every start with 12 songs and 3 playlists.

## Endpoints

All responses are JSON. Errors always look like `{"status":404,"error":"Not Found","message":"Song with id 99 not found","timestamp":"..."}`.

### Songs

| Method | URL | Body | Success | Errors |
|---|---|---|---|---|
| GET | `/api/songs?genre=ROCK&artist=queen&sort=title` (all optional; `sort` = `title`, `artist`, `duration`) | - | 200 | 400 |
| GET | `/api/songs/{id}` | - | 200 | 404 |
| POST | `/api/songs` | `{"title","artist","genre","durationSeconds"}` | 201 + `Location` | 400 |
| PUT | `/api/songs/{id}` | same as POST | 200 | 400, 404 |
| DELETE | `/api/songs/{id}` | - | 204 | 404, 409 (song is in a playlist) |

Genres: `POP, ROCK, HIP_HOP, REGGAETON, ELECTRONIC, JAZZ, CLASSICAL, INDIE, OTHER`

### Playlists

| Method | URL | Body | Success | Errors |
|---|---|---|---|---|
| GET | `/api/playlists` | - | 200 | - |
| GET | `/api/playlists/{id}` | - | 200 | 404 |
| POST | `/api/playlists` | `{"name","description"}` | 201 + `Location` | 400 |
| PUT | `/api/playlists/{id}` | same as POST | 200 | 400, 404 |
| DELETE | `/api/playlists/{id}` | - | 204 | 404 |
| POST | `/api/playlists/{id}/songs/{songId}` | - | 200 | 404, 409 (already in playlist) |
| DELETE | `/api/playlists/{id}/songs/{songId}` | - | 200 | 404, 400 (not in playlist) |

## Calling the API

With the server running:

- **Browser:** any GET URL, e.g. http://localhost:8080/api/songs?genre=ROCK&sort=duration
- **Web page:** http://localhost:8080/ (HTML + CSS + JavaScript `fetch()`)
- **Java client:** run `PlaylistApiClient` (package `client`). It calls every endpoint with Java's `HttpClient`, including the error cases, and deletes what it created.
- **curl:** `bash scripts/demo-curl.sh` (on Windows, from Git Bash: `& "C:\Program Files\Git\bin\bash.exe" scripts/demo-curl.sh`)

## Tests

19 tests (JUnit 5 + MockMvc): right-click `src/test` → *Run 'All Tests'*, or `mvn test`.

| Class | Type | Tests |
|---|---|---|
| `SongControllerTest` | integration (MockMvc) | 8 |
| `PlaylistControllerTest` | integration (MockMvc) | 6 |
| `PlaylistTest` | unit (plain JUnit) | 4 |
| `PlaylistManagerApplicationTests` | the app starts | 1 |

## Project structure

```text
src/main/java/edu/ie/bcsai/playlistmanager
├── PlaylistManagerApplication.java   entry point (starts Spring + Tomcat on port 8080)
├── common/      shared error handling: NotFoundException, ApiError, GlobalExceptionHandler
├── song/        Song, Genre, SongRequest, SongRepository, SongService(+Impl), SongController, SongDataLoader
├── playlist/    Playlist, PlaylistRequest, PlaylistRepository, PlaylistService(+Impl), PlaylistController, PlaylistDataLoader
└── client/      PlaylistApiClient: Java program that calls the running API
src/main/resources
├── application.properties
└── static/      web page: index.html, style.css, app.js
scripts/         demo-curl.sh
```

Each request goes **controller → service → repository → database**, and the answer comes back as JSON. Services only throw exceptions; `GlobalExceptionHandler` turns them into status codes.

## Authors

- Fernando Medina Curi: songs API, shared error handling, Java client, curl script, song tests
- Athul Gokuldas: playlists API, web page, playlist tests
