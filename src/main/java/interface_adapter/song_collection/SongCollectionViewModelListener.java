package interface_adapter.song_collection;

/**
 * Listens for changes to the {@link SongCollectionViewModel}.
 */
public interface SongCollectionViewModelListener {

  /**
   * The song collection state was updated.
   */
  void stateChanged();
}
