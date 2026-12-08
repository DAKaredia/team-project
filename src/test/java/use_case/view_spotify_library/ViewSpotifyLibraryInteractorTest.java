
package use_case.view_spotify_library;

import entity.Song;
import entity.SpotifyCollection;
import entity.SpotifyConnection;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.common.CurrentUserDataAccessInterface;
import use_case.connect_spotify.SpotifyConnectionDataAccessInterface;

import static org.junit.jupiter.api.Assertions.*;

class ViewSpotifyLibraryInteractorTest {

    private static final String USER_ID = "alice";
    private static final String SPOTIFY_USER_ID = "spotify-alice";
    private static final String ACCESS_TOKEN = "access-token";

    private FakeConnections connections;
    private FakeLibrary library;
    private FakePresenter presenter;
    private ViewSpotifyLibraryInteractor interactor;
    private String currentUserId;

    @BeforeEach
    void setUp() {
        currentUserId = USER_ID;
        connections = new FakeConnections();
        library = new FakeLibrary();
        presenter = new FakePresenter();
        interactor = createInteractor(() -> currentUserId, connections, library);
    }

    @Test
    void successfullyLoadsSpotifyCollectionsAndPassesConnectionCredentials() {
        List<SpotifyCollection> collections = Arrays.asList(
                new SpotifyCollection("playlist-1", "Favorites", 10,
                        "art-1", "url-1", false, true),
                new SpotifyCollection("playlist-2", "Workout", 20,
                        "art-2", "url-2", false, true));
        library.collections = collections;

        interactor.execute();

        assertNotNull(presenter.successData);
        assertNull(presenter.failureMessage);
        assertEquals(collections, presenter.successData.getCollections());
        assertEquals(1, library.getCollectionsCalls);
        assertEquals(SPOTIFY_USER_ID, library.requestedSpotifyUserId);
        assertEquals(ACCESS_TOKEN, library.requestedAccessToken);
        assertEquals(USER_ID, connections.requestedUserId);
        assertEquals(1, connections.getCalls);
    }

    @Test
    void successfullyReturnsAnEmptyLibrary() {
        library.collections = Collections.emptyList();

        interactor.execute();

        assertNotNull(presenter.successData);
        assertTrue(presenter.successData.getCollections().isEmpty());
        assertNull(presenter.failureMessage);
    }

    @Test
    void treatsNullCollectionListAsAnEmptyList() {
        library.collections = null;

        interactor.execute();

        assertNotNull(presenter.successData);
        assertNotNull(presenter.successData.getCollections());
        assertTrue(presenter.successData.getCollections().isEmpty());
        assertNull(presenter.failureMessage);
    }

    @Test
    void failsWhenCurrentUserIsNullWithoutReadingConnectionOrLibrary() {
        currentUserId = null;

        interactor.execute();

        assertFailure(presenter,
                "Please log in before viewing your Spotify library.");
        assertEquals(0, connections.getCalls);
        assertEquals(0, library.getCollectionsCalls);
    }

    @Test
    void failsWhenCurrentUserIsBlankWithoutReadingConnectionOrLibrary() {
        currentUserId = "  ";

        interactor.execute();

        assertFailure(presenter,
                "Please log in before viewing your Spotify library.");
        assertEquals(0, connections.getCalls);
        assertEquals(0, library.getCollectionsCalls);
    }

    @Test
    void failsWhenSpotifyConnectionIsMissing() {
        connections.connection = null;

        interactor.execute();

        assertFailure(presenter, "Connect your Spotify account first.");
        assertEquals(1, connections.getCalls);
        assertEquals(0, library.getCollectionsCalls);
    }

    @Test
    void failsWhenSpotifyConnectionHasExpired() {
        connections.connection = new SpotifyConnection(
                SPOTIFY_USER_ID, "Alice", ACCESS_TOKEN, "refresh-token",
                System.currentTimeMillis() - 60000, "user-library-read");

        interactor.execute();

        assertFailure(presenter,
                "Your Spotify session has expired. Reconnect Spotify and try again.");
        assertEquals(1, connections.getCalls);
        assertEquals(0, library.getCollectionsCalls);
    }

    @Test
    void failsWhenSpotifyLibraryCannotBeLoaded() {
        library.exception = new SpotifyLibraryException("Spotify API error");

        interactor.execute();

        assertFailure(presenter, "Spotify API error");
        assertEquals(1, library.getCollectionsCalls);
    }

    @Test
    void doesNotFetchTracksWhenOnlyLoadingLibraryMetadata() {
        library.collections = Collections.singletonList(
                new SpotifyCollection("playlist-1", "Favorites", 50,
                        "", "", false, true));

        interactor.execute();

        assertEquals(0, library.getTracksCalls);
    }

    @Test
    void returnedCollectionListIsDefensivelyCopiedAndUnmodifiable() {
        java.util.ArrayList<SpotifyCollection> source =
                new java.util.ArrayList<>();
        source.add(new SpotifyCollection("playlist-1", "First", 1,
                "", "", false, true));
        library.collections = source;

        interactor.execute();
        List<SpotifyCollection> returned = presenter.successData.getCollections();
        source.add(new SpotifyCollection("playlist-2", "Second", 2,
                "", "", false, true));

        assertEquals(1, returned.size());
        assertThrows(UnsupportedOperationException.class,
                () -> returned.add(new SpotifyCollection("playlist-3", "Third", 3,
                        "", "", false, true)));
    }

    @Test
    void returnsCollectionsInTheSameOrderAsTheDataAccessObject() {
        SpotifyCollection first = new SpotifyCollection(
                "playlist-1", "First", 1, "", "", false, true);
        SpotifyCollection second = new SpotifyCollection(
                "playlist-2", "Second", 2, "", "", false, true);
        library.collections = Arrays.asList(first, second);

        interactor.execute();

        assertSame(first, presenter.successData.getCollections().get(0));
        assertSame(second, presenter.successData.getCollections().get(1));
    }

    private ViewSpotifyLibraryInteractor createInteractor(
            CurrentUserDataAccessInterface userDAO,
            SpotifyConnectionDataAccessInterface connectionDAO,
            SpotifyLibraryDataAccessInterface libraryDAO) {
        return new ViewSpotifyLibraryInteractor(
                userDAO, connectionDAO, libraryDAO, presenter);
    }

    private static SpotifyConnection validConnection() {
        return new SpotifyConnection(
                SPOTIFY_USER_ID, "Alice", ACCESS_TOKEN, "refresh-token",
                System.currentTimeMillis() + 60000, "user-library-read");
    }

    private static void assertFailure(FakePresenter presenter, String message) {
        assertEquals(message, presenter.failureMessage);
        assertNull(presenter.successData);
    }

    private static class FakeConnections implements SpotifyConnectionDataAccessInterface {
        private SpotifyConnection connection = validConnection();
        private String requestedUserId;
        private int getCalls;

        @Override
        public void save(String userId, SpotifyConnection value) { }

        @Override
        public SpotifyConnection get(String userId) {
            getCalls++;
            requestedUserId = userId;
            return connection;
        }

        @Override
        public void delete(String userId) { }
    }

    private static class FakeLibrary implements SpotifyLibraryDataAccessInterface {
        private List<SpotifyCollection> collections = Collections.emptyList();
        private SpotifyLibraryException exception;
        private String requestedSpotifyUserId;
        private String requestedAccessToken;
        private int getCollectionsCalls;
        private int getTracksCalls;

        @Override
        public List<SpotifyCollection> getCollections(
                String spotifyUserId, String accessToken)
                throws SpotifyLibraryException {
            getCollectionsCalls++;
            requestedSpotifyUserId = spotifyUserId;
            requestedAccessToken = accessToken;
            if (exception != null) {
                throw exception;
            }
            return collections;
        }

        @Override
        public List<Song> getTracks(
                String spotifyUserId,
                SpotifyCollection collection,
                String accessToken) {
            getTracksCalls++;
            return Collections.emptyList();
        }
    }

    private static class FakePresenter implements ViewSpotifyLibraryOutputBoundary {
        private ViewSpotifyLibraryOutputData successData;
        private String failureMessage;

        @Override
        public void prepareSuccessView(ViewSpotifyLibraryOutputData outputData) {
            successData = outputData;
            failureMessage = null;
        }

        @Override
        public void prepareFailView(String message) {
            failureMessage = message;
            successData = null;
        }
    }
}
