package interface_adapter.search_tracks;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import use_case.search_tracks.SearchTracksInputBoundary;
import use_case.search_tracks.SearchTracksInputData;

/**
 * Controller for the Search Tracks Use Case.
 *
 * <p>Searches run off the Swing event thread so the UI stays responsive while Spotify
 * responds. They run one at a time, in the order they were requested, so the results
 * left on screen always belong to the most recent search.
 */
public class SearchTracksController {

  private final SearchTracksInputBoundary searchTracksInteractor;
  private final Executor executor;

  /**
   * Creates the controller, running searches on a dedicated background thread.
   *
   * @param searchTracksInteractor the interactor to run
   */
  public SearchTracksController(SearchTracksInputBoundary searchTracksInteractor) {
    this(searchTracksInteractor, newSearchExecutor());
  }

  /**
   * Creates the controller with the given executor.
   *
   * @param searchTracksInteractor the interactor to run
   * @param executor runs each search; must run tasks one at a time, in order
   */
  public SearchTracksController(SearchTracksInputBoundary searchTracksInteractor,
      Executor executor) {
    this.searchTracksInteractor = searchTracksInteractor;
    this.executor = executor;
  }

  /**
   * Executes the Search Tracks Use Case.
   *
   * @param query the text the user searched for
   */
  public void execute(String query) {
    final SearchTracksInputData inputData = new SearchTracksInputData(query);
    executor.execute(() -> searchTracksInteractor.execute(inputData));
  }

  private static Executor newSearchExecutor() {
    return Executors.newSingleThreadExecutor(runnable -> {
      final Thread thread = new Thread(runnable, "spotify-track-search");
      thread.setDaemon(true);
      return thread;
    });
  }
}
