package data_access.spotify;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import entity.Song;
import entity.SpotifyCollection;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import use_case.view_spotify_library.SpotifyLibraryDataAccessInterface;
import use_case.view_spotify_library.SpotifyLibraryException;

/**
 * Reads a Spotify user's playlists and saved tracks through the Spotify Web API.
 *
 * <p>Playlist metadata is loaded separately from playlist tracks so opening the
 * library does not fetch every track in every playlist.
 */
public class SpotifyLibraryDataAccessObject
        implements SpotifyLibraryDataAccessInterface {

    private static final String API_BASE = "https://api.spotify.com/v1";
    private static final int PAGE_SIZE = 50;
    private static final int TIMEOUT_MS = 10000;

    @Override
    public List<SpotifyCollection> getCollections(
            String spotifyUserId, String accessToken)
            throws SpotifyLibraryException {

        validateCredentials(spotifyUserId, accessToken);

        final List<SpotifyCollection> collections = new ArrayList<>();
        String nextUrl = API_BASE + "/me/playlists?limit=" + PAGE_SIZE;

        while (nextUrl != null) {
            final JsonObject page = getJson(nextUrl, accessToken);
            final JsonArray items = getArray(page, "items");

            for (JsonElement element : items) {
                if (element == null || !element.isJsonObject()) {
                    continue;
                }

                final JsonObject playlist = element.getAsJsonObject();
                final String id = getString(playlist, "id");
                final String name = getString(playlist, "name");
                final String ownerId = getString(
                        getObject(playlist, "owner"), "id");
                final boolean collaborative =
                        getBoolean(playlist, "collaborative");
                final boolean importable =
                        spotifyUserId.equals(ownerId) || collaborative;

                if (id.isEmpty() || name.isEmpty()) {
                    continue;
                }

                final JsonObject itemInfo = getObject(playlist, "items");
                final JsonObject deprecatedTrackInfo =
                        getObject(playlist, "tracks");

                int trackCount = getInt(itemInfo, "total");
                if (trackCount == 0) {
                    trackCount = getInt(deprecatedTrackInfo, "total");
                }

                collections.add(new SpotifyCollection(
                        id,
                        name,
                        trackCount,
                        firstImageUrl(getArray(playlist, "images")),
                        getString(getObject(playlist, "external_urls"), "spotify"),
                        false,
                        importable));
            }

            nextUrl = nullableString(page, "next");
        }

        // Spotify's saved tracks endpoint supplies the Liked Songs count.
        final JsonObject likedSongsPage = getJson(
                API_BASE + "/me/tracks?limit=1", accessToken);

        collections.add(0, new SpotifyCollection(
                SpotifyCollection.LIKED_SONGS_ID,
                "Liked Songs",
                getInt(likedSongsPage, "total"),
                "",
                "https://open.spotify.com/collection/tracks",
                true,
                true));

        return Collections.unmodifiableList(collections);
    }

    @Override
    public List<Song> getTracks(
            String spotifyUserId,
            SpotifyCollection collection,
            String accessToken) throws SpotifyLibraryException {

        validateCredentials(spotifyUserId, accessToken);

        if (collection == null) {
            throw new IllegalArgumentException("A Spotify collection is required.");
        }
        if (!collection.isImportable()) {
            throw new SpotifyLibraryException(
                    "You can only import playlists that you own or collaborate on.");
        }

        final List<Song> songs = new ArrayList<>();
        final String initialUrl;

        if (collection.isLikedSongs()) {
            initialUrl = API_BASE + "/me/tracks?limit=" + PAGE_SIZE;
        } else {
            initialUrl = API_BASE + "/playlists/"
                    + encodePathSegment(collection.getId())
                    + "/items?limit=" + PAGE_SIZE;
        }

        String nextUrl = initialUrl;

        while (nextUrl != null) {
            final JsonObject page = getJson(nextUrl, accessToken);
            final JsonArray items = getArray(page, "items");

            for (JsonElement element : items) {
                if (element == null || !element.isJsonObject()) {
                    continue;
                }

                final JsonObject wrapper = element.getAsJsonObject();
                final JsonObject track;

                if (collection.isLikedSongs()) {
                    track = getObject(wrapper, "track");
                } else if (wrapper.has("item") && wrapper.get("item").isJsonObject()) {
                    // Current playlist-items response format.
                    track = wrapper.getAsJsonObject("item");
                } else {
                    // Retain compatibility with older playlist response payloads.
                    track = getObject(wrapper, "track");
                }

                final Song song = parseSong(track);
                if (song != null) {
                    songs.add(song);
                }
            }

            nextUrl = nullableString(page, "next");
        }

        return Collections.unmodifiableList(songs);
    }

    private JsonObject getJson(String endpoint, String accessToken)
            throws SpotifyLibraryException {

        HttpURLConnection connection = null;

        try {
            connection = (HttpURLConnection) new URL(endpoint).openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.setRequestProperty(
                    "Authorization", "Bearer " + accessToken);
            connection.setRequestProperty("Accept", "application/json");

            final int status = connection.getResponseCode();
            final boolean success = status >= 200 && status < 300;
            final String body = readBody(success
                    ? connection.getInputStream()
                    : connection.getErrorStream());

            if (!success) {
                throw new SpotifyLibraryException(
                        describeError(status, body, connection.getHeaderField("Retry-After")));
            }

            return JsonParser.parseString(body).getAsJsonObject();

        } catch (SpotifyLibraryException ex) {
            throw ex;
        } catch (IOException | IllegalStateException ex) {
            throw new SpotifyLibraryException(
                    "Could not retrieve your Spotify library. Check your connection and try again.",
                    ex);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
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

    private String describeError(
            int status, String body, String retryAfter) {

        switch (status) {
            case HttpURLConnection.HTTP_UNAUTHORIZED:
                return "Your Spotify session expired. Reconnect Spotify and try again.";
            case HttpURLConnection.HTTP_FORBIDDEN:
                return "Spotify denied access. Check your permissions or whether you can access this playlist.";
            case HttpURLConnection.HTTP_NOT_FOUND:
                return "This Spotify playlist or collection is no longer available.";
            case 429:
                return "Spotify rate limit reached. "
                        + (retryAfter == null
                        ? "Wait a moment and try again."
                        : "Try again in " + retryAfter + " seconds.");
            default:
                final String message = getString(
                        getObject(parseError(body), "error"), "message");
                return "Spotify library request failed (HTTP " + status + "): "
                        + (message.isEmpty() ? "Unknown error." : message);
        }
    }

    private JsonObject parseError(String body) {
        try {
            return JsonParser.parseString(body).getAsJsonObject();
        } catch (RuntimeException ex) {
            return new JsonObject();
        }
    }

    private Song parseSong(JsonObject track) {
        if (track == null || track.size() == 0) {
            return null;
        }

        final String id = getString(track, "id");
        final String title = getString(track, "name");
        final JsonObject album = getObject(track, "album");

        final List<String> artistNames = new ArrayList<>();
        final List<String> artistIds = new ArrayList<>();

        boolean everyArtistHasId = true;
        for (JsonElement artistElement : getArray(track, "artists")) {
            if (artistElement == null || !artistElement.isJsonObject()) {
                continue;
            }

            final JsonObject artist = artistElement.getAsJsonObject();
            final String artistName = getString(artist, "name");
            if (!artistName.isEmpty()) {
                final String artistId = getString(artist, "id");
                artistNames.add(artistName);
                artistIds.add(artistId);
                everyArtistHasId &= !artistId.isEmpty();
            }
        }

        // Local files and unavailable tracks may not have a Spotify ID.
        if (id.isEmpty() || title.isEmpty() || artistNames.isEmpty()) {
            return null;
        }

        return new Song(
                id,
                title,
                artistNames,
                everyArtistHasId ? artistIds : Collections.<String>emptyList(),
                getString(album, "name"),
                Collections.<String>emptyList(),
                parseReleaseYear(getString(album, "release_date")),
                getString(getObject(track, "external_ids"), "isrc"),
                firstImageUrl(getArray(album, "images")));
    }

    private static int parseReleaseYear(String releaseDate) {
        if (releaseDate == null || releaseDate.length() < 4) {
            return 0;
        }

        final String year = releaseDate.substring(0, 4);
        try {
            return Integer.parseInt(year);
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private static String firstImageUrl(JsonArray images) {
        if (images.size() == 0 || !images.get(0).isJsonObject()) {
            return "";
        }
        return getString(images.get(0).getAsJsonObject(), "url");
    }

    private static void validateCredentials(
            String spotifyUserId, String accessToken)
            throws SpotifyLibraryException {

        if (spotifyUserId == null || spotifyUserId.trim().isEmpty()) {
            throw new SpotifyLibraryException(
                    "No Spotify account is connected.");
        }
        if (accessToken == null || accessToken.trim().isEmpty()) {
            throw new SpotifyLibraryException(
                    "Your Spotify session is unavailable. Reconnect Spotify.");
        }
    }

    private static String encodePathSegment(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8");
        } catch (java.io.UnsupportedEncodingException ex) {
            throw new IllegalStateException("UTF-8 is unavailable.", ex);
        }
    }

    private static JsonObject getObject(JsonObject parent, String key) {
        final JsonElement element = parent.get(key);
        return element != null && element.isJsonObject()
                ? element.getAsJsonObject()
                : new JsonObject();
    }

    private static JsonArray getArray(JsonObject parent, String key) {
        final JsonElement element = parent.get(key);
        return element != null && element.isJsonArray()
                ? element.getAsJsonArray()
                : new JsonArray();
    }

    private static String getString(JsonObject parent, String key) {
        final JsonElement element = parent.get(key);
        return element != null && element.isJsonPrimitive()
                ? element.getAsString()
                : "";
    }

    private static String nullableString(JsonObject parent, String key) {
        final JsonElement element = parent.get(key);
        return element != null && element.isJsonPrimitive()
                ? element.getAsString()
                : null;
    }

    private static boolean getBoolean(JsonObject parent, String key) {
        final JsonElement element = parent.get(key);
        return element != null && element.isJsonPrimitive()
                && element.getAsBoolean();
    }

    private static int getInt(JsonObject parent, String key) {
        final JsonElement element = parent.get(key);
        if (element == null || !element.isJsonPrimitive()) {
            return 0;
        }
        try {
            return element.getAsInt();
        } catch (NumberFormatException ex) {
            return 0;
        }
    }
}
