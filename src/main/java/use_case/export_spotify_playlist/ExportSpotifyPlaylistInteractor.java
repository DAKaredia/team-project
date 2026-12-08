package use_case.export_spotify_playlist;

import data_access.spotify.SpotifyOAuthService;
import entity.Playlist;
import entity.Song;
import entity.SpotifyConnection;
import java.util.ArrayList;
import java.util.List;
import use_case.common.CurrentUserDataAccessInterface;
import use_case.connect_spotify.SpotifyConnectionDataAccessInterface;

/**
 * Exports a generated Music Explorer playlist to a new private Spotify playlist.
 */
public class ExportSpotifyPlaylistInteractor implements ExportSpotifyPlaylistInputBoundary {

    private static final String REQUIRED_SCOPE = "playlist-modify-private";

    private final CurrentUserDataAccessInterface currentUserDAO;
    private final SpotifyConnectionDataAccessInterface connectionDAO;
    private final SpotifyOAuthService oauthService;
    private final SpotifyPlaylistExportDataAccessInterface exportDAO;
    private final ExportSpotifyPlaylistOutputBoundary presenter;

    public ExportSpotifyPlaylistInteractor(
            CurrentUserDataAccessInterface currentUserDAO,
            SpotifyConnectionDataAccessInterface connectionDAO,
            SpotifyOAuthService oauthService,
            SpotifyPlaylistExportDataAccessInterface exportDAO,
            ExportSpotifyPlaylistOutputBoundary presenter) {
        this.currentUserDAO = currentUserDAO;
        this.connectionDAO = connectionDAO;
        this.oauthService = oauthService;
        this.exportDAO = exportDAO;
        this.presenter = presenter;
    }

    @Override
    public void execute(Playlist playlist) {
        final String userId = currentUserDAO.getCurrentUserId();

        if (userId == null || userId.trim().isEmpty()) {
            presenter.prepareFailView("No Music Explorer user is currently logged in.");
            return;
        }

        if (playlist == null || playlist.isEmpty()) {
            presenter.prepareFailView("Generate a playlist before exporting it.");
            return;
        }

        // Only Spotify tracks can be added to a Spotify playlist.
        final List<Song> exportableSongs = new ArrayList<>();
        for (Song song : playlist.getSongs()) {
            if (song != null && song.getSpotifyId() != null
                    && !song.getSpotifyId().trim().isEmpty()) {
                exportableSongs.add(song);
            }
        }

        if (exportableSongs.isEmpty()) {
            presenter.prepareFailView("This playlist has no Spotify tracks to export.");
            return;
        }

        try {
            SpotifyConnection connection = connectionDAO.get(userId);

            if (connection == null) {
                presenter.prepareFailView("Connect your Spotify account before exporting.");
                return;
            }

            if (!hasRequiredScope(connection.getScope())) {
                presenter.prepareFailView(
                        "Your Spotify connection needs playlist-modify-private permission. "
                                + "Disconnect and reconnect Spotify, then try again.");
                return;
            }

            // Refresh an expired token before making Spotify API requests.
            if (connection.isExpired()) {
                if (connection.getRefreshToken() != null) {
                    connection = oauthService.refresh(connection);
                } else {
                    connection = oauthService.connect();
                }
                connectionDAO.save(userId, connection);
            }

            final Playlist playlistToExport = new Playlist(
                    playlist.getId(), playlist.getName(), exportableSongs);

            final String spotifyUrl = exportDAO.exportPlaylist(
                    playlistToExport, connection.getAccessToken());

            presenter.prepareSuccessView(
                    playlist.getName(), exportableSongs.size(), spotifyUrl);

        } catch (Exception ex) {
            final String message = ex.getMessage() == null
                    ? "Spotify could not export this playlist."
                    : ex.getMessage();

            presenter.prepareFailView(message);
        }
    }

    private boolean hasRequiredScope(String scopes) {
        if (scopes == null) {
            return false;
        }

        for (String scope : scopes.split("\\s+")) {
            if (REQUIRED_SCOPE.equals(scope)) {
                return true;
            }
        }

        return false;
    }
}