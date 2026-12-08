package use_case.analyze_tracks;

import entity.Song;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Interactor for the Analyze Tracks use case. Counts, for each artist,
 * how many of the given tracks they appear on.
 */
public class AnalyzeTracksInteractor implements AnalyzeTracksInputBoundary {

  private final AnalyzeTracksOutputBoundary presenter;

  /**
   * Creates the interactor.
   *
   * @param presenter the output boundary that presents the results
   */
  public AnalyzeTracksInteractor(AnalyzeTracksOutputBoundary presenter) {
    this.presenter = presenter;
  }

  @Override
  public void execute(AnalyzeTracksInputData inputData) {
    final List<Song> songs = inputData.getSongs();

    if (songs.isEmpty()) {
      presenter.prepareFailView(
          "There are no tracks to analyze. Search for songs or open a playlist first.");
      return;
    }

    final Map<String, Integer> counts = new HashMap<>();
    for (Song song : songs) {
      for (String artist : artistsOf(song)) {
        final Integer current = counts.get(artist);
        counts.put(artist, current == null ? 1 : current + 1);
      }
    }

    presenter.prepareSuccessView(
        new AnalyzeTracksOutputData(sortByFrequency(counts), songs.size()));
  }

  /**
   * Returns a song's distinct artists, so an artist listed twice on one song
   * is only counted once for it.
   */
  private static Set<String> artistsOf(Song song) {
    final Set<String> artists = new LinkedHashSet<>();
    for (String artist : song.getArtists()) {
      if (artist != null && !artist.trim().isEmpty()) {
        artists.add(artist.trim());
      }
    }
    return artists;
  }

  private static Map<String, Integer> sortByFrequency(Map<String, Integer> counts) {
    final List<Map.Entry<String, Integer>> entries = new ArrayList<>(counts.entrySet());
    Collections.sort(entries, new Comparator<Map.Entry<String, Integer>>() {
      @Override
      public int compare(Map.Entry<String, Integer> a, Map.Entry<String, Integer> b) {
        final int byCount = Integer.compare(b.getValue(), a.getValue());
        return byCount != 0 ? byCount : a.getKey().compareToIgnoreCase(b.getKey());
      }
    });
    final Map<String, Integer> sorted = new LinkedHashMap<>();
    for (Map.Entry<String, Integer> entry : entries) {
      sorted.put(entry.getKey(), entry.getValue());
    }
    return sorted;
  }
}
