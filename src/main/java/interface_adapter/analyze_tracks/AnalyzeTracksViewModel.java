package interface_adapter.analyze_tracks;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Observable ViewModel for the Analyze Tracks view.
 */
public class AnalyzeTracksViewModel {

  public static final String VIEW_NAME = "analyze_tracks";

  private final List<AnalyzeTracksViewModelListener> listeners =
      new CopyOnWriteArrayList<>();
  private AnalyzeTracksState state = new AnalyzeTracksState();

  public AnalyzeTracksState getState() {
    return new AnalyzeTracksState(state);
  }

  public void setState(AnalyzeTracksState state) {
    this.state = new AnalyzeTracksState(state);
  }

  /**
   * Registers a listener for state changes.
   *
   * @param listener the listener to add
   */
  public void addListener(AnalyzeTracksViewModelListener listener) {
    if (listener != null) {
      listeners.add(listener);
    }
  }

  /**
   * Notifies all registered listeners with a snapshot of the current state.
   */
  public void fireStateChanged() {
    final AnalyzeTracksState snapshot = getState();
    for (AnalyzeTracksViewModelListener listener : listeners) {
      listener.onAnalyzeTracksStateChanged(snapshot);
    }
  }
}
