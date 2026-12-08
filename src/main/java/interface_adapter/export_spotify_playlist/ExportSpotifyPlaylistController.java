package interface_adapter.export_spotify_playlist;

import entity.Playlist;
import use_case.export_spotify_playlist.ExportSpotifyPlaylistInputBoundary;

public class ExportSpotifyPlaylistController {

    private final ExportSpotifyPlaylistInputBoundary interactor;

    public ExportSpotifyPlaylistController(
            ExportSpotifyPlaylistInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(Playlist playlist) {
        interactor.execute(playlist);
    }
}