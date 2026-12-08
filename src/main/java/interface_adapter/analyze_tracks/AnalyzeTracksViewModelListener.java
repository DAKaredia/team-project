package interface_adapter.analyze_tracks;

/**
 * Listener notified whenever {@link AnalyzeTracksViewModel} state changes.
 */
public interface AnalyzeTracksViewModelListener {

  /**
   * Called when the view model updates its state.
   *
   * @param state the latest state
   */
  void onAnalyzeTracksStateChanged(AnalyzeTracksState state);
}
