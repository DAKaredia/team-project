package use_case.export_spotify_playlist;

public interface ExportSpotifyPlaylistOutputBoundary {
    void prepareSuccessView(String playlistName, int trackCount, String spotifyUrl);
    void prepareFailView(String errorMessage);
}