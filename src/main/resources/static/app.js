// Calls the Playlist Manager API with fetch() and updates the page.

let selectedPlaylistId = null;

// Shows a message in the red error line (an empty string hides it)
function showError(message) {
    document.getElementById("error").textContent = message;
}

// Sends one HTTP request to our API and returns the JSON.
// If the API answers with an error (4xx), it throws the "message" from the error JSON.
async function callApi(method, url, body) {
    const options = { method: method, headers: {} };
    if (body) {
        options.headers["Content-Type"] = "application/json";
        options.body = JSON.stringify(body);
    }

    const response = await fetch(url, options);
    if (response.status === 204) {
        return null;   // 204 No Content: nothing to read
    }

    const data = await response.json();
    if (!response.ok) {
        throw new Error(data.message);
    }
    return data;
}

// GET /api/playlists -> fill the list on the left
async function loadPlaylists() {
    const playlists = await callApi("GET", "/api/playlists");
    const list = document.getElementById("playlist-list");
    list.innerHTML = "";

    for (const playlist of playlists) {
        const item = document.createElement("li");
        item.textContent = playlist.name + " (" + playlist.songCount + " songs, " + playlist.formattedTotalDuration + ")";
        item.onclick = () => showPlaylist(playlist.id);
        if (playlist.id === selectedPlaylistId) {
            item.className = "selected";
        }
        list.appendChild(item);
    }
}

// GET /api/songs -> fill the dropdown with every song
async function loadSongs() {
    const songs = await callApi("GET", "/api/songs");
    const select = document.getElementById("song-select");
    select.innerHTML = "";

    for (const song of songs) {
        const option = document.createElement("option");
        option.value = song.id;
        option.textContent = song.title + " - " + song.artist + " (" + song.formattedDuration + ")";
        select.appendChild(option);
    }
}

// GET /api/playlists/{id} -> show one playlist on the right
async function showPlaylist(id) {
    try {
        const playlist = await callApi("GET", "/api/playlists/" + id);
        selectedPlaylistId = playlist.id;
        showError("");

        document.getElementById("empty-message").classList.add("hidden");
        document.getElementById("details").classList.remove("hidden");
        document.getElementById("details-name").textContent = playlist.name;
        document.getElementById("details-description").textContent = playlist.description || "";
        document.getElementById("details-info").textContent =
            playlist.songCount + " songs · " + playlist.formattedTotalDuration;

        const songList = document.getElementById("song-list");
        songList.innerHTML = "";
        for (const song of playlist.songs) {
            const item = document.createElement("li");
            item.textContent = song.title + " - " + song.artist + " (" + song.formattedDuration + ")";

            const removeButton = document.createElement("button");
            removeButton.textContent = "Remove";
            removeButton.className = "danger";
            removeButton.onclick = () => removeSong(song.id);

            item.appendChild(removeButton);
            songList.appendChild(item);
        }

        await loadPlaylists();   // refresh the left side (song counts + highlight)
    } catch (error) {
        showError(error.message);
    }
}

// POST /api/playlists -> create a playlist from the form
async function createPlaylist(event) {
    event.preventDefault();   // stop the browser from reloading the page
    const name = document.getElementById("name").value;
    const description = document.getElementById("description").value;

    try {
        const playlist = await callApi("POST", "/api/playlists", { name: name, description: description });
        document.getElementById("name").value = "";
        document.getElementById("description").value = "";
        await showPlaylist(playlist.id);
    } catch (error) {
        showError(error.message);
    }
}

// POST /api/playlists/{id}/songs/{songId} -> add the song chosen in the dropdown
async function addSong() {
    const songId = document.getElementById("song-select").value;
    try {
        await callApi("POST", "/api/playlists/" + selectedPlaylistId + "/songs/" + songId);
        await showPlaylist(selectedPlaylistId);
    } catch (error) {
        showError(error.message);
    }
}

// DELETE /api/playlists/{id}/songs/{songId} -> remove one song
async function removeSong(songId) {
    try {
        await callApi("DELETE", "/api/playlists/" + selectedPlaylistId + "/songs/" + songId);
        await showPlaylist(selectedPlaylistId);
    } catch (error) {
        showError(error.message);
    }
}

// DELETE /api/playlists/{id} -> delete the whole playlist
async function deletePlaylist() {
    try {
        await callApi("DELETE", "/api/playlists/" + selectedPlaylistId);
        selectedPlaylistId = null;
        document.getElementById("details").classList.add("hidden");
        document.getElementById("empty-message").classList.remove("hidden");
        showError("");
        await loadPlaylists();
    } catch (error) {
        showError(error.message);
    }
}

// Connect the buttons and the form, then load the data when the page opens
document.getElementById("create-form").addEventListener("submit", createPlaylist);
document.getElementById("add-song-button").addEventListener("click", addSong);
document.getElementById("delete-playlist-button").addEventListener("click", deletePlaylist);

loadPlaylists().catch(error => showError(error.message));
loadSongs().catch(error => showError(error.message));
