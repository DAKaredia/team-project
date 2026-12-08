package use_case.export_spotify_playlist;

import data_access.spotify.SpotifyOAuthService;
import entity.Playlist;
import entity.Song;
import entity.SpotifyConnection;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.common.CurrentUserDataAccessInterface;
import use_case.connect_spotify.SpotifyConnectionDataAccessInterface;

import static org.junit.jupiter.api.Assertions.*;

class ExportSpotifyPlaylistInteractorTest {

    private FakeConnectionDAO connections;
    private FakeExportDAO exportDAO;
    private RecordingPresenter presenter;
    private CurrentUserDataAccessInterface currentUser;

    @BeforeEach
    void setUp() {
        connections = new FakeConnectionDAO();
        exportDAO = new FakeExportDAO();
        presenter = new RecordingPresenter();
        currentUser = () -> "app-user";
    }

    private SpotifyConnection connection(long expiresAt) {
        return new SpotifyConnection(
                "spotify-user",
                "Listener",
                "access-token",
                "refresh-token",
                expiresAt,
                "user-read-private playlist-modify-private");
    }

    private Playlist playlist() {
        return new Playlist("Road Trip", Arrays.asList(
                new Song("track-1", "First",
                        Arrays.asList("Artist A"), "Album", 2020),
                new Song("track-2", "Second",
                        Arrays.asList("Artist B"), "Album", 2021)));
    }

    private ExportSpotifyPlaylistInteractor interactor(
            SpotifyOAuthService oauth) {
        return new ExportSpotifyPlaylistInteractor(
                currentUser, connections, oauth, exportDAO, presenter);
    }

    @Test
    void exportsGeneratedPlaylistSuccessfully() {
        connections.save(
                "app-user",
                connection(System.currentTimeMillis() + 60000));

        interactor(new SpotifyOAuthService("test")).execute(playlist());

        assertEquals(
                "https://open.spotify.com/playlist/new-id", presenter.url);
        assertEquals("Road Trip", presenter.playlistName);
        assertEquals(2, presenter.trackCount);
        assertEquals(1, exportDAO.calls);
    }

    @Test
    void rejectsMissingCurrentUser() {
        currentUser = () -> null;

        interactor(new SpotifyOAuthService("test")).execute(playlist());

        assertTrue(presenter.error.contains("No Music Explorer user"));
        assertEquals(0, exportDAO.calls);
    }

    @Test
    void rejectsEmptyPlaylist() {
        connections.save(
                "app-user",
                connection(System.currentTimeMillis() + 60000));

        interactor(new SpotifyOAuthService("test"))
                .execute(new Playlist("Empty", Arrays.asList()));

        assertTrue(presenter.error.contains("Generate a playlist"));
        assertEquals(0, exportDAO.calls);
    }

    @Test
    void rejectsWhenSpotifyIsNotConnected() {
        interactor(new SpotifyOAuthService("test")).execute(playlist());

        assertTrue(presenter.error.contains("Connect your Spotify account"));
        assertEquals(0, exportDAO.calls);
    }

    @Test
    void rejectsConnectionWithoutExportPermission() {
        connections.save("app-user", new SpotifyConnection(
                "spotify-user",
                "Listener",
                "access-token",
                "refresh-token",
                System.currentTimeMillis() + 60000,
                "user-read-private"));

        interactor(new SpotifyOAuthService("test")).execute(playlist());

        assertTrue(presenter.error.contains("playlist-modify-private"));
        assertEquals(0, exportDAO.calls);
    }

    @Test
    void refreshesExpiredConnectionBeforeExport() {
        final SpotifyConnection refreshed =
                connection(System.currentTimeMillis() + 60000);

        connections.save(
                "app-user",
                connection(System.currentTimeMillis() - 60000));

        final SpotifyOAuthService oauth = new SpotifyOAuthService("test") {
            @Override
            public SpotifyConnection refresh(SpotifyConnection old) {
                return refreshed;
            }
        };

        interactor(oauth).execute(playlist());

        assertSame(refreshed, connections.get("app-user"));
        assertEquals(1, exportDAO.calls);
    }

    @Test
    void reportsSpotifyExportFailure() {
        connections.save(
                "app-user",
                connection(System.currentTimeMillis() + 60000));

        exportDAO.failure =
                new RuntimeException("Spotify API unavailable");

        interactor(new SpotifyOAuthService("test")).execute(playlist());

        assertEquals("Spotify API unavailable", presenter.error);
        assertNull(presenter.url);
    }

    private static class FakeConnectionDAO
            implements SpotifyConnectionDataAccessInterface {

        private final Map<String, SpotifyConnection> data = new HashMap<>();

        @Override
        public void save(String userId, SpotifyConnection connection) {
            data.put(userId, connection);
        }

        @Override
        public SpotifyConnection get(String userId) {
            return data.get(userId);
        }

        @Override
        public void delete(String userId) {
            data.remove(userId);
        }
    }

    private static class FakeExportDAO
            implements SpotifyPlaylistExportDataAccessInterface {

        private int calls;
        private RuntimeException failure;

        @Override
        public String exportPlaylist(Playlist playlist, String token) {
            calls++;

            if (failure != null) {
                throw failure;
            }

            assertEquals(2, playlist.size());

            return "https://open.spotify.com/playlist/new-id";
        }
    }

    private static class RecordingPresenter
            implements ExportSpotifyPlaylistOutputBoundary {

        private String playlistName;
        private int trackCount;
        private String url;
        private String error;

        @Override
        public void prepareSuccessView(
                String name, int count, String spotifyUrl) {
            playlistName = name;
            trackCount = count;
            url = spotifyUrl;
        }

        @Override
        public void prepareFailView(String message) {
            error = message;
        }
    }
}