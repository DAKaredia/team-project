package use_case.search_tracks;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Data about a single track that the Search Tracks Use Case hands to the presenter,
 * so that entities do not cross the output boundary.
 */
public class TrackOutputData {

  private final String title;
  private final List<String> artistNames;
  private final String albumName;
  private final int releaseYear;

  /**
   * Creates the data for one track.
   *
   * @param title the title of the track
   * @param artistNames the names of the artists who performed the track
   * @param albumName the name of the album the track appears on
   * @param releaseYear the year the track was released, or 0 if unknown
   */
  public TrackOutputData(String title,
      List<String> artistNames,
      String albumName,
      int releaseYear) {

    this.title = title;
    this.artistNames = Collections.unmodifiableList(new ArrayList<>(artistNames));
    this.albumName = albumName;
    this.releaseYear = releaseYear;
  }

  public String getTitle() {
    return title;
  }

  public List<String> getArtistNames() {
    return artistNames;
  }

  public String getAlbumName() {
    return albumName;
  }

  /**
   * Returns the year the track was released.
   *
   * @return the release year, or 0 if unknown
   */
  public int getReleaseYear() {
    return releaseYear;
  }
}
