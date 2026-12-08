
package use_case.import_spotify_collection;

import entity.Playlist;
import entity.Song;
import entity.SpotifyCollection;
import entity.SpotifyConnection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import use_case.common.CurrentUserDataAccessInterface;
import use_case.connect_spotify.SpotifyConnectionDataAccessInterface;
import use_case.generate_playlist.PlaylistDataAccessInterface;
import use_case.view_spotify_library.SpotifyLibraryDataAccessInterface;
import use_case.view_spotify_library.SpotifyLibraryException;

import static org.junit.jupiter.api.Assertions.*;

class ImportSpotifyCollectionInteractorTest {

    private static final String USER_ID = "alice";
    private static final String SPOTIFY_USER_ID = "spotify-alice";
    private static final String ACCESS_TOKEN = "access-token";
    private static final String PLAYLIST_ID = "playlist-123";

    private static final Song FIRST_SONG = new Song(
            "track-1", "Test Song", Collections.singletonList("Test Artist"),
            "Test Album", 2024);
    private static final Song SECOND_SONG = new Song(
            "track-2", "Second Song", Collections.singletonList("Another Artist"),
            "Another Album", 2023);

    private final SpotifyCollection collection = new SpotifyCollection(
            PLAYLIST_ID, "My Playlist", 2, "artwork", "spotify-url", false, true);

    @Test
    void successfullyImportsCollectionAndSavesPlaylist() {
        Fixture fixture = new Fixture();
        fixture.tracks = Arrays.asList(FIRST_SONG, SECOND_SONG);

        fixture.interactor.execute(new ImportSpotifyCollectionInputData(collection));

        assertNotNull(fixture.presenter.successData);
        assertNull(fixture.presenter.failureMessage);
        assertEquals(USER_ID, fixture.savedUserId);
        assertNotNull(fixture.savedPlaylist);
        assertEquals("Spotify: My Playlist", fixture.savedPlaylist.getName());
        assertEquals("spotify:spotify-alice:playlist-123", fixture.savedPlaylist.getId());
        assertEquals(Arrays.asList(FIRST_SONG, SECOND_SONG),
                fixture.savedPlaylist.getSongs());
        assertSame(fixture.savedPlaylist,
                fixture.presenter.successData.getPlaylist());
        assertEquals(SPOTIFY_USER_ID, fixture.requestedSpotifyUserId);
        assertEquals(ACCESS_TOKEN, fixture.requestedAccessToken);
        assertSame(collection, fixture.requestedCollection);
        assertEquals(1, fixture.getTracksCalls);
        assertEquals(1, fixture.saveCalls);
    }

    @Test
    void failsWhenCurrentUserIsNullWithoutCallingOtherDependencies() {
        Fixture fixture = new Fixture();
        fixture.currentUserId = null;

        fixture.interactor.execute(new ImportSpotifyCollectionInputData(collection));

        assertFailure(fixture,
                "Please log in before importing a Spotify collection.");
        assertNoImportSideEffects(fixture);
    }

    @Test
    void failsWhenCurrentUserIsBlankWithoutCallingOtherDependencies() {
        Fixture fixture = new Fixture();
        fixture.currentUserId = "  ";

        fixture.interactor.execute(new ImportSpotifyCollectionInputData(collection));

        assertFailure(fixture,
                "Please log in before importing a Spotify collection.");
        assertNoImportSideEffects(fixture);
    }

    @Test
    void failsWhenInputDataIsNull() {
        Fixture fixture = new Fixture();

        fixture.interactor.execute(null);

        assertFailure(fixture, "Select a Spotify collection to import.");
        assertNoImportSideEffects(fixture);
    }

    @Test
    void failsWhenNoCollectionWasSelected() {
        Fixture fixture = new Fixture();

        fixture.interactor.execute(new ImportSpotifyCollectionInputData(null));

        assertFailure(fixture, "Select a Spotify collection to import.");
        assertNoImportSideEffects(fixture);
    }

    @Test
    void failsWhenCollectionIsNotImportableWithoutCallingSpotifyOrSaving() {
        Fixture fixture = new Fixture();
        SpotifyCollection notImportable = new SpotifyCollection(
                "playlist-456", "Someone Else's Playlist", 5,
                "", "", false, false);

        fixture.interactor.execute(
                new ImportSpotifyCollectionInputData(notImportable));

        assertFailure(fixture,
                "You can only import playlists that you own or collaborate on.");
        assertNoImportSideEffects(fixture);
    }

    @Test
    void failsWhenSpotifyConnectionIsMissing() {
        Fixture fixture = new Fixture();
        fixture.connection = null;

        fixture.interactor.execute(new ImportSpotifyCollectionInputData(collection));

        assertFailure(fixture,
                "Connect your Spotify account before importing a collection.");
        assertEquals(0, fixture.getTracksCalls);
        assertEquals(0, fixture.saveCalls);
    }

    @Test
    void failsWhenSpotifyConnectionHasExpired() {
        Fixture fixture = new Fixture();
        fixture.connection = new SpotifyConnection(
                SPOTIFY_USER_ID, "Alice", ACCESS_TOKEN, "refresh-token",
                System.currentTimeMillis() - 60000, "user-library-read");

        fixture.interactor.execute(new ImportSpotifyCollectionInputData(collection));

        assertFailure(fixture,
                "Your Spotify session has expired. Reconnect Spotify and try again.");
        assertEquals(0, fixture.getTracksCalls);
        assertEquals(0, fixture.saveCalls);
    }

    @Test
    void failsWhenSpotifyCannotReturnTracksAndDoesNotSavePlaylist() {
        Fixture fixture = new Fixture();
        fixture.libraryException = new SpotifyLibraryException("Spotify API error");

        fixture.interactor.execute(new ImportSpotifyCollectionInputData(collection));

        assertFailure(fixture, "Spotify API error");
        assertNull(fixture.savedPlaylist);
        assertEquals(1, fixture.getTracksCalls);
        assertEquals(0, fixture.saveCalls);
    }

    @Test
    void failsWhenPlaylistCannotBeSaved() {
        Fixture fixture = new Fixture();
        fixture.saveException = new RuntimeException("Disk error");

        fixture.interactor.execute(new ImportSpotifyCollectionInputData(collection));

        assertFailure(fixture,
                "The Spotify collection could not be saved: Disk error");
        assertNull(fixture.presenter.successData);
        assertEquals(1, fixture.getTracksCalls);
        assertEquals(1, fixture.saveCalls);
    }

    @Test
    void treatsNullTracksAsAnEmptyPlaylist() {
        Fixture fixture = new Fixture();
        fixture.tracks = null;

        fixture.interactor.execute(new ImportSpotifyCollectionInputData(collection));

        assertNotNull(fixture.savedPlaylist);
        assertTrue(fixture.savedPlaylist.isEmpty());
        assertNotNull(fixture.presenter.successData);
        assertNull(fixture.presenter.failureMessage);
    }

    @Test
    void importsAnEmptyTrackListSuccessfully() {
        Fixture fixture = new Fixture();
        fixture.tracks = Collections.emptyList();

        fixture.interactor.execute(new ImportSpotifyCollectionInputData(collection));

        assertNotNull(fixture.savedPlaylist);
        assertTrue(fixture.savedPlaylist.isEmpty());
        assertNotNull(fixture.presenter.successData);
        assertNull(fixture.presenter.failureMessage);
    }

    @Test
    void reimportingTheSameSpotifyPlaylistUsesTheSameIdAndReplacesItsTracks() {
        Fixture fixture = new Fixture();
        fixture.tracks = Collections.singletonList(FIRST_SONG);
        fixture.interactor.execute(new ImportSpotifyCollectionInputData(collection));
        Playlist firstImport = fixture.savedPlaylist;

        fixture.tracks = Collections.singletonList(SECOND_SONG);
        fixture.interactor.execute(new ImportSpotifyCollectionInputData(collection));

        assertEquals(firstImport.getId(), fixture.savedPlaylist.getId());
        assertEquals(Collections.singletonList(SECOND_SONG),
                fixture.savedPlaylist.getSongs());
        assertEquals(2, fixture.saveCalls);
        assertEquals(2, fixture.getTracksCalls);
        assertEquals(2, fixture.presenter.successCalls);
    }

    @Test
    void importsLikedSongsWhenTheCollectionIsMarkedImportable() {
        Fixture fixture = new Fixture();
        SpotifyCollection likedSongs = new SpotifyCollection(
                SpotifyCollection.LIKED_SONGS_ID, "Liked Songs", 1,
                "", "", true, true);

        fixture.interactor.execute(
                new ImportSpotifyCollectionInputData(likedSongs));

        assertNotNull(fixture.savedPlaylist);
        assertEquals("spotify:spotify-alice:liked-songs",
                fixture.savedPlaylist.getId());
        assertEquals("Spotify: Liked Songs", fixture.savedPlaylist.getName());
        assertEquals(1, fixture.savedPlaylist.size());
        assertNotNull(fixture.presenter.successData);
        assertNull(fixture.presenter.failureMessage);
    }

    @Test
    void savedPlaylistDoesNotChangeIfReturnedTrackListIsLaterModified() {
        Fixture fixture = new Fixture();
        List<Song> mutableTracks = new ArrayList<>();
        mutableTracks.add(FIRST_SONG);
        fixture.tracks = mutableTracks;

        fixture.interactor.execute(new ImportSpotifyCollectionInputData(collection));
        mutableTracks.add(SECOND_SONG);

        assertEquals(Collections.singletonList(FIRST_SONG),
                fixture.savedPlaylist.getSongs());
    }

    @Test
    void doesNotImportLikedSongsWhenTheCollectionIsMarkedNotImportable() {
        Fixture fixture = new Fixture();
        SpotifyCollection likedSongs = new SpotifyCollection(
                SpotifyCollection.LIKED_SONGS_ID, "Liked Songs", 10,
                "", "", true, false);

        fixture.interactor.execute(
                new ImportSpotifyCollectionInputData(likedSongs));

        assertFailure(fixture,
                "You can only import playlists that you own or collaborate on.");
        assertNoImportSideEffects(fixture);
    }

    private static void assertFailure(Fixture fixture, String expectedMessage) {
        assertEquals(expectedMessage, fixture.presenter.failureMessage);
        assertNull(fixture.presenter.successData);
        assertEquals(0, fixture.presenter.successCalls);
    }

    private static void assertNoImportSideEffects(Fixture fixture) {
        assertEquals(0, fixture.getTracksCalls);
        assertEquals(0, fixture.saveCalls);
        assertNull(fixture.savedPlaylist);
    }

    private static class Fixture {
        private String currentUserId = USER_ID;
        private SpotifyConnection connection = new SpotifyConnection(
                SPOTIFY_USER_ID, "Alice", ACCESS_TOKEN, "refresh-token",
                System.currentTimeMillis() + 60000, "user-library-read");
        private List<Song> tracks = Collections.singletonList(FIRST_SONG);
        private SpotifyLibraryException libraryException;
        private RuntimeException saveException;
        private Playlist savedPlaylist;
        private String savedUserId;
        private String requestedSpotifyUserId;
        private String requestedAccessToken;
        private SpotifyCollection requestedCollection;
        private int getTracksCalls;
        private int saveCalls;
        private final FakePresenter presenter = new FakePresenter();

        private final CurrentUserDataAccessInterface currentUserDAO =
                () -> currentUserId;

        private final SpotifyConnectionDataAccessInterface connectionDAO =
                new SpotifyConnectionDataAccessInterface() {
                    @Override
                    public void save(String userId, SpotifyConnection value) { }

                    @Override
                    public SpotifyConnection get(String userId) {
                        assertEquals(USER_ID, userId);
                        return connection;
                    }

                    @Override
                    public void delete(String userId) { }
                };

        private final SpotifyLibraryDataAccessInterface libraryDAO =
                new SpotifyLibraryDataAccessInterface() {
                    @Override
                    public List<SpotifyCollection> getCollections(
                            String spotifyUserId, String accessToken) {
                        return Collections.emptyList();
                    }

                    @Override
                    public List<Song> getTracks(
                            String spotifyUserId,
                            SpotifyCollection selectedCollection,
                            String accessToken) throws SpotifyLibraryException {
                        getTracksCalls++;
                        requestedSpotifyUserId = spotifyUserId;
                        requestedCollection = selectedCollection;
                        requestedAccessToken = accessToken;
                        if (libraryException != null) {
                            throw libraryException;
                        }
                        return tracks;
                    }
                };

        private final PlaylistDataAccessInterface playlistDAO =
                new PlaylistDataAccessInterface() {
                    @Override
                    public void savePlaylist(String username, Playlist playlist) {
                        saveCalls++;
                        if (saveException != null) {
                            throw saveException;
                        }
                        savedUserId = username;
                        savedPlaylist = playlist;
                    }

                    @Override
                    public List<Playlist> getPlaylists(String username) {
                        return new ArrayList<>();
                    }
                };

        private final ImportSpotifyCollectionInteractor interactor =
                new ImportSpotifyCollectionInteractor(
                        currentUserDAO, connectionDAO, libraryDAO,
                        playlistDAO, presenter);
    }

    private static class FakePresenter
            implements ImportSpotifyCollectionOutputBoundary {
        private ImportSpotifyCollectionOutputData successData;
        private String failureMessage;
        private int successCalls;

        @Override
        public void prepareSuccessView(ImportSpotifyCollectionOutputData outputData) {
            successCalls++;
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
