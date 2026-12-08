package interface_adapter.export_spotify_playlist;

import interface_adapter.library.LibraryState;
import interface_adapter.library.LibraryViewModel;
import javax.swing.SwingUtilities;
import use_case.export_spotify_playlist.ExportSpotifyPlaylistOutputBoundary;

/**
 * Presenter that reports Spotify playlist export results in the Library sidebar.
 */
public class LibraryExportSpotifyPlaylistPresenter
        implements ExportSpotifyPlaylistOutputBoundary {

    private final LibraryViewModel libraryViewModel;

    /**
     * Creates a presenter targeting the Library sidebar view model.
     *
     * @param libraryViewModel the sidebar view model to update
     */
    public LibraryExportSpotifyPlaylistPresenter(LibraryViewModel libraryViewModel) {
        this.libraryViewModel = libraryViewModel;
    }

    @Override
    public void prepareSuccessView(
            final String playlistName,
            final int trackCount,
            final String spotifyUrl) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                final LibraryState state = libraryViewModel.getState();
                state.setErrorMessage("");
                state.setStatusMessage(
                        "Exported \"" + playlistName + "\" (" + trackCount
                                + (trackCount == 1 ? " track" : " tracks")
                                + ") to Spotify.");
                libraryViewModel.notifyStateChanged();
            }
        });
    }

    @Override
    public void prepareFailView(final String errorMessage) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                final LibraryState state = libraryViewModel.getState();
                state.setStatusMessage("");
                state.setErrorMessage(errorMessage == null ? "Export failed." : errorMessage);
                libraryViewModel.notifyStateChanged();
            }
        });
    }
}