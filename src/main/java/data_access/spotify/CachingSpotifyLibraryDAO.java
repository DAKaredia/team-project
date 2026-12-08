
package data_access.spotify;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;

import entity.Song;
import entity.SpotifyCollection;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import use_case.view_spotify_library.SpotifyLibraryDataAccessInterface;
import use_case.view_spotify_library.SpotifyLibraryException;

/**
 * Decorator that caches Spotify collection metadata and selected collection
 * tracks in a local JSON file.
 *
 * Cache entries are scoped to the Spotify account and expire after five minutes.
 * Access tokens are never stored in the cache.
 */
public class CachingSpotifyLibraryDAO
        implements SpotifyLibraryDataAccessInterface {

    private static final long CACHE_TTL_MILLIS = 5 * 60 * 1000;

    private static final Type COLLECTION_LIST_TYPE =
            new TypeToken<List<SpotifyCollection>>() { }.getType();

    private static final Type SONG_LIST_TYPE =
            new TypeToken<List<Song>>() { }.getType();

    private final SpotifyLibraryDataAccessInterface delegate;
    private final File cacheFile;

    private final Gson gson =
            new GsonBuilder().setPrettyPrinting().create();

    private final Map<String, CacheEntry> cache = new HashMap<>();

    /**
     * Creates a caching decorator.
     *
     * @param delegate underlying Spotify library DAO
     * @param cachePath location of the JSON cache file
     */
    public CachingSpotifyLibraryDAO(
            SpotifyLibraryDataAccessInterface delegate,
            String cachePath) {

        if (delegate == null) {
            throw new IllegalArgumentException(
                    "A Spotify library delegate is required.");
        }

        if (cachePath == null || cachePath.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "A cache file path is required.");
        }

        this.delegate = delegate;
        this.cacheFile = new File(cachePath);

        loadCache();
    }

    /**
     * Retrieves Spotify collections.
     * Uses cached data when available.
     */
    @Override
    public synchronized List<SpotifyCollection> getCollections(
            String spotifyUserId,
            String accessToken) throws SpotifyLibraryException {

        final String key = collectionKey(spotifyUserId);

        final CacheEntry cached = getValidEntry(key);

        if (cached != null) {
            final List<SpotifyCollection> collections =
                    gson.fromJson(
                            cached.value,
                            COLLECTION_LIST_TYPE
                    );

            return immutableCopy(collections);
        }

        final List<SpotifyCollection> fetched =
                delegate.getCollections(
                        spotifyUserId,
                        accessToken
                );

        if (fetched == null) {
            return Collections.emptyList();
        }

        final List<SpotifyCollection> result =
                immutableCopy(fetched);

        put(key, result);

        return result;
    }

    /**
     * Retrieves tracks from a Spotify collection.
     * Uses cached data when available.
     */
    @Override
    public synchronized List<Song> getTracks(
            String spotifyUserId,
            SpotifyCollection collection,
            String accessToken)
            throws SpotifyLibraryException {

        if (collection == null) {
            throw new IllegalArgumentException(
                    "A Spotify collection is required.");
        }

        final String key =
                tracksKey(spotifyUserId, collection.getId());

        final CacheEntry cached = getValidEntry(key);

        if (cached != null) {
            final List<Song> songs =
                    gson.fromJson(
                            cached.value,
                            SONG_LIST_TYPE
                    );

            return immutableCopy(songs);
        }

        final List<Song> fetched =
                delegate.getTracks(
                        spotifyUserId,
                        collection,
                        accessToken
                );

        if (fetched == null) {
            return Collections.emptyList();
        }

        final List<Song> result =
                immutableCopy(fetched);

        put(key, result);

        return result;
    }

    /**
     * Clears all cached data belonging to one Spotify account.
     *
     * Useful when a user disconnects their Spotify account.
     *
     * @param spotifyUserId Spotify account ID
     */
    public synchronized void clearUserCache(
            String spotifyUserId) {

        if (spotifyUserId == null
                || spotifyUserId.trim().isEmpty()) {
            return;
        }

        final String prefix = userPrefix(spotifyUserId);

        final List<String> keysToRemove = new ArrayList<>();

        for (String key : cache.keySet()) {
            if (key.startsWith(prefix)) {
                keysToRemove.add(key);
            }
        }

        for (String key : keysToRemove) {
            cache.remove(key);
        }

        saveCache();
    }

    /**
     * Returns a cache entry if it has not expired.
     */
    private CacheEntry getValidEntry(String key) {

        final CacheEntry entry = cache.get(key);

        if (entry == null) {
            return null;
        }

        if (System.currentTimeMillis() - entry.cachedAt
                > CACHE_TTL_MILLIS) {

            cache.remove(key);
            saveCache();

            return null;
        }

        return entry;
    }

    /**
     * Adds an entry to the cache and persists it.
     */
    private void put(String key, Object value) {

        cache.put(
                key,
                new CacheEntry(
                        System.currentTimeMillis(),
                        gson.toJsonTree(value)
                )
        );

        saveCache();
    }

    /**
     * Loads previously cached entries from disk.
     */
    private void loadCache() {

        if (!cacheFile.exists() || cacheFile.length() == 0) {
            return;
        }

        try (Reader reader = new InputStreamReader(
                new FileInputStream(cacheFile),
                StandardCharsets.UTF_8)) {

            final JsonElement parsed =
                    JsonParser.parseReader(reader);

            if (!parsed.isJsonObject()) {
                return;
            }

            final JsonObject root = parsed.getAsJsonObject();

            for (String key : root.keySet()) {

                final JsonObject entry =
                        root.getAsJsonObject(key);

                if (entry.has("cachedAt")
                        && entry.has("value")) {

                    final long cachedAt =
                            entry.get("cachedAt").getAsLong();

                    if (System.currentTimeMillis() - cachedAt
                            <= CACHE_TTL_MILLIS) {

                        cache.put(
                                key,
                                new CacheEntry(
                                        cachedAt,
                                        entry.get("value")
                                )
                        );
                    }
                }
            }

        } catch (IOException | RuntimeException ex) {

            // A malformed cache must not prevent application startup.
            cache.clear();
        }
    }

    /**
     * Saves cached entries to disk as JSON.
     */
    private void saveCache() {

        final JsonObject root = new JsonObject();

        for (Map.Entry<String, CacheEntry> cacheEntry
                : cache.entrySet()) {

            final JsonObject entry = new JsonObject();

            entry.addProperty(
                    "cachedAt",
                    cacheEntry.getValue().cachedAt
            );

            entry.add(
                    "value",
                    cacheEntry.getValue().value
            );

            root.add(cacheEntry.getKey(), entry);
        }

        final File parent =
                cacheFile.getAbsoluteFile().getParentFile();

        if (parent != null
                && !parent.exists()
                && !parent.mkdirs()) {
            return;
        }

        try (Writer writer = new OutputStreamWriter(
                new FileOutputStream(cacheFile),
                StandardCharsets.UTF_8)) {

            gson.toJson(root, writer);

        } catch (IOException ex) {

            // Caching is optional.
            // A disk failure must not break Spotify access.
        }
    }

    /**
     * Generates a cache key for collection metadata.
     */
    private static String collectionKey(String spotifyUserId) {
        return userPrefix(spotifyUserId) + "collections";
    }

    /**
     * Generates a cache key for collection tracks.
     */
    private static String tracksKey(
            String spotifyUserId,
            String collectionId) {

        return userPrefix(spotifyUserId)
                + "tracks:"
                + collectionId;
    }

    /**
     * Generates the account-specific cache key prefix.
     */
    private static String userPrefix(String spotifyUserId) {

        if (spotifyUserId == null
                || spotifyUserId.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "A Spotify user ID is required.");
        }

        return spotifyUserId.trim() + ":";
    }

    /**
     * Returns an immutable copy of a list.
     */
    private static <T> List<T> immutableCopy(List<T> values) {

        return Collections.unmodifiableList(
                new ArrayList<>(values)
        );
    }

    /**
     * Represents one cached value.
     */
    private static final class CacheEntry {

        private final long cachedAt;
        private final JsonElement value;

        private CacheEntry(
                long cachedAt,
                JsonElement value) {

            this.cachedAt = cachedAt;
            this.value = value;
        }
    }
}
