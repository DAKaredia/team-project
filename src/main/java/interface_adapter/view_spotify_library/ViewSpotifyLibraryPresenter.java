
package interface_adapter.view_spotify_library;

import javax.swing.SwingUtilities;

import use_case.view_spotify_library.ViewSpotifyLibraryOutputBoundary;
import use_case.view_spotify_library.ViewSpotifyLibraryOutputData;

/**
 * Updates the Spotify library view model.
 */
public class ViewSpotifyLibraryPresenter
        implements ViewSpotifyLibraryOutputBoundary {

    private final SpotifyLibraryViewModel viewModel;

    public ViewSpotifyLibraryPresenter(
            SpotifyLibraryViewModel viewModel) {

        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(
            ViewSpotifyLibraryOutputData data) {

        SwingUtilities.invokeLater(() -> {

            viewModel.setCollections(data.getCollections());

            viewModel.setMessage(
                    data.getCollections().size()
                            + " collections found.");

            viewModel.setBusy(false);
        });
    }

    @Override
    public void prepareFailView(String message) {

        SwingUtilities.invokeLater(() -> {

            viewModel.setMessage(message);

            viewModel.setBusy(false);
        });
    }
}
