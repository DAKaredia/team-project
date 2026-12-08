package interface_adapter.export_spotify_playlist;

import interface_adapter.generate_playlist.GeneratePlaylistState;
import interface_adapter.generate_playlist.GeneratePlaylistViewModel;
import javax.swing.SwingUtilities;
import use_case.export_spotify_playlist.ExportSpotifyPlaylistOutputBoundary;

/** Updates the playlist generator's view state with export progress and results. */
public class ExportSpotifyPlaylistPresenter
        implements ExportSpotifyPlaylistOutputBoundary {

    private final GeneratePlaylistViewModel viewModel;

    public ExportSpotifyPlaylistPresenter(GeneratePlaylistViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(
            final String playlistName,
            final int trackCount,
            final String spotifyUrl) {

        SwingUtilities.invokeLater(() -> {
            final GeneratePlaylistState state = viewModel.getState();

            state.setExporting(false);
            state.setExportErrorMessage("");
            state.setSpotifyPlaylistUrl(spotifyUrl);
            state.setExportStatusMessage(
                    "Exported \"" + playlistName + "\" (" + trackCount
                            + " tracks) to Spotify.");

            viewModel.setState(state);
            viewModel.fireStateChanged();
        });
    }

    @Override
    public void prepareFailView(final String errorMessage) {
        SwingUtilities.invokeLater(() -> {
            final GeneratePlaylistState state = viewModel.getState();

            state.setExporting(false);
            state.setExportErrorMessage(errorMessage);
            state.setExportStatusMessage("");

            viewModel.setState(state);
            viewModel.fireStateChanged();
        });
    }
}