package data_access.spotify;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import entity.Playlist;
import entity.Song;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import use_case.export_spotify_playlist.SpotifyPlaylistExportDataAccessInterface;

/**
 * Spotify Web API implementation for creating a private playlist and adding tracks.
 */
public class SpotifyPlaylistExportDataAccessObject
        implements SpotifyPlaylistExportDataAccessInterface {

    private static final String API_BASE = "https://api.spotify.com/v1";
    private static final int MAX_TRACKS_PER_REQUEST = 100;
    private static final int TIMEOUT_MS = 15000;

    @Override
    public String exportPlaylist(Playlist playlist, String accessToken)
            throws Exception {

        if (playlist == null || playlist.isEmpty()) {
            throw new IllegalArgumentException("There are no tracks to export.");
        }

        // Step 1: Create a new private Spotify playlist.
        final String createUrl = API_BASE + "/me/playlists";

        final JsonObject request = new JsonObject();
        request.addProperty("name", playlist.getName());
        request.addProperty("public", false);
        request.addProperty("collaborative", false);
        request.addProperty("description", "Created with Music Explorer");

        final JsonObject created =
                sendJson("POST", createUrl, accessToken, request);

        if (!created.has("id") || created.get("id").isJsonNull()) {
            throw new IOException(
                    "Spotify created a playlist but did not return its ID.");
        }

        final String spotifyPlaylistId = created.get("id").getAsString();

        // Step 2: Convert the songs into Spotify track URIs.
        final List<String> uris = new ArrayList<>();

        for (Song song : playlist.getSongs()) {
            if (song != null && song.getSpotifyId() != null
                    && !song.getSpotifyId().trim().isEmpty()) {
                uris.add(song.getSpotifyUri());
            }
        }

        if (uris.isEmpty()) {
            throw new IllegalArgumentException("There are no Spotify tracks to export.");
        }

        // Step 3: Add the tracks in their original order.
        // Spotify allows a maximum of 100 items per request.
        for (int start = 0; start < uris.size(); start += MAX_TRACKS_PER_REQUEST) {
            final int end = Math.min(start + MAX_TRACKS_PER_REQUEST, uris.size());

            final JsonObject addRequest = new JsonObject();
            final JsonArray batch = new JsonArray();

            for (int i = start; i < end; i++) {
                batch.add(uris.get(i));
            }

            addRequest.add("uris", batch);

            sendJson(
                    "POST",
                    API_BASE + "/playlists/" + spotifyPlaylistId + "/items",
                    accessToken,
                    addRequest);
        }

        // Step 4: Return the Spotify URL for the new playlist.
        if (created.has("external_urls")
                && created.get("external_urls").isJsonObject()
                && created.getAsJsonObject("external_urls").has("spotify")) {
            return created.getAsJsonObject("external_urls")
                    .get("spotify").getAsString();
        }

        return "https://open.spotify.com/playlist/" + spotifyPlaylistId;
    }

    private JsonObject sendJson(
            String method, String endpoint, String accessToken, JsonObject body)
            throws IOException {

        final HttpURLConnection connection =
                (HttpURLConnection) new URL(endpoint).openConnection();

        try {
            connection.setRequestMethod(method);
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.setDoOutput(true);

            connection.setRequestProperty(
                    "Authorization", "Bearer " + accessToken);
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("Accept", "application/json");

            try (OutputStream output = connection.getOutputStream()) {
                output.write(body.toString().getBytes(StandardCharsets.UTF_8));
            }

            final int status = connection.getResponseCode();
            final boolean success = status >= 200 && status < 300;

            final String response = readBody(
                    success ? connection.getInputStream()
                            : connection.getErrorStream());

            if (!success) {
                throw new IOException(describeError(status, response));
            }

            if (response.trim().isEmpty()) {
                return new JsonObject();
            }

            return JsonParser.parseString(response).getAsJsonObject();

        } finally {
            connection.disconnect();
        }
    }

    private String readBody(InputStream stream) throws IOException {
        if (stream == null) {
            return "";
        }

        final StringBuilder body = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {

            String line;
            while ((line = reader.readLine()) != null) {
                body.append(line);
            }
        }

        return body.toString();
    }

    private String describeError(int status, String response) {
        if (status == 401) {
            return "Spotify rejected your session. Reconnect Spotify and try again.";
        }

        if (status == 403) {
            return "Spotify denied playlist creation or editing. Make sure the "
                    + "playlist-modify-private permission is granted.";
        }

        if (status == 429) {
            return "Spotify is receiving too many requests. Wait a moment and try again.";
        }

        return "Spotify playlist export failed (HTTP " + status + "): " + response;
    }
}