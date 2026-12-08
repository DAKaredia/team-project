package use_case.view_spotify_library;

import entity.Song;
import entity.SpotifyCollection;
import java.util.List;

/**
 * Gateway for reading collections and tracks from a connected Spotify account.
 */
public interface SpotifyLibraryDataAccessInterface {

    /**
     * Retrieves playlist metadata and the user's Liked Songs entry.
     *
     * @param spotifyUserId Spotify account ID used to scope cached results
     * @param accessToken current Spotify access token
     * @return playlist metadata and Liked Songs metadata
     * @throws SpotifyLibraryException if Spotify cannot provide the library
     */
    List<SpotifyCollection> getCollections(
            String spotifyUserId, String accessToken)
            throws SpotifyLibraryException;

    /**
     * Retrieves all tracks in the selected collection.
     *
     * @param spotifyUserId Spotify account ID used to scope cached results
     * @param collection selected Spotify collection
     * @param accessToken current Spotify access token
     * @return available tracks in their Spotify order
     * @throws SpotifyLibraryException if Spotify cannot provide the tracks
     */
    List<Song> getTracks(
            String spotifyUserId,
            SpotifyCollection collection,
            String accessToken) throws SpotifyLibraryException;
}
