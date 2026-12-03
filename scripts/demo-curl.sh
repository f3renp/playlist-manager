#!/usr/bin/env bash
# Calls every endpoint of the Playlist Manager API with curl (same steps as the Java client).
# 1) Start PlaylistManagerApplication   2) Run:  bash scripts/demo-curl.sh
# On Windows, run it from Git Bash (PowerShell's "curl" is a different program).

BASE=http://localhost:8080

# call METHOD PATH [JSON_BODY] -> prints the request, the response body and the status code.
# The response body is also saved in $LAST so we can read ids from it.
call() {
  echo
  echo "--> $1 $BASE$2"
  if [ -n "$3" ]; then
    echo "    body: $3"
    LAST=$(curl -s -X "$1" "$BASE$2" -H "Content-Type: application/json" -d "$3" -w "\n<-- %{http_code}")
  else
    LAST=$(curl -s -X "$1" "$BASE$2" -w "\n<-- %{http_code}")
  fi
  echo "$LAST"
}

# First "id" in the last response (the new song / playlist)
last_id() {
  echo "$LAST" | grep -o '"id": *[0-9]*' | head -1 | grep -o '[0-9]*$'
}

if ! curl -s -o /dev/null "$BASE/api/songs"; then
  echo "Server not reachable at $BASE. Start PlaylistManagerApplication first!"
  exit 1
fi

echo "=== 1. List all songs ==="
call GET "/api/songs"

echo; echo "=== 2. Rock songs, shortest first ==="
call GET "/api/songs?genre=ROCK&sort=duration"

echo; echo "=== 3. Get one song ==="
call GET "/api/songs/1"

echo; echo "=== 4. Create a song -> 201 ==="
call POST "/api/songs" '{"title":"Yellow","artist":"Coldplay","genre":"POP","durationSeconds":266}'
SONG_ID=$(last_id)

echo; echo "=== 5. Update it -> 200 ==="
call PUT "/api/songs/$SONG_ID" '{"title":"Yellow","artist":"Coldplay","genre":"POP","durationSeconds":269}'

echo; echo "=== 6. Song that does not exist -> 404 ==="
call GET "/api/songs/9999"

echo; echo "=== 7. Invalid song (blank title) -> 400 ==="
call POST "/api/songs" '{"title":"","artist":"Nobody","genre":"OTHER","durationSeconds":100}'

echo; echo "=== 8. List all playlists ==="
call GET "/api/playlists"

echo; echo "=== 9. Create a playlist -> 201 ==="
call POST "/api/playlists" '{"name":"Road Trip","description":"Songs for the car"}'
PLAYLIST_ID=$(last_id)

echo; echo "=== 10. Rename it -> 200 ==="
call PUT "/api/playlists/$PLAYLIST_ID" '{"name":"Road Trip 2026","description":"Songs for the car"}'

echo; echo "=== 11. Add the song to the playlist -> 200 ==="
call POST "/api/playlists/$PLAYLIST_ID/songs/$SONG_ID"

echo; echo "=== 12. Add it again -> 409 ==="
call POST "/api/playlists/$PLAYLIST_ID/songs/$SONG_ID"

echo; echo "=== 13. Delete a song that is in a playlist -> 409 ==="
call DELETE "/api/songs/$SONG_ID"

echo; echo "=== 14. Clean up -> 200, 204, 204 ==="
call DELETE "/api/playlists/$PLAYLIST_ID/songs/$SONG_ID"
call DELETE "/api/songs/$SONG_ID"
call DELETE "/api/playlists/$PLAYLIST_ID"

echo
echo "Done!"
