
package use_case.import_spotify_collection;

import entity.Playlist;
import entity.Song;
import entity.SpotifyCollection;
import entity.SpotifyConnection;

import java.util.Collections;
import java.util.List;

import use_case.common.CurrentUserDataAccessInterface;
import use_case.connect_spotify.SpotifyConnectionDataAccessInterface;
import use_case.generate_playlist.PlaylistDataAccessInterface;
import use_case.view_spotify_library.SpotifyLibraryDataAccessInterface;
import use_case.view_spotify_library.SpotifyLibraryException;

/**
 * Imports selected Spotify tracks into existing per-user playlist storage.
 */
public class ImportSpotifyCollectionInteractor
        implements ImportSpotifyCollectionInputBoundary {

    private final CurrentUserDataAccessInterface currentUserDAO;
    private final SpotifyConnectionDataAccessInterface connectionDAO;
    private final SpotifyLibraryDataAccessInterface libraryDAO;
    private final PlaylistDataAccessInterface playlistDAO;
    private final ImportSpotifyCollectionOutputBoundary presenter;

    public ImportSpotifyCollectionInteractor(
            CurrentUserDataAccessInterface currentUserDAO,
            SpotifyConnectionDataAccessInterface connectionDAO,
            SpotifyLibraryDataAccessInterface libraryDAO,
            PlaylistDataAccessInterface playlistDAO,
            ImportSpotifyCollectionOutputBoundary presenter) {

        this.currentUserDAO = currentUserDAO;
        this.connectionDAO = connectionDAO;
        this.libraryDAO = libraryDAO;
        this.playlistDAO = playlistDAO;
        this.presenter = presenter;
    }

    @Override
    public void execute(ImportSpotifyCollectionInputData inputData) {

        final String userId = currentUserDAO.getCurrentUserId();

        if (userId == null || userId.trim().isEmpty()) {
            presenter.prepareFailView(
                    "Please log in before importing a Spotify collection.");
            return;
        }

        final SpotifyCollection collection =
                inputData == null ? null : inputData.getCollection();

        if (collection == null) {
            presenter.prepareFailView(
                    "Select a Spotify collection to import.");
            return;
        }

        if (!collection.isImportable()) {
            presenter.prepareFailView(
                    "You can only import playlists that you own "
                            + "or collaborate on.");
            return;
        }

        final SpotifyConnection connection = connectionDAO.get(userId);

        if (connection == null) {
            presenter.prepareFailView(
                    "Connect your Spotify account before importing a collection.");
            return;
        }

        if (connection.isExpired()) {
            presenter.prepareFailView(
                    "Your Spotify session has expired. "
                            + "Reconnect Spotify and try again.");
            return;
        }

        try {

            final List<Song> tracks = libraryDAO.getTracks(
                    connection.getSpotifyUserId(),
                    collection,
                    connection.getAccessToken());

            final List<Song> safeTracks = tracks == null
                    ? Collections.<Song>emptyList()
                    : tracks;

            // Stable ID means re-importing updates the same playlist.
            final String playlistId =
                    "spotify:"
                            + connection.getSpotifyUserId()
                            + ":"
                            + collection.getId();

            final Playlist imported = new Playlist(
                    playlistId,
                    "Spotify: " + collection.getName(),
                    safeTracks);

            // Reuse existing playlist persistence.
            playlistDAO.savePlaylist(userId, imported);

            presenter.prepareSuccessView(
                    new ImportSpotifyCollectionOutputData(imported));

        } catch (SpotifyLibraryException ex) {

            presenter.prepareFailView(ex.getMessage());

        } catch (RuntimeException ex) {

            presenter.prepareFailView(
                    "The Spotify collection could not be saved: "
                            + ex.getMessage());
        }
    }
}
