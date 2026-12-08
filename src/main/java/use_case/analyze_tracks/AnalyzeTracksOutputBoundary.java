package use_case.analyze_tracks;

/**
 * Output Boundary for the Analyze Tracks use case.
 */
public interface AnalyzeTracksOutputBoundary {

  /**
   * Presents the computed artist frequencies.
   *
   * @param outputData the frequencies and how many tracks they cover
   */
  void prepareSuccessView(AnalyzeTracksOutputData outputData);

  /**
   * Presents why no analysis could be produced.
   *
   * @param errorMessage the explanation for the user
   */
  void prepareFailView(String errorMessage);
}
