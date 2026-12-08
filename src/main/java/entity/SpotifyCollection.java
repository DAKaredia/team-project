package entity;

/**
 * Metadata for a playlist or Liked Songs collection in a Spotify user's library.
 *
 * <p>Tracks are loaded only after the user selects a collection.
 */
public class SpotifyCollection {

    public static final String LIKED_SONGS_ID = "liked-songs";

    private final String id;
    private final String name;
    private final int trackCount;
    private final String artworkUrl;
    private final String spotifyUrl;
    private final boolean likedSongs;
    private final boolean importable;

    public SpotifyCollection(
            String id,
            String name,
            int trackCount,
            String artworkUrl,
            String spotifyUrl,
            boolean likedSongs,
            boolean importable) {

        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Collection ID cannot be empty.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Collection name cannot be empty.");
        }
        if (trackCount < 0) {
            throw new IllegalArgumentException("Track count cannot be negative.");
        }

        this.id = id;
        this.name = name;
        this.trackCount = trackCount;
        this.artworkUrl = artworkUrl == null ? "" : artworkUrl;
        this.spotifyUrl = spotifyUrl == null ? "" : spotifyUrl;
        this.likedSongs = likedSongs;
        this.importable = importable;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getTrackCount() {
        return trackCount;
    }

    public String getArtworkUrl() {
        return artworkUrl;
    }

    public String getSpotifyUrl() {
        return spotifyUrl;
    }

    public boolean isLikedSongs() {
        return likedSongs;
    }

    public boolean isImportable() {
        return importable;
    }

    @Override
    public String toString() {
        return name + " (" + trackCount + " tracks)";
    }
}
