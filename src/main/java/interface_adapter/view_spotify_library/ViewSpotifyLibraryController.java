
package interface_adapter.view_spotify_library;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import use_case.view_spotify_library.ViewSpotifyLibraryInputBoundary;

/**
 * Runs Spotify library retrieval away from the Swing event thread.
 */
public class ViewSpotifyLibraryController {

    private final ViewSpotifyLibraryInputBoundary interactor;
    private final Executor executor;

    public ViewSpotifyLibraryController(
            ViewSpotifyLibraryInputBoundary interactor) {

        this(interactor, Executors.newSingleThreadExecutor(r -> {
            final Thread thread =
                    new Thread(r, "spotify-library-view");

            thread.setDaemon(true);
            return thread;
        }));
    }

    public ViewSpotifyLibraryController(
            ViewSpotifyLibraryInputBoundary interactor,
            Executor executor) {

        this.interactor = interactor;
        this.executor = executor;
    }

    public void execute() {
        executor.execute(interactor::execute);
    }
}
