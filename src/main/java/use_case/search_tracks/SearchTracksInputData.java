package use_case.search_tracks;

/**
 * The Input Data for the Search Tracks Use Case.
 */
public class SearchTracksInputData {

  private final String query;

  /**
   * Creates the input data.
   *
   * @param query the text the user searched for
   */
  public SearchTracksInputData(String query) {
    this.query = query;
  }

  public String getQuery() {
    return query;
  }
}
