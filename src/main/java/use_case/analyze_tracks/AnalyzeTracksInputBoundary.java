package use_case.analyze_tracks;

/**
 * Input Boundary for the Analyze Tracks use case.
 */
public interface AnalyzeTracksInputBoundary {

  /**
   * Counts how often each artist appears across the given songs.
   *
   * @param inputData the songs to analyze
   */
  void execute(AnalyzeTracksInputData inputData);
}
