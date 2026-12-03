package interface_adapter.song_collection;

/**
 * One display-ready row in the Song Collection View.
 */
public class SongRow {

  private final String title;
  private final String artists;
  private final String album;
  private final String releaseYear;

  /**
   * Creates a row.
   *
   * @param title the song title
   * @param artists the artist names, ready to display
   * @param album the album name
   * @param releaseYear the release year, or "" if unknown
   */
  public SongRow(String title, String artists, String album, String releaseYear) {
    this.title = title;
    this.artists = artists;
    this.album = album;
    this.releaseYear = releaseYear;
  }

  public String getTitle() {
    return title;
  }

  public String getArtists() {
    return artists;
  }

  public String getAlbum() {
    return album;
  }

  public String getReleaseYear() {
    return releaseYear;
  }
}
