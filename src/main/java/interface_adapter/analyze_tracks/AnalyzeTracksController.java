package interface_adapter.analyze_tracks;

import entity.Song;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import use_case.analyze_tracks.AnalyzeTracksInputBoundary;
import use_case.analyze_tracks.AnalyzeTracksInputData;

/**
 * Controller for the Analyze Tracks use case. Gathers the tracks currently shown
 * in the song collection and asks the interactor to analyze them.
 */
public class AnalyzeTracksController {

  private final AnalyzeTracksInputBoundary interactor;
  private final Supplier<List<Song>> currentTracksSupplier;

  /**
   * Creates the controller.
   *
   * @param interactor            the use case to run
   * @param currentTracksSupplier supplies the tracks currently shown to the user
   */
  public AnalyzeTracksController(AnalyzeTracksInputBoundary interactor,
                                 Supplier<List<Song>> currentTracksSupplier) {
    this.interactor = interactor;
    this.currentTracksSupplier = currentTracksSupplier;
  }

  /**
   * Analyzes the artists of the tracks currently shown.
   */
  public void execute() {
    final List<Song> songs = currentTracksSupplier == null
        ? Collections.<Song>emptyList()
        : currentTracksSupplier.get();
    interactor.execute(new AnalyzeTracksInputData(songs));
  }
}
