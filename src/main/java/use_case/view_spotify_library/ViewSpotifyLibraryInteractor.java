
package use_case.view_spotify_library;

import entity.SpotifyConnection;
import entity.SpotifyCollection;

import java.util.Collections;
import java.util.List;

import use_case.common.CurrentUserDataAccessInterface;
import use_case.connect_spotify.SpotifyConnectionDataAccessInterface;

/**
 * Retrieves playlist metadata and Liked Songs metadata
 * for the active user.
 */
public class ViewSpotifyLibraryInteractor
        implements ViewSpotifyLibraryInputBoundary {

    private final CurrentUserDataAccessInterface currentUserDAO;
    private final SpotifyConnectionDataAccessInterface connectionDAO;
    private final SpotifyLibraryDataAccessInterface libraryDAO;
    private final ViewSpotifyLibraryOutputBoundary presenter;

    public ViewSpotifyLibraryInteractor(
            CurrentUserDataAccessInterface currentUserDAO,
            SpotifyConnectionDataAccessInterface connectionDAO,
            SpotifyLibraryDataAccessInterface libraryDAO,
            ViewSpotifyLibraryOutputBoundary presenter) {

        this.currentUserDAO = currentUserDAO;
        this.connectionDAO = connectionDAO;
        this.libraryDAO = libraryDAO;
        this.presenter = presenter;
    }

    @Override
    public void execute() {

        final String userId = currentUserDAO.getCurrentUserId();

        if (userId == null || userId.trim().isEmpty()) {
            presenter.prepareFailView(
                    "Please log in before viewing your Spotify library.");
            return;
        }

        final SpotifyConnection connection = connectionDAO.get(userId);

        if (connection == null) {
            presenter.prepareFailView(
                    "Connect your Spotify account first.");
            return;
        }

        if (connection.isExpired()) {
            presenter.prepareFailView(
                    "Your Spotify session has expired. "
                            + "Reconnect Spotify and try again.");
            return;
        }

        try {
            final List<SpotifyCollection> collections =
                    libraryDAO.getCollections(
                            connection.getSpotifyUserId(),
                            connection.getAccessToken());

            presenter.prepareSuccessView(
                    new ViewSpotifyLibraryOutputData(
                            collections == null
                                    ? Collections.<SpotifyCollection>emptyList()
                                    : collections));

        } catch (SpotifyLibraryException ex) {
            presenter.prepareFailView(ex.getMessage());
        }
    }
}
