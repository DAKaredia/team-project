
package interface_adapter.view_spotify_library;

import entity.SpotifyCollection;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Observable state shared by the Spotify library presenter and Swing view.
 */
public class SpotifyLibraryViewModel {

    private final List<Runnable> listeners = new ArrayList<>();

    private List<SpotifyCollection> collections =
            Collections.emptyList();

    private String message = "Connect Spotify and load your library.";

    private boolean busy;

    public List<SpotifyCollection> getCollections() {
        return collections;
    }

    public String getMessage() {
        return message;
    }

    public boolean isBusy() {
        return busy;
    }

    public void setCollections(List<SpotifyCollection> values) {

        collections = values == null
                ? Collections.<SpotifyCollection>emptyList()
                : Collections.unmodifiableList(
                new ArrayList<>(values));

        notifyListeners();
    }

    public void setMessage(String value) {
        message = value == null ? "" : value;
        notifyListeners();
    }

    public void setBusy(boolean value) {
        busy = value;
        notifyListeners();
    }

    public void addListener(Runnable listener) {
        listeners.add(listener);
    }

    public void notifyListeners() {
        for (Runnable listener : listeners) {
            listener.run();
        }
    }
}
