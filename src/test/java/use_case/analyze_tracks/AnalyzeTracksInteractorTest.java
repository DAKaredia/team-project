package use_case.analyze_tracks;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import entity.Song;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class AnalyzeTracksInteractorTest {

  private static Song song(String id, String... artists) {
    return new Song(id, "Title " + id, Arrays.asList(artists), "Album", 2020);
  }

  private static final class RecordingPresenter implements AnalyzeTracksOutputBoundary {
    AnalyzeTracksOutputData success;
    String error;

    @Override
    public void prepareSuccessView(AnalyzeTracksOutputData outputData) {
      success = outputData;
    }

    @Override
    public void prepareFailView(String errorMessage) {
      error = errorMessage;
    }
  }

  @Test
  void countsArtistsMostFrequentFirst() {
    final List<Song> songs = Arrays.asList(
        song("1", "Daft Punk", "Pharrell"),
        song("2", "Daft Punk"),
        song("3", "MGMT"),
        song("4", "Pharrell", "Pharrell"));
    final RecordingPresenter presenter = new RecordingPresenter();
    new AnalyzeTracksInteractor(presenter).execute(new AnalyzeTracksInputData(songs));

    assertNotNull(presenter.success);
    assertEquals(4, presenter.success.getTrackCount());
    final Map<String, Integer> freq = presenter.success.getArtistFrequencies();
    assertEquals(Arrays.asList("Daft Punk", "Pharrell", "MGMT"),
        new ArrayList<>(freq.keySet()));
    assertEquals(Integer.valueOf(2), freq.get("Daft Punk"));
    assertEquals(Integer.valueOf(2), freq.get("Pharrell"));
    assertEquals(Integer.valueOf(1), freq.get("MGMT"));
  }

  @Test
  void failsWhenThereAreNoTracks() {
    final RecordingPresenter presenter = new RecordingPresenter();
    new AnalyzeTracksInteractor(presenter)
        .execute(new AnalyzeTracksInputData(Collections.<Song>emptyList()));

    assertNull(presenter.success);
    assertNotNull(presenter.error);
  }
}
