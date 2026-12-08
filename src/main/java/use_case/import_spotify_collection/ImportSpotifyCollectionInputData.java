
package use_case.import_spotify_collection;

import entity.SpotifyCollection;

/**
 * The selected Spotify collection.
 */
public class ImportSpotifyCollectionInputData {

    private final SpotifyCollection collection;

    public ImportSpotifyCollectionInputData(
            SpotifyCollection collection) {

        this.collection = collection;
    }

    public SpotifyCollection getCollection() {
        return collection;
    }
}
