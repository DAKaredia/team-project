package interface_adapter.generate_playlist;

import entity.Playlist;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GeneratePlaylistState {

    private String playlistName = "";
    private String genreFilter = "";
    private String artistFilter = "";
    private int playlistSize = 15;
    private List<GeneratePlaylistRow> rows = Collections.emptyList();
    private String statusMessage = "";
    private String errorMessage = "";

    // The actual generated playlist, needed by the export use case.
    private Playlist generatedPlaylist;

    private boolean exporting;
    private String exportStatusMessage = "";
    private String exportErrorMessage = "";
    private String spotifyPlaylistUrl = "";

    public GeneratePlaylistState() {
    }

    public GeneratePlaylistState(GeneratePlaylistState copy) {
        this.playlistName = copy.playlistName;
        this.genreFilter = copy.genreFilter;
        this.artistFilter = copy.artistFilter;
        this.playlistSize = copy.playlistSize;
        this.rows = Collections.unmodifiableList(new ArrayList<>(copy.rows));
        this.statusMessage = copy.statusMessage;
        this.errorMessage = copy.errorMessage;
        this.generatedPlaylist = copy.generatedPlaylist;
        this.exporting = copy.exporting;
        this.exportStatusMessage = copy.exportStatusMessage;
        this.exportErrorMessage = copy.exportErrorMessage;
        this.spotifyPlaylistUrl = copy.spotifyPlaylistUrl;
    }

    public String getPlaylistName() {
        return playlistName;
    }

    public void setPlaylistName(String value) {
        playlistName = value == null ? "" : value;
    }

    public String getGenreFilter() {
        return genreFilter;
    }

    public void setGenreFilter(String value) {
        genreFilter = value == null ? "" : value;
    }

    public String getArtistFilter() {
        return artistFilter;
    }

    public void setArtistFilter(String value) {
        artistFilter = value == null ? "" : value;
    }

    public int getPlaylistSize() {
        return playlistSize;
    }

    public void setPlaylistSize(int value) {
        playlistSize = value;
    }

    public List<GeneratePlaylistRow> getRows() {
        return rows;
    }

    public void setRows(List<GeneratePlaylistRow> value) {
        rows = value == null
                ? Collections.<GeneratePlaylistRow>emptyList()
                : Collections.unmodifiableList(new ArrayList<>(value));
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    public void setStatusMessage(String value) {
        statusMessage = value == null ? "" : value;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String value) {
        errorMessage = value == null ? "" : value;
    }

    public Playlist getGeneratedPlaylist() {
        return generatedPlaylist;
    }

    public void setGeneratedPlaylist(Playlist value) {
        generatedPlaylist = value;
    }

    public boolean isExporting() {
        return exporting;
    }

    public void setExporting(boolean value) {
        exporting = value;
    }

    public String getExportStatusMessage() {
        return exportStatusMessage;
    }

    public void setExportStatusMessage(String value) {
        exportStatusMessage = value == null ? "" : value;
    }

    public String getExportErrorMessage() {
        return exportErrorMessage;
    }

    public void setExportErrorMessage(String value) {
        exportErrorMessage = value == null ? "" : value;
    }

    public String getSpotifyPlaylistUrl() {
        return spotifyPlaylistUrl;
    }

    public void setSpotifyPlaylistUrl(String value) {
        spotifyPlaylistUrl = value == null ? "" : value;
    }
}