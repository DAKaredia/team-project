package entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Immutable entity representing a music track retrieved from Spotify.
 */
public class Song {

    private final String spotifyId;
    private final String title;
    private final List<String> artists;
    private final List<String> artistIds;
    private final String album;
    private final List<String> genres;
    private final int releaseYear;
    private final String isrc;
    private final String albumArtworkUrl;

    /**
     * Convenience constructor when artist IDs, genres, or ISRC are not yet populated.
     *
     * @param spotifyId   the unique Spotify track ID
     * @param title       the track title
     * @param artists     the list of artist names (must be non-empty)
     * @param album       the album name
     * @param releaseYear the release year (0 if unknown)
     */
    public Song(String spotifyId,
                String title,
                List<String> artists,
                String album,
                int releaseYear) {
        this(spotifyId, title, artists, Collections.emptyList(), album,
                Collections.emptyList(), releaseYear, "", "");
    }

    /**
     * Creates a fully populated Song entity.
     *
     * @param spotifyId   the unique Spotify track ID
     * @param title       the track title
     * @param artists     the list of artist names (must be non-empty)
     * @param artistIds   the list of Spotify artist IDs
     * @param album       the album name
     * @param genres      the list of genres associated with the track's artists
     * @param releaseYear the release year (0 if unknown)
     * @param isrc        the International Standard Recording Code (empty if unavailable)
     * @throws IllegalArgumentException if spotifyId, title, or artists are null or empty
     */
    public Song(String spotifyId,
                String title,
                List<String> artists,
                List<String> artistIds,
                String album,
                List<String> genres,
                int releaseYear,
                String isrc) {
        this(spotifyId, title, artists, artistIds, album, genres,
                releaseYear, isrc, "");
    }

    /**
     * Creates a fully populated Song entity, including optional album artwork.
     *
     * @param spotifyId Spotify track ID
     * @param title track title
     * @param artists artist names
     * @param artistIds Spotify artist IDs
     * @param album album name
     * @param genres genres associated with the track's artists
     * @param releaseYear release year, or 0 if unknown
     * @param isrc International Standard Recording Code
     * @param albumArtworkUrl URL of the album artwork, or empty if unavailable
     */
    public Song(String spotifyId,
                String title,
                List<String> artists,
                List<String> artistIds,
                String album,
                List<String> genres,
                int releaseYear,
                String isrc,
                String albumArtworkUrl) {
        if (spotifyId == null || spotifyId.trim().isEmpty()) {
            throw new IllegalArgumentException("Spotify ID cannot be empty");
        }
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Song title cannot be empty");
        }
        if (artists == null || artists.isEmpty()) {
            throw new IllegalArgumentException("Song must have at least one artist");
        }
        if (releaseYear < 0) {
            throw new IllegalArgumentException("Release year cannot be negative");
        }

        this.spotifyId = spotifyId.trim();
        this.title = title.trim();
        this.artists = Collections.unmodifiableList(new ArrayList<>(artists));
        this.artistIds = artistIds == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(artistIds));
        this.album = album == null ? "" : album.trim();
        this.genres = genres == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(genres));
        this.releaseYear = releaseYear;
        this.isrc = isrc == null ? "" : isrc.trim();
        this.albumArtworkUrl = albumArtworkUrl == null ? "" : albumArtworkUrl.trim();
    }

    public String getSpotifyId() {
        return spotifyId;
    }

    /**
     * Returns the Spotify track URI required for playlist export endpoints.
     *
     * @return the URI in the form {@code spotify:track:<id>}
     */
    public String getSpotifyUri() {
        return "spotify:track:" + spotifyId;
    }

    public String getTitle() {
        return title;
    }

    public List<String> getArtists() {
        return artists;
    }

    /**
     * Returns a comma-separated display string of all artists.
     *
     * @return formatted artist names
     */
    public String getArtistsDisplay() {
        return String.join(", ", artists);
    }

    public List<String> getArtistIds() {
        return artistIds;
    }

    public String getAlbum() {
        return album;
    }

    public List<String> getGenres() {
        return genres;
    }

    public int getReleaseYear() {
        return releaseYear;
    }

    public String getIsrc() {
        return isrc;
    }

    public String getAlbumArtworkUrl() {
        return albumArtworkUrl;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Song)) {
            return false;
        }
        final Song other = (Song) obj;
        return spotifyId.equals(other.spotifyId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(spotifyId);
    }

    @Override
    public String toString() {
        return title + " - " + getArtistsDisplay();
    }
}
