package interface_adapter.song_collection;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for the Song Collection View.
 *
 * <p>Any use case that produces a list of songs (searching, opening a playlist, and so on)
 * shows it by having its presenter update this view model's state.
 */
public class SongCollectionViewModel {

  private final List<SongCollectionViewModelListener> listeners = new ArrayList<>();

  private SongCollectionState state = new SongCollectionState();

  public SongCollectionState getState() {
    return this.state;
  }

  public void setState(SongCollectionState state) {
    this.state = state;
  }

  /**
   * Registers a listener to be told when the state changes.
   *
   * @param listener the listener to add
   */
  public void addListener(SongCollectionViewModelListener listener) {
    listeners.add(listener);
  }

  /**
   * Tells every listener that the state has changed.
   */
  public void notifyStateChanged() {
    for (SongCollectionViewModelListener listener : listeners) {
      listener.stateChanged();
    }
  }
}
