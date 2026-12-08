
package use_case.view_spotify_library;

import entity.SpotifyCollection;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Data returned when the Spotify library has been loaded.
 */
public class ViewSpotifyLibraryOutputData {

    private final List<SpotifyCollection> collections;

    public ViewSpotifyLibraryOutputData(
            List<SpotifyCollection> collections) {

        this.collections = collections == null
                ? Collections.<SpotifyCollection>emptyList()
                : Collections.unmodifiableList(
                new ArrayList<>(collections));
    }

    public List<SpotifyCollection> getCollections() {
        return collections;
    }
}
