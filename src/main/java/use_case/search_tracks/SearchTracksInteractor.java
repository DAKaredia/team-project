package use_case.search_tracks;

import entity.Song;
import entity.SpotifyConnection;
import java.util.ArrayList;
import java.util.List;
import use_case.common.CurrentUserDataAccessInterface;
import use_case.connect_spotify.SpotifyConnectionDataAccessInterface;

/**
 * The Search Tracks Interactor.
 */
public class SearchTracksInteractor implements SearchTracksInputBoundary {

  static final String EMPTY_QUERY_ERROR =
      "Enter a song title, artist name, or keyword to search.";
  static final String NOT_LOGGED_IN_ERROR =
      "No Music Explorer user is currently logged in.";
  static final String NOT_CONNECTED_ERROR =
      "Connect your Spotify account to search for songs.";
  static final String SESSION_EXPIRED_ERROR =
      "Your Spotify session has expired. Disconnect and reconnect Spotify to keep searching.";

  private final CurrentUserDataAccessInterface currentUserDataAccessObject;
  private final SpotifyConnectionDataAccessInterface spotifyConnectionDataAccessObject;
  private final TrackSearchDataAccessInterface trackSearchDataAccessObject;
  private final SearchTracksOutputBoundary searchTracksPresenter;
  private final int resultLimit;

  /**
   * Creates the interactor.
   *
   * @param currentUserDataAccessObject gives the currently logged-in user
   * @param spotifyConnectionDataAccessObject gives the user's Spotify connection
   * @param trackSearchDataAccessObject performs the catalogue search
   * @param searchTracksPresenter receives the results
   * @param resultLimit the maximum number of tracks to return
   * @throws IllegalArgumentException if resultLimit is not positive
   */
  public SearchTracksInteractor(
      CurrentUserDataAccessInterface currentUserDataAccessObject,
      SpotifyConnectionDataAccessInterface spotifyConnectionDataAccessObject,
      TrackSearchDataAccessInterface trackSearchDataAccessObject,
      SearchTracksOutputBoundary searchTracksPresenter,
      int resultLimit) {

    if (resultLimit <= 0) {
      throw new IllegalArgumentException("Result limit must be positive");
    }

    this.currentUserDataAccessObject = currentUserDataAccessObject;
    this.spotifyConnectionDataAccessObject = spotifyConnectionDataAccessObject;
    this.trackSearchDataAccessObject = trackSearchDataAccessObject;
    this.searchTracksPresenter = searchTracksPresenter;
    this.resultLimit = resultLimit;
  }

  @Override
  public void execute(SearchTracksInputData inputData) {
    final String query = inputData.getQuery() == null
        ? ""
        : inputData.getQuery().trim();

    if (query.isEmpty()) {
      searchTracksPresenter.prepareFailView(EMPTY_QUERY_ERROR);
      return;
    }

    final String userId = currentUserDataAccessObject.getCurrentUserId();
    if (userId == null) {
      searchTracksPresenter.prepareFailView(NOT_LOGGED_IN_ERROR);
      return;
    }

    final SpotifyConnection connection = spotifyConnectionDataAccessObject.get(userId);
    if (connection == null) {
      searchTracksPresenter.prepareFailView(NOT_CONNECTED_ERROR);
      return;
    }
    if (connection.isExpired()) {
      searchTracksPresenter.prepareFailView(SESSION_EXPIRED_ERROR);
      return;
    }

    final List<Song> songs;
    try {
      songs = trackSearchDataAccessObject.searchTracks(
          query, resultLimit, connection.getAccessToken());
    } catch (TrackSearchException ex) {
      searchTracksPresenter.prepareFailView(ex.getMessage());
      return;
    }

    searchTracksPresenter.prepareSuccessView(
        new SearchTracksOutputData(query, toOutputData(songs)));
  }

  private List<TrackOutputData> toOutputData(List<Song> songs) {
    final List<TrackOutputData> result = new ArrayList<>();
    final int count = Math.min(songs.size(), resultLimit);

    for (int i = 0; i < count; i++) {
      final Song song = songs.get(i);
      result.add(new TrackOutputData(
          song.getTitle(),
          song.getArtists(),
          song.getAlbum(),
          song.getReleaseYear()));
    }
    return result;
  }
}
