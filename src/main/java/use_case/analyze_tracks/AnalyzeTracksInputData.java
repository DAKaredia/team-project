package use_case.analyze_tracks;

import entity.Song;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Input Data for the Analyze Tracks use case: the songs to analyze.
 */
public class AnalyzeTracksInputData {

  private final List<Song> songs;

  /**
   * Creates the input data.
   *
   * @param songs the songs to analyze (null is treated as no songs)
   */
  public AnalyzeTracksInputData(List<Song> songs) {
    this.songs = songs == null
        ? Collections.<Song>emptyList()
        : Collections.unmodifiableList(new ArrayList<>(songs));
  }

  public List<Song> getSongs() {
    return songs;
  }
}
