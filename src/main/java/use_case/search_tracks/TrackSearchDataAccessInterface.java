package use_case.search_tracks;

import entity.Song;
import java.util.List;

/**
 * DAO interface for searching a music catalogue for tracks.
 */
public interface TrackSearchDataAccessInterface {

  /**
   * Searches the catalogue for tracks matching the query.
   *
   * @param query the text to search for (song title, artist name, or keyword)
   * @param limit the maximum number of tracks to return
   * @param accessToken the access token authorizing the request
   * @return the matching songs, most relevant first (never null)
   * @throws TrackSearchException if the search could not be completed
   */
  List<Song> searchTracks(String query, int limit, String accessToken)
      throws TrackSearchException;
}
