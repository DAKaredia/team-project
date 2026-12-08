package data_access;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import entity.Playlist;
import entity.Song;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import use_case.generate_playlist.PlaylistDataAccessInterface;
import use_case.library.LibraryPlaylistDataAccessInterface;

/**
 * JSON file-backed DAO for saving and loading user playlists across sessions.
 */
public class FilePlaylistDataAccessObject implements PlaylistDataAccessInterface, LibraryPlaylistDataAccessInterface {

    private final File jsonFile;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final Map<String, List<Playlist>> userPlaylists = new HashMap<>();

    /**
     * Creates a FilePlaylistDataAccessObject backed by the given JSON file path.
     *
     * @param jsonPath path to the playlist storage file (e.g., "playlists.json")
     */
    public FilePlaylistDataAccessObject(String jsonPath) {
        this.jsonFile = new File(jsonPath);
        loadFromFile();
    }

    @Override
    public void savePlaylist(String userId, Playlist playlist) {
        if (userId == null || playlist == null) {
            return;
        }
        List<Playlist> list = userPlaylists.get(userId);
        if (list == null) {
            list = new ArrayList<>();
            userPlaylists.put(userId, list);
        }
        int existingIndex = -1;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId().equals(playlist.getId())) {
                existingIndex = i;
                break;
            }
        }
        if (existingIndex >= 0) {
            list.set(existingIndex, playlist);
        } else {
            list.add(playlist);
        }
        saveToFile();
    }

    @Override
    public Playlist getPlaylistById(String userId, String playlistId) {
        if (userId == null || playlistId == null) {
            return null;
        }
        final List<Playlist> list = userPlaylists.get(userId);
        if (list == null) {
            return null;
        }
        for (Playlist playlist : list) {
            if (playlist.getId().equals(playlistId)) {
                return playlist;
            }
        }
        return null;
    }

    @Override
    public boolean deletePlaylist(String userId, String playlistId) {
        if (userId == null || playlistId == null) {
            return false;
        }
        final List<Playlist> list = userPlaylists.get(userId);
        if (list == null) {
            return false;
        }
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId().equals(playlistId)) {
                list.remove(i);
                saveToFile();
                return true;
            }
        }
        return false;
    }

    @Override
    public List<Playlist> getPlaylists(String userId) {
        final List<Playlist> list = userPlaylists.get(userId);
        if (list == null) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(new ArrayList<>(list));
    }

    private void loadFromFile() {
        if (!jsonFile.exists() || jsonFile.length() == 0) {
            return;
        }
        try (Reader reader = new InputStreamReader(
                new FileInputStream(jsonFile), StandardCharsets.UTF_8)) {
            final JsonElement parsed = JsonParser.parseReader(reader);
            if (!parsed.isJsonObject()) {
                return;
            }
            final JsonObject root = parsed.getAsJsonObject();
            for (String userId : root.keySet()) {
                final JsonArray playlistArray = root.getAsJsonArray(userId);
                final List<Playlist> loaded = new ArrayList<>();
                for (JsonElement element : playlistArray) {
                    loaded.add(deserializePlaylist(element.getAsJsonObject()));
                }
                userPlaylists.put(userId, loaded);
            }
        } catch (IOException | RuntimeException ex) {
            userPlaylists.clear();
        }
    }

    private void saveToFile() {
        final JsonObject root = new JsonObject();
        for (String userId : userPlaylists.keySet()) {
            final JsonArray playlistArray = new JsonArray();
            for (Playlist playlist : userPlaylists.get(userId)) {
                playlistArray.add(serializePlaylist(playlist));
            }
            root.add(userId, playlistArray);
        }

        try (Writer writer = new OutputStreamWriter(
                new FileOutputStream(jsonFile), StandardCharsets.UTF_8)) {
            gson.toJson(root, writer);
        } catch (IOException ex) {
            throw new RuntimeException("Failed to persist playlists to " + jsonFile.getPath(), ex);
        }
    }

    private JsonObject serializePlaylist(Playlist playlist) {
        final JsonObject obj = new JsonObject();
        obj.addProperty("id", playlist.getId());
        obj.addProperty("name", playlist.getName());
        final JsonArray songsArr = new JsonArray();
        for (Song song : playlist.getSongs()) {
            songsArr.add(serializeSong(song));
        }
        obj.add("songs", songsArr);
        return obj;
    }

    private Playlist deserializePlaylist(JsonObject obj) {
        final String id = obj.get("id").getAsString();
        final String name = obj.get("name").getAsString();
        final List<Song> songs = new ArrayList<>();
        if (obj.has("songs") && obj.get("songs").isJsonArray()) {
            for (JsonElement element : obj.getAsJsonArray("songs")) {
                songs.add(deserializeSong(element.getAsJsonObject()));
            }
        }
        return new Playlist(id, name, songs);
    }

    private JsonObject serializeSong(Song song) {
        final JsonObject obj = new JsonObject();
        obj.addProperty("spotifyId", song.getSpotifyId());
        obj.addProperty("title", song.getTitle());
        obj.add("artists", toJsonArray(song.getArtists()));
        obj.add("artistIds", toJsonArray(song.getArtistIds()));
        obj.addProperty("album", song.getAlbum());
        obj.add("genres", toJsonArray(song.getGenres()));
        obj.addProperty("releaseYear", song.getReleaseYear());
        obj.addProperty("isrc", song.getIsrc());
        obj.addProperty("albumArtworkUrl", song.getAlbumArtworkUrl());
        return obj;
    }

    private Song deserializeSong(JsonObject obj) {
        return new Song(
                obj.get("spotifyId").getAsString(),
                obj.get("title").getAsString(),
                fromJsonArray(obj, "artists"),
                fromJsonArray(obj, "artistIds"),
                obj.has("album") ? obj.get("album").getAsString() : "",
                fromJsonArray(obj, "genres"),
                obj.has("releaseYear") ? obj.get("releaseYear").getAsInt() : 0,
                obj.has("isrc") ? obj.get("isrc").getAsString() : "",
                obj.has("albumArtworkUrl")
                        ? obj.get("albumArtworkUrl").getAsString() : ""
        );
    }

    private JsonArray toJsonArray(List<String> values) {
        final JsonArray array = new JsonArray();
        for (String value : values) {
            array.add(value);
        }
        return array;
    }

    private List<String> fromJsonArray(JsonObject obj, String field) {
        final List<String> list = new ArrayList<>();
        if (obj.has(field) && obj.get(field).isJsonArray()) {
            for (JsonElement element : obj.getAsJsonArray(field)) {
                list.add(element.getAsString());
            }
        }
        return list;
    }
}