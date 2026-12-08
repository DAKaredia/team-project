
package use_case.connect_spotify;

import data_access.spotify.SpotifyOAuthService;
import entity.SpotifyConnection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.common.CurrentUserDataAccessInterface;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ConnectSpotifyInteractorTest {

    private CurrentUserDataAccessInterface currentUser;
    private FakeSpotifyConnectionDataAccessObject dao;

    @BeforeEach
    void setUp() {
        currentUser = () -> "user-123";
        dao = new FakeSpotifyConnectionDataAccessObject();
    }

    private SpotifyConnection createConnection(long expiresAt) {
        return new SpotifyConnection(
                "spotify-123",
                "Paul",
                "access-token",
                "refresh-token",
                expiresAt,
                "user-read-private playlist-modify-private"
        );
    }

    @Test
    void successfulConnectionTest() {

        SpotifyOAuthService oauth = new SpotifyOAuthService("test") {
            @Override
            public SpotifyConnection connect() {
                return createConnection(
                        System.currentTimeMillis() + 3600000);
            }
        };

        ConnectSpotifyOutputBoundary presenter =
                new ConnectSpotifyOutputBoundary() {
                    @Override
                    public void prepareSuccessView(String name) {
                        assertEquals("Paul", name);
                    }

                    @Override
                    public void prepareFailView(String error) {
                        fail("Connection should succeed: " + error);
                    }
                };

        ConnectSpotifyInteractor interactor =
                new ConnectSpotifyInteractor(
                        currentUser, dao, oauth, presenter);

        interactor.execute();

        assertEquals(
                "Paul",
                dao.get("user-123").getDisplayName());
    }

    @Test
    void existingConnectionDoesNotAuthenticateAgainTest() {

        SpotifyConnection existing = createConnection(
                System.currentTimeMillis() + 3600000);

        dao.save("user-123", existing);

        SpotifyOAuthService oauth = new SpotifyOAuthService("test") {
            @Override
            public SpotifyConnection connect() {
                fail("Should reuse existing connection.");
                return null;
            }

            @Override
            public SpotifyConnection refresh(
                    SpotifyConnection connection) {
                fail("Should not refresh a valid connection.");
                return null;
            }
        };

        ConnectSpotifyOutputBoundary presenter =
                new ConnectSpotifyOutputBoundary() {
                    @Override
                    public void prepareSuccessView(String name) {
                        assertEquals("Paul", name);
                    }

                    @Override
                    public void prepareFailView(String error) {
                        fail("Connection should succeed: " + error);
                    }
                };

        ConnectSpotifyInteractor interactor =
                new ConnectSpotifyInteractor(
                        currentUser, dao, oauth, presenter);

        interactor.execute();

        assertSame(existing, dao.get("user-123"));
    }

    @Test
    void expiredConnectionRefreshesTest() {

        SpotifyConnection expired = createConnection(
                System.currentTimeMillis() - 3600000);

        dao.save("user-123", expired);

        SpotifyConnection refreshed = createConnection(
                System.currentTimeMillis() + 3600000);

        SpotifyOAuthService oauth = new SpotifyOAuthService("test") {
            @Override
            public SpotifyConnection refresh(
                    SpotifyConnection connection) {

                assertSame(expired, connection);
                return refreshed;
            }

            @Override
            public SpotifyConnection connect() {
                fail("Should refresh instead of reconnecting.");
                return null;
            }
        };

        ConnectSpotifyOutputBoundary presenter =
                new ConnectSpotifyOutputBoundary() {
                    @Override
                    public void prepareSuccessView(String name) {
                        assertEquals("Paul", name);
                    }

                    @Override
                    public void prepareFailView(String error) {
                        fail("Refresh should succeed: " + error);
                    }
                };

        ConnectSpotifyInteractor interactor =
                new ConnectSpotifyInteractor(
                        currentUser, dao, oauth, presenter);

        interactor.execute();

        assertSame(refreshed, dao.get("user-123"));
    }

    @Test
    void noLoggedInUserTest() {

        CurrentUserDataAccessInterface noUser = () -> null;

        SpotifyOAuthService oauth =
                new SpotifyOAuthService("test") {
                    @Override
                    public SpotifyConnection connect() {
                        fail("Should not connect.");
                        return null;
                    }
                };

        ConnectSpotifyOutputBoundary presenter =
                new ConnectSpotifyOutputBoundary() {
                    @Override
                    public void prepareSuccessView(String name) {
                        fail("Should not connect.");
                    }

                    @Override
                    public void prepareFailView(String error) {
                        assertEquals(
                                "No Music Explorer user is currently logged in.",
                                error);
                    }
                };

        ConnectSpotifyInteractor interactor =
                new ConnectSpotifyInteractor(
                        noUser, dao, oauth, presenter);

        interactor.execute();

        assertNull(dao.get("user-123"));
    }

    @Test
    void existingConnectionWithoutExportScopeReauthorizesTest() {
        SpotifyConnection oldConnection = new SpotifyConnection(
                "spotify-123", "Paul", "old-access", "old-refresh",
                System.currentTimeMillis() + 3600000, "user-read-private");
        dao.save("user-123", oldConnection);

        SpotifyConnection upgradedConnection = new SpotifyConnection(
                "spotify-123", "Paul", "new-access", "new-refresh",
                System.currentTimeMillis() + 3600000,
                "user-read-private playlist-modify-private");

        SpotifyOAuthService oauth = new SpotifyOAuthService("test") {
            @Override
            public SpotifyConnection connect() {
                return upgradedConnection;
            }

            @Override
            public SpotifyConnection refresh(SpotifyConnection connection) {
                fail("A refresh token cannot grant a new permission.");
                return null;
            }
        };

        ConnectSpotifyOutputBoundary presenter = new ConnectSpotifyOutputBoundary() {
            @Override
            public void prepareSuccessView(String name) {
                assertEquals("Paul", name);
            }

            @Override
            public void prepareFailView(String error) {
                fail("Reauthorization should succeed: " + error);
            }
        };

        new ConnectSpotifyInteractor(currentUser, dao, oauth, presenter).execute();

        assertSame(upgradedConnection, dao.get("user-123"));
    }

    private static class FakeSpotifyConnectionDataAccessObject
            implements SpotifyConnectionDataAccessInterface {

        private final Map<String, SpotifyConnection> connections =
                new HashMap<>();

        @Override
        public void save(
                String userId, SpotifyConnection connection) {
            connections.put(userId, connection);
        }

        @Override
        public SpotifyConnection get(String userId) {
            return connections.get(userId);
        }

        @Override
        public void delete(String userId) {
            connections.remove(userId);
        }
    }
}
