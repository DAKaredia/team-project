
package use_case.import_spotify_collection;

/**
 * Output boundary for importing a Spotify collection.
 */
public interface ImportSpotifyCollectionOutputBoundary {

    void prepareSuccessView(
            ImportSpotifyCollectionOutputData outputData);

    void prepareFailView(String message);
}
