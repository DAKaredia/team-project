package use_case.export_spotify_playlist;

import entity.Playlist;

public interface SpotifyPlaylistExportDataAccessInterface {
    String exportPlaylist(Playlist playlist, String accessToken) throws Exception;
}