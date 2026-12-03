package use_case.search_tracks;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import data_access.InMemorySpotifyConnectionDataAccessObject;
import data_access.InMemoryUserDataAccessObject;
import entity.Song;
import entity.SpotifyConnection;
import entity.User;
import entity.UserFactory;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SearchTracksInteractorTest {

  private static final int LIMIT = 10;
  private static final long ONE_HOUR_MS = 3_600_000L;

  private InMemoryUserDataAccessObject userRepository;
  private InMemorySpotifyConnectionDataAccessObject connectionRepository;
  private User user;

  @BeforeEach
  void setUp() {
    userRepository = new InMemoryUserDataAccessObject();
    connectionRepository = new InMemorySpotifyConnectionDataAccessObject();

    user = new UserFactory().createNewUser("Paul", "password");
    userRepository.save(user);
    userRepository.setCurrentUsername("Paul");
  }

  private void connectSpotify(long expiresAt) {
    connectionRepository.save(user.getId(), new SpotifyConnection(
        "spotify-paul", "Paul", "token-123", "refresh", expiresAt, "user-read-private"));
  }

  private static Song song(int number) {
    return new Song("id" + number, "Song " + number,
        Arrays.asList("Artist A", "Artist B"), "Album " + number, 2001);
  }

  @Test
  void successTest() {
    connectSpotify(System.currentTimeMillis() + ONE_HOUR_MS);

    final List<Object> received = new ArrayList<>();
    final TrackSearchDataAccessInterface search = (query, limit, accessToken) -> {
      assertEquals("daft punk", query);
      assertEquals(LIMIT, limit);
      assertEquals("token-123", accessToken);
      return Collections.singletonList(song(1));
    };

    final SearchTracksOutputBoundary presenter = new SearchTracksOutputBoundary() {
      @Override
      public void prepareSuccessView(SearchTracksOutputData outputData) {
        assertEquals("daft punk", outputData.getQuery());
        assertEquals(1, outputData.getTracks().size());

        final TrackOutputData track = outputData.getTracks().get(0);
        assertEquals("Song 1", track.getTitle());
        assertEquals(Arrays.asList("Artist A", "Artist B"), track.getArtistNames());
        assertEquals("Album 1", track.getAlbumName());
        assertEquals(2001, track.getReleaseYear());
        received.add(outputData);
      }

      @Override
      public void prepareFailView(String error) {
        fail("Use case failure is unexpected: " + error);
      }
    };

    new SearchTracksInteractor(userRepository, connectionRepository, search, presenter, LIMIT)
        .execute(new SearchTracksInputData("  daft punk  "));

    assertEquals(1, received.size());
  }

  @Test
  void successNoResultsTest() {
    connectSpotify(System.currentTimeMillis() + ONE_HOUR_MS);

    final List<Object> received = new ArrayList<>();
    final SearchTracksOutputBoundary presenter = new SearchTracksOutputBoundary() {
      @Override
      public void prepareSuccessView(SearchTracksOutputData outputData) {
        assertTrue(outputData.getTracks().isEmpty());
        received.add(outputData);
      }

      @Override
      public void prepareFailView(String error) {
        fail("Use case failure is unexpected: " + error);
      }
    };

    final TrackSearchDataAccessInterface search =
        (query, limit, accessToken) -> Collections.<Song>emptyList();

    new SearchTracksInteractor(userRepository, connectionRepository, search, presenter, LIMIT)
        .execute(new SearchTracksInputData("zzzzqqqq"));

    assertEquals(1, received.size());
  }

  @Test
  void successResultsCappedAtLimitTest() {
    connectSpotify(System.currentTimeMillis() + ONE_HOUR_MS);

    final List<Song> tooMany = new ArrayList<>();
    for (int i = 1; i <= LIMIT + 5; i++) {
      tooMany.add(song(i));
    }

    final List<Object> received = new ArrayList<>();
    final SearchTracksOutputBoundary presenter = new SearchTracksOutputBoundary() {
      @Override
      public void prepareSuccessView(SearchTracksOutputData outputData) {
        assertEquals(LIMIT, outputData.getTracks().size());
        assertEquals("Song 1", outputData.getTracks().get(0).getTitle());
        received.add(outputData);
      }

      @Override
      public void prepareFailView(String error) {
        fail("Use case failure is unexpected: " + error);
      }
    };

    final TrackSearchDataAccessInterface search = (query, limit, accessToken) -> tooMany;

    new SearchTracksInteractor(userRepository, connectionRepository, search, presenter, LIMIT)
        .execute(new SearchTracksInputData("song"));

    assertEquals(1, received.size());
  }

  @Test
  void failureEmptyQueryTest() {
    connectSpotify(System.currentTimeMillis() + ONE_HOUR_MS);
    assertFailsWith(SearchTracksInteractor.EMPTY_QUERY_ERROR, "   ", searchMustNotRun());
  }

  @Test
  void failureNullQueryTest() {
    connectSpotify(System.currentTimeMillis() + ONE_HOUR_MS);
    assertFailsWith(SearchTracksInteractor.EMPTY_QUERY_ERROR, null, searchMustNotRun());
  }

  @Test
  void failureNotLoggedInTest() {
    connectSpotify(System.currentTimeMillis() + ONE_HOUR_MS);
    userRepository.setCurrentUsername(null);
    assertFailsWith(SearchTracksInteractor.NOT_LOGGED_IN_ERROR, "song", searchMustNotRun());
  }

  @Test
  void failureSpotifyNotConnectedTest() {
    assertFailsWith(SearchTracksInteractor.NOT_CONNECTED_ERROR, "song", searchMustNotRun());
  }

  @Test
  void failureSpotifySessionExpiredTest() {
    connectSpotify(System.currentTimeMillis() - 1);
    assertFailsWith(SearchTracksInteractor.SESSION_EXPIRED_ERROR, "song", searchMustNotRun());
  }

  @Test
  void failureSearchErrorTest() {
    connectSpotify(System.currentTimeMillis() + ONE_HOUR_MS);
    assertFailsWith("Could not reach Spotify.", "song", (query, limit, accessToken) -> {
      throw new TrackSearchException("Could not reach Spotify.");
    });
  }

  @Test
  void invalidLimitTest() {
    assertThrows(IllegalArgumentException.class, () -> new SearchTracksInteractor(
        userRepository, connectionRepository, searchMustNotRun(), null, 0));
  }

  private static TrackSearchDataAccessInterface searchMustNotRun() {
    return (query, limit, accessToken) -> {
      fail("Spotify should not be searched.");
      return Collections.emptyList();
    };
  }

  private void assertFailsWith(String expectedError,
      String query,
      TrackSearchDataAccessInterface search) {
    final List<String> errors = new ArrayList<>();
    final SearchTracksOutputBoundary presenter = new SearchTracksOutputBoundary() {
      @Override
      public void prepareSuccessView(SearchTracksOutputData outputData) {
        fail("Use case success is unexpected.");
      }

      @Override
      public void prepareFailView(String error) {
        errors.add(error);
      }
    };

    new SearchTracksInteractor(userRepository, connectionRepository, search, presenter, LIMIT)
        .execute(new SearchTracksInputData(query));

    assertEquals(Collections.singletonList(expectedError), errors);
  }
}
