package interface_adapter.search_tracks;

import interface_adapter.song_collection.SongCollectionState;
import interface_adapter.song_collection.SongCollectionViewModel;
import interface_adapter.song_collection.SongRow;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.SwingUtilities;
import use_case.search_tracks.SearchTracksOutputBoundary;
import use_case.search_tracks.SearchTracksOutputData;
import use_case.search_tracks.TrackOutputData;

/**
 * The Presenter for the Search Tracks Use Case.
 */
public class SearchTracksPresenter implements SearchTracksOutputBoundary {

  private static final String UNKNOWN_ARTIST = "Unknown artist";

  private final SongCollectionViewModel songCollectionViewModel;

  /**
   * Creates the presenter.
   *
   * @param songCollectionViewModel the view model the matching songs are shown through
   */
  public SearchTracksPresenter(SongCollectionViewModel songCollectionViewModel) {
    this.songCollectionViewModel = songCollectionViewModel;
  }

  @Override
  public void prepareSuccessView(SearchTracksOutputData outputData) {
    final List<SongRow> rows = new ArrayList<>();
    for (TrackOutputData track : outputData.getTracks()) {
      rows.add(toRow(track));
    }

    final String message = rows.isEmpty()
        ? "No songs found for \"" + outputData.getQuery() + "\"."
        : "Top " + rows.size() + (rows.size() == 1 ? " result" : " results")
            + " for \"" + outputData.getQuery() + "\"";

    showOnEventThread(rows, message);
  }

  @Override
  public void prepareFailView(String error) {
    showOnEventThread(Collections.<SongRow>emptyList(), error);
  }

  private void showOnEventThread(List<SongRow> rows, String message) {
    SwingUtilities.invokeLater(() -> {
      final SongCollectionState state = songCollectionViewModel.getState();
      state.setSongs(rows);
      state.setMessage(message);
      songCollectionViewModel.notifyStateChanged();
    });
  }

  private static SongRow toRow(TrackOutputData track) {
    final String artists = track.getArtistNames().isEmpty()
        ? UNKNOWN_ARTIST
        : String.join(", ", track.getArtistNames());

    return new SongRow(
        track.getTitle(),
        artists,
        track.getAlbumName(),
        formatReleaseYear(track.getReleaseYear()));
  }

  /**
   * Formats a release year for display, leaving it blank when unknown (0).
   */
  static String formatReleaseYear(int releaseYear) {
    return releaseYear > 0 ? String.valueOf(releaseYear) : "";
  }
}
