
package interface_adapter.import_spotify_collection;

import entity.SpotifyCollection;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import use_case.import_spotify_collection.ImportSpotifyCollectionInputBoundary;
import use_case.import_spotify_collection.ImportSpotifyCollectionInputData;

/**
 * Runs collection imports away from the Swing event thread.
 */
public class ImportSpotifyCollectionController {

    private final ImportSpotifyCollectionInputBoundary interactor;

    private final Executor executor;

    public ImportSpotifyCollectionController(
            ImportSpotifyCollectionInputBoundary interactor) {

        this(interactor, Executors.newSingleThreadExecutor(r -> {

            final Thread thread =
                    new Thread(r, "spotify-library-import");

            thread.setDaemon(true);

            return thread;
        }));
    }

    public ImportSpotifyCollectionController(
            ImportSpotifyCollectionInputBoundary interactor,
            Executor executor) {

        this.interactor = interactor;
        this.executor = executor;
    }

    public void execute(SpotifyCollection collection) {

        executor.execute(() ->
                interactor.execute(
                        new ImportSpotifyCollectionInputData(collection)));
    }
}
