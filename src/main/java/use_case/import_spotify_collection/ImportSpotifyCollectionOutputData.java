
package use_case.import_spotify_collection;

import entity.Playlist;

/**
 * Result of a successful collection import.
 */
public class ImportSpotifyCollectionOutputData {

    private final Playlist playlist;

    public ImportSpotifyCollectionOutputData(Playlist playlist) {
        this.playlist = playlist;
    }

    public Playlist getPlaylist() {
        return playlist;
    }
}
