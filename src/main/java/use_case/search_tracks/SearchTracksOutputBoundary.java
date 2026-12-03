package use_case.search_tracks;

/**
 * Output Boundary for the Search Tracks Use Case.
 */
public interface SearchTracksOutputBoundary {

  /**
   * Prepares the success view. An empty result list is still a success.
   *
   * @param outputData the tracks that matched the search
   */
  void prepareSuccessView(SearchTracksOutputData outputData);

  /**
   * Prepares the failure view.
   *
   * @param error the explanation of the failure
   */
  void prepareFailView(String error);
}
