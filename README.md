# 🎵 Playlist Manager

A Spring Boot REST API (Java 17, Maven, H2) to manage a song library and playlists.
Final project for **Computer Programming 2**, IE University.

> 📋 The full plan, API contract and work split are in [`docs/PLAN.md`](docs/PLAN.md). **Read it first.**

## Run it

**IntelliJ (easiest):** open the project folder, wait for Maven to download the dependencies, then run `PlaylistManagerApplication`.

**Command line** (needs Maven installed, or use IntelliJ's *Maven → Lifecycle → package*):

```bash
mvn spring-boot:run
# or build the executable JAR and run it
mvn package
java -jar target/playlist-manager-1.0.0.jar
```

The server starts on **http://localhost:8080**.

| What | Where |
|---|---|
| Web page | http://localhost:8080/ |
| Songs API | http://localhost:8080/api/songs |
| Playlists API | http://localhost:8080/api/playlists |
| Database console | http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:playlistdb`, user `sa`, no password) |

## Project structure

```text
src/main/java/edu/ie/bcsai/playlistmanager
├── PlaylistManagerApplication.java   entry point
├── common/      shared error handling (NotFoundException, ApiError, GlobalExceptionHandler)
├── song/        songs: entity, request, repository, service, controller
├── playlist/    playlists: entity, request, repository, service, controller
└── client/      Java client that calls the running API
src/main/resources
├── application.properties
└── static/      web page (HTML + CSS + JS using fetch)
scripts/         curl demo
```

## Authors

- Fernando Medina Curi: songs, Java client, curl script
- Athul Gokuldas: playlists, web page
