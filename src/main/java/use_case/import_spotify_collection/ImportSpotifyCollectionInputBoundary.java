
package use_case.import_spotify_collection;

/**
 * Input boundary for importing one Spotify collection.
 */
public interface ImportSpotifyCollectionInputBoundary {

    void execute(ImportSpotifyCollectionInputData inputData);
}
