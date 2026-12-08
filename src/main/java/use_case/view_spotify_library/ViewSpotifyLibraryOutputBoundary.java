
package use_case.view_spotify_library;

/**
 * Output boundary for the Spotify library use case.
 */
public interface ViewSpotifyLibraryOutputBoundary {

    void prepareSuccessView(ViewSpotifyLibraryOutputData outputData);

    void prepareFailView(String message);
}
