package use_case.search_tracks;

/**
 * Input Boundary for the Search Tracks Use Case.
 */
public interface SearchTracksInputBoundary {

  /**
   * Executes the Search Tracks Use Case.
   *
   * @param inputData the input data for this use case
   */
  void execute(SearchTracksInputData inputData);
}
