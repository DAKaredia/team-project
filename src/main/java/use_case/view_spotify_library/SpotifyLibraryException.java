package use_case.view_spotify_library;

/**
 * Represents an error while retrieving a Spotify music library.
 */
public class SpotifyLibraryException extends Exception {

    public SpotifyLibraryException(String message) {
        super(message);
    }

    public SpotifyLibraryException(String message, Throwable cause) {
        super(message, cause);
    }
}
