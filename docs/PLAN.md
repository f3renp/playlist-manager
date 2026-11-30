# Playlist Manager: Project Plan & Work Split

**Course:** Computer Programming 2, final project (Spring Boot, in pairs)
**Due:** Friday 4 Dec 2026, 23:59 (UTC+1). We submit **a zip + the GitHub repo**.
**Assignment sheet:** *"Create a Spring Boot application (with Maven). It needs to show that you have an understanding of how to serve an http call and how to call it. The application needs to run and endpoints should be callable."*

How we cover that:

| Requirement | How we show it |
|---|---|
| Spring Boot + Maven | `pom.xml`, Spring Boot 3.5, runs with one click or `java -jar` |
| **Serve** an HTTP call | REST API with JSON: `/api/songs` (Fer) and `/api/playlists` (partner) |
| **Call** it | (1) a **Java client** that calls our own API (Fer), (2) a **curl script** (Fer), (3) a **web page using JavaScript `fetch()`** (partner), (4) **MockMvc tests** (both) |
| Runs, endpoints callable | Seed data on startup, so every endpoint returns something straight away |

---

## 1. What the app does

A music playlist manager:

- There is a **library of songs** (title, artist, genre, duration).
- Users create **playlists** and add or remove songs from the library.
- A song can be in many playlists, and a playlist has many songs.
- Data lives in an **H2 in-memory database** (like the prototype). It is wiped on every restart and refilled with seed data.

No login or Spring Security. It would only make calling the endpoints harder.

---

## 2. Who does what

We split the work **vertically**: each of us owns one complete slice, from database to HTTP, plus one way of *calling* the API. Both of us can then explain the full request → controller → service → repository → response round trip.

| | **Fer: Songs + calling from Java/curl** | **Partner: Playlists + calling from the browser** |
|---|---|---|
| Package | `song` (+ `client`, `scripts/`) | `playlist` (+ `static/` front end) |
| Entity | `Song` *(already in the starter)* | `Playlist` |
| Request body class | `SongRequest` *(already in the starter)* | `PlaylistRequest` |
| Repository | `SongRepository` | `PlaylistRepository` |
| Exception | `SongNotFoundException` | `PlaylistNotFoundException` |
| Service | `SongServiceImpl` (interface already in starter) | `PlaylistService` + `PlaylistServiceImpl` |
| Controller | `SongController` | `PlaylistController` |
| Seed data | `SongDataLoader` (`@Order(1)`) | `PlaylistDataLoader` (`@Order(2)`) |
| Calling the API | Java client `PlaylistApiClient` + `scripts/demo-curl.sh` | `index.html` + `style.css` + `app.js` |
| Tests | `SongControllerTest` | `PlaylistControllerTest` + `PlaylistTest` |
| Docs | Final README, zip | - |

**Already in the starter (shared, don't edit without telling the other person):** `pom.xml`, `application.properties`, `PlaylistManagerApplication`, `song/Song`, `song/Genre`, `song/SongRequest`, `song/SongService` (interface), `common/NotFoundException`, `common/ApiError`, `common/GlobalExceptionHandler`.

> **Why some song files are already done:** playlists need songs. `Song` and the `SongService` **interface** are the contract between the two halves. Partner codes against the interface, Fer writes the implementation, and both of us can work at the same time. That's the Dependency Inversion Principle from Session 17 in practice.

---

## 3. The API contract (both of us must follow this exactly)

All responses are JSON. Errors always look like this (built by `GlobalExceptionHandler`, so you just **throw**; you never build errors by hand):

```json
{ "status": 404, "error": "Not Found", "message": "Playlist with id 9 not found", "timestamp": "2026-12-02T10:15:30" }
```

| Throw this… | …and the client gets |
|---|---|
| `SongNotFoundException` / `PlaylistNotFoundException` (subclasses of `NotFoundException`) | **404** |
| invalid `@Valid` body, broken JSON, `/api/x/abc`, unknown genre | **400** (automatic) |
| `IllegalArgumentException` | **400** |
| `IllegalStateException` | **409** |
| deleting a song that is still in a playlist | **409** (automatic) |

### 3.1 Song JSON (Fer)

```json
{ "id": 1, "title": "Bohemian Rhapsody", "artist": "Queen", "genre": "ROCK",
  "durationSeconds": 354, "formattedDuration": "5:54" }
```

Genres: `POP, ROCK, HIP_HOP, REGGAETON, ELECTRONIC, JAZZ, CLASSICAL, INDIE, OTHER`

| Method | URL | Body | Success | Errors |
|---|---|---|---|---|
| GET | `/api/songs` | - | 200 list | 400 bad genre |
| GET | `/api/songs?genre=ROCK&artist=queen&sort=title` | - | 200 list (all 3 params optional; `sort` = `title`, `artist` or `duration`) | 400 |
| GET | `/api/songs/{id}` | - | 200 song | 404 |
| POST | `/api/songs` | `{title, artist, genre, durationSeconds}` | **201** + song + `Location` header | 400 |
| PUT | `/api/songs/{id}` | same as POST | 200 song | 400, 404 |
| DELETE | `/api/songs/{id}` | - | **204** no body | 404, 409 (in a playlist) |

### 3.2 Playlist JSON (Partner)

```json
{
  "id": 1,
  "name": "Gym",
  "description": "Songs to lift heavy things",
  "createdAt": "2026-12-02T10:15:30",
  "songs": [ { ...Song JSON... }, { ...Song JSON... } ],
  "songCount": 2,
  "totalDurationSeconds": 580,
  "formattedTotalDuration": "9:40"
}
```

| Method | URL | Body | Success | Errors |
|---|---|---|---|---|
| GET | `/api/playlists` | - | 200 list | - |
| GET | `/api/playlists/{id}` | - | 200 playlist | 404 |
| POST | `/api/playlists` | `{ "name": "Gym", "description": "..." }` | **201** + playlist + `Location` header | 400 (blank name) |
| PUT | `/api/playlists/{id}` | same as POST | 200 playlist (rename / new description) | 400, 404 |
| DELETE | `/api/playlists/{id}` | - | **204** | 404 |
| POST | `/api/playlists/{id}/songs/{songId}` | - | 200 updated playlist | 404 (playlist or song), **409** (already in playlist) |
| DELETE | `/api/playlists/{id}/songs/{songId}` | - | 200 updated playlist | 404, 400 (song not in that playlist) |

---

## 4. Partner's tasks in detail

Do them roughly in this order. Each one is a concept from the course, noted in brackets.

**P1. `Playlist` entity** (classes, encapsulation, composition, collections, defensive copies)
- `@Entity`, fields: `Long id` (`@Id @GeneratedValue(strategy = GenerationType.IDENTITY)`), `String name`, `String description`, `LocalDateTime createdAt`.
- Songs: `@ManyToMany(fetch = FetchType.EAGER) private List<Song> songs = new ArrayList<>();`. **EAGER is important**: we turned off open-in-view, so lazy loading would crash when the JSON is written.
- `protected Playlist() {}` for JPA, plus `public Playlist(String name, String description)`, which sets `createdAt = LocalDateTime.now()`.
- `addSong(Song song)`: throws `IllegalStateException("Song ... is already in playlist ...")` if `songs.contains(song)` (→ 409).
- `removeSong(Song song)`: throws `IllegalArgumentException` if the song isn't there (→ 400).
- `update(String name, String description)`.
- Getters: `getId, getName, getDescription, getCreatedAt, getSongs` (**return `new ArrayList<>(songs)`**, a defensive copy as in Session 11), `getSongCount`, `getTotalDurationSeconds` (loop and sum), `getFormattedTotalDuration` (same idea as `Song.getFormattedDuration()`).
- No setter for `id` or `createdAt`.

**P2. `PlaylistRequest`** (same style as `SongRequest`)
- `@NotBlank @Size(max = 50) String name`, `@Size(max = 200) String description` (optional). Empty constructor + getters/setters.

**P3. `PlaylistRepository`** (interfaces, generics)
- `public interface PlaylistRepository extends JpaRepository<Playlist, Long> {}`. Spring writes the code for you.

**P4. `PlaylistNotFoundException`** (inheritance, custom exceptions)
- `extends NotFoundException`, constructor `(Long id)` → message `"Playlist with id " + id + " not found"`.

**P5. `PlaylistService` (interface) + `PlaylistServiceImpl`** (interfaces, DIP, packages, lambdas)
- Interface methods: `findAll()`, `findById(Long id)`, `create(PlaylistRequest)`, `update(Long id, PlaylistRequest)`, `delete(Long id)`, `addSong(Long playlistId, Long songId)`, `removeSong(Long playlistId, Long songId)`.
- `@Service class PlaylistServiceImpl implements PlaylistService`. Make the class **package-private** (no `public`) so only the interface is visible outside the package (Session 12).
- Dependencies come in through the **constructor** (no `@Autowired` on fields): `PlaylistRepository` and **`SongService`** (the interface, not `SongServiceImpl`!).
- `findById`: `playlistRepository.findById(id).orElseThrow(() -> new PlaylistNotFoundException(id))` (a lambda, Session 21).
- To get a song: `songService.findById(songId)`. It already throws a 404 if the song doesn't exist.
- After changing a playlist, call `playlistRepository.save(playlist)` and return it.

**P6. `PlaylistController`** (Spring MVC, HTTP)
- `@RestController @RequestMapping("/api/playlists")`, constructor-injected `PlaylistService`.
- Use `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`, `@PathVariable`, `@RequestBody @Valid`.
- Status codes exactly as in table 3.2:
  - 201: `ResponseEntity.created(URI.create("/api/playlists/" + p.getId())).body(p)`
  - 204: `ResponseEntity.noContent().build()`
  - 200: `ResponseEntity.ok(p)`

**P7. `PlaylistDataLoader`** (seed data)
- `@Component @Order(2) public class PlaylistDataLoader implements CommandLineRunner`.
- Creates 2–3 playlists using songs from `songService.findAll(null, null, null)`. Fer's `SongDataLoader` runs first (`@Order(1)`) and inserts about 12 songs.

**P8. Front end: `src/main/resources/static/index.html`, `style.css`, `app.js`** (calling the API from a browser)
- Spring serves it automatically at **http://localhost:8080/**.
- Use plain HTML/CSS/JS with `fetch()`, no frameworks.
- Must have:
  - list the playlists (name, song count, total duration)
  - click one to see its songs
  - a form to create a playlist
  - a dropdown of all songs (`GET /api/songs`) + an "Add" button
  - a "remove" button per song
  - a "delete playlist" button
- When a call fails, show the `message` from the error JSON on the page (e.g. adding the same song twice → "already in playlist").
- Optional extras: filter songs by genre in the dropdown, a nice dark "Spotify-ish" style.

**P9. Tests** (JUnit, Session 18)
- `src/test/java/edu/ie/bcsai/playlistmanager/playlist/PlaylistTest.java`: plain JUnit, no Spring. Create a `Playlist` and two `Song`s, and check `getTotalDurationSeconds()` and that adding the same song twice throws `IllegalStateException` (`assertThrows`).

  ⚠️ Songs created with `new Song(...)` have `id = null`, and `equals()` compares ids, so `contains()` won't find them. In this unit test, check that adding **the same object twice** throws. That works because `equals()` returns true when it is the same object (`this == obj`).
- `PlaylistControllerTest.java`: MockMvc, 3–4 tests. Template:

```java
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
    void unknownPlaylistReturns404() throws Exception {
        mockMvc.perform(get("/api/playlists/9999"))
               .andExpect(status().isNotFound());
    }

    @Test
    void createPlaylistWithBlankNameReturns400() throws Exception {
        mockMvc.perform(post("/api/playlists")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"\"}"))
               .andExpect(status().isBadRequest());
    }
}
// static imports: MockMvcRequestBuilders.*  and  MockMvcResultMatchers.*
```

---

## 5. Fer's tasks (so you know what's coming)

F1 `SongRepository` · F2 `SongNotFoundException` · F3 `SongServiceImpl` (filter + sort with lambdas) · F4 `SongController` · F5 `SongDataLoader` (about 12 songs) · F6 `client/PlaylistApiClient` (Java `HttpClient` that calls every endpoint, both songs and playlists, and prints status + JSON) · F7 `scripts/demo-curl.sh` · F8 `SongControllerTest` · F9 final README + zip.

**F1–F3 are pushed first on Wednesday.** Until `SongServiceImpl` exists, the app can't start once `PlaylistServiceImpl` asks for a `SongService`. In the meantime the partner can write P1–P4 and the front end.

---

## 6. Course concepts → where they appear

Handy if the professor asks "where did you use X?".

| Session / concept | Where |
|---|---|
| Loops, methods, arrays (6–8) | `getTotalDurationSeconds()` loop, client's request helpers, seed data |
| Classes & objects, constructors, `this`, static constants (9) | all entities; `SongRequest.MAX_DURATION_SECONDS` |
| Visibility, encapsulation, immutability, defensive copies (10–11) | private fields + no id setter; `ApiError` is immutable; `Playlist.getSongs()` returns a copy |
| Packages, package-private (12) | `song`, `playlist`, `common`, `client`; `*ServiceImpl` classes are package-private |
| Collections, generics (13, 21) | `List<Song>`, `JpaRepository<Song, Long>`, `ResponseEntity<Playlist>`, generic helper in the Java client |
| Inheritance, polymorphism, `equals`/`hashCode` (14–15) | `SongNotFoundException extends NotFoundException`; the handler catches the parent type; `Song.equals()` |
| Abstract classes & interfaces (16) | abstract `NotFoundException`; `SongService` / `PlaylistService` interfaces |
| SOLID, composition (17) | controller → service → repository (SRP); services depend on interfaces (DIP); a playlist *has* songs (composition) |
| Maven, JAR, tests (18) | `pom.xml`, `java -jar`, JUnit + MockMvc |
| Exceptions (20) | custom exceptions + `GlobalExceptionHandler` |
| Lambdas (21) | `orElseThrow(() -> ...)`, sorting/filtering songs, `removeIf` |
| Spring Boot (final session) | everything: `@RestController`, `@GetMapping`, `@RequestParam`, `@PathVariable`, DI by constructor |

---

## 7. Code rules (both of us)

1. Class names start with an uppercase letter; the file name equals the class name.
2. Inject dependencies **through the constructor**, never `@Autowired` on fields (that's how the prototype and the Spring session do it).
3. Keep it simple: loops, `if/else`, `List`, the lambdas from Session 21. **No streams** (not taught), **no Lombok**, no `record`s.
4. Entities never get a setter for `id`.
5. Never build error JSON by hand: throw the right exception (table in section 3).
6. Write 1–3 lines of comment on top of each class saying what it is.
7. Before pushing: the app starts, your endpoints work, and the tests pass.

---

## 8. Git workflow

- `main` must **always run**. Nobody pushes directly to `main` after the starter commit.
- Branches: **`songs`** (Fer) and **`playlists`** (partner).
- Only edit files in **your** package / files. Shared files (section 2): message the other person first.

```bash
git clone <repo-url>
cd playlist-manager
git checkout -b playlists          # partner (Fer: songs)
# ...work...
git add .
git commit -m "Add Playlist entity and repository"
git push -u origin playlists
```

- To get the other person's work: `git checkout playlists` then `git pull origin main` (or `git merge main`).
- When a chunk works: open a **Pull Request** on GitHub into `main`. The other person takes a quick look and merges it.
- Commit small and often, with real messages ("Add PlaylistController", not "stuff").

---

## 9. Setup (do this before Wednesday!)

1. **JDK 17 or newer.** In IntelliJ: *File → Project Structure → SDK → Download JDK* (e.g. Temurin 21).
2. **IntelliJ IDEA.** Ultimate is free with the student licence; Community also works.
3. **Maven: nothing to install.** IntelliJ has Maven built in (the *Maven* tool window on the right).
4. Clone the repo, then *File → Open* the folder (or the `pom.xml`) and wait for Maven to download the dependencies (first time takes a few minutes).
5. Run `PlaylistManagerApplication` (green ▶ next to `main`). You should see `Tomcat started on port 8080`.
6. Check http://localhost:8080/h2-console. JDBC URL `jdbc:h2:mem:playlistdb`, user `sa`, empty password. You should see the `SONG` table (and `PLAYLIST` once P1 exists).
7. Calling the API:
   - **GET** requests: the browser is enough.
   - **POST/PUT/DELETE**: curl. On Windows use **Git Bash** (comes with Git); PowerShell's `curl` is a different program. Example:

     ```bash
     curl -i -X POST http://localhost:8080/api/playlists -H "Content-Type: application/json" -d '{"name":"Gym","description":"heavy stuff"}'
     ```
   - IntelliJ Ultimate's HTTP Client and Postman also work.

---

## 10. Timeline

| When | What |
|---|---|
| **Mon 30 Nov** | Fer creates the GitHub repo with this starter and invites the partner |
| **Tue 1 Dec** | Both: setup (section 9) so the starter runs on both laptops |
| **Wed 2 Dec, morning** | Fer pushes F1–F3 (songs service). Partner works on P1–P4 |
| **Wed 2 Dec, night** | **Both APIs work end to end on `main`** (every endpoint in section 3 callable) |
| **Thu 3 Dec** | Front end (P8), Java client + curl (F6–F7), tests (P9, F8), README |
| **Thu 3 Dec, night** | Code freeze: everything merged, tests green |
| **Fri 4 Dec** | Final check from a fresh clone, zip, submit (deadline 23:59) |
