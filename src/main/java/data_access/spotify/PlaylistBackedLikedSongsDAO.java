
package data_access.spotify;

import entity.Playlist;
import entity.Song;

import java.util.Collections;
import java.util.List;

import use_case.generate_playlist.LikedSongsDataAccessInterface;
import use_case.generate_playlist.PlaylistDataAccessInterface;

/**
 * Reads imported Spotify Liked Songs from existing playlist persistence.
 */
public class PlaylistBackedLikedSongsDAO
        implements LikedSongsDataAccessInterface {

    private static final String LIKED_SONGS_ID_SUFFIX =
            ":liked-songs";

    private final PlaylistDataAccessInterface playlistDAO;

    public PlaylistBackedLikedSongsDAO(
            PlaylistDataAccessInterface playlistDAO) {

        if (playlistDAO == null) {
            throw new IllegalArgumentException(
                    "Playlist data access is required.");
        }

        this.playlistDAO = playlistDAO;
    }

    @Override
    public List<Song> getLikedSongs(String username) {

        if (username == null || username.trim().isEmpty()) {
            return Collections.emptyList();
        }

        final List<Playlist> playlists =
                playlistDAO.getPlaylists(username);

        for (int i = playlists.size() - 1; i >= 0; i--) {

            final Playlist playlist = playlists.get(i);

            if (playlist.getId().startsWith("spotify:")
                    && playlist.getId().endsWith(
                    LIKED_SONGS_ID_SUFFIX)) {

                return playlist.getSongs();
            }
        }

        return Collections.emptyList();
    }
}
