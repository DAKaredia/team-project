package use_case.analyze_tracks;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Output Data for the Analyze Tracks use case.
 */
public class AnalyzeTracksOutputData {

  private final Map<String, Integer> artistFrequencies;
  private final int trackCount;

  /**
   * Creates the output data.
   *
   * @param artistFrequencies artist to track count, ordered from most to least frequent
   * @param trackCount        how many tracks were analyzed
   */
  public AnalyzeTracksOutputData(Map<String, Integer> artistFrequencies, int trackCount) {
    this.artistFrequencies =
        Collections.unmodifiableMap(new LinkedHashMap<>(artistFrequencies));
    this.trackCount = trackCount;
  }

  /**
   * Returns each artist with the number of tracks they appear on,
   * ordered from most to least frequent (ties broken alphabetically).
   *
   * @return an unmodifiable, ordered map
   */
  public Map<String, Integer> getArtistFrequencies() {
    return artistFrequencies;
  }

  public int getTrackCount() {
    return trackCount;
  }
}
