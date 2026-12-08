package use_case.export_spotify_playlist;

import entity.Playlist;

public interface ExportSpotifyPlaylistInputBoundary {
    void execute(Playlist playlist);
}