# Music Explorer

## Team Information
### Team Members
- Mandon Kahn
- Arjun Alwe
- Dayyan Karedia

---

## Project Description
Music Explorer is a desktop music discovery and playlist management app built with Java and Swing. Users can connect their Spotify account to import their liked songs, search Spotify's catalogue, organize songs into local playlists, filter and curate tracks in their library, generate personalized playlist recommendations from any playlist or selection of tracks, and export playlists back to their Spotify account.

---

### User Stories
- As a user, I want to be able to search for songs so I can discover new music.
- As a user, I want to be able to find other songs similar to those I like so I can expand my library.
- As a user, I want to be able to create and save playlists so I can group together songs I like.
- As a user, I want to be able to export playlists to Spotify so I can listen to them.
- As a user, I want to be able to see which artists appear most in my songs so I can understand my listening taste.

---

## Use Cases

### 1. Login and Logout with Spotify

#### Login
**Primary Actor:** User

**Preconditions:**
- The user has an existing account or a Spotify account that can be used for authentication.

**Trigger:**
- The user selects the Login option.

**Success Outcome:**
- The user is successfully authenticated and gains access to the application.

**Main Success Scenario:**
1. The user opens the application.
2. The user selects Login.
3. The application prompts the user to authenticate.
4. The user provides their credentials or authenticates through Spotify.
5. The application verifies the user's authentication.
6. The application redirects the user to the main interface.

**Extensions:**
- 4a. The user enters incorrect credentials. The application displays an error and prompts the user to try again.
- 4b. The user cancels the authentication process. The application returns to the login screen.

#### Logout
**Primary Actor:** User

**Preconditions:**
- The user is currently logged in.

**Trigger:**
- The user selects the Logout option.

**Success Outcome:**
- The user's session is terminated, and they are returned to the login screen.

**Main Success Scenario:**
1. The user selects Logout.
2. The application terminates the user's session.
3. The application clears the user's session information.
4. The application redirects the user to the login screen.

**Extensions:**
- 2a. An error occurs while terminating the session. The application displays an error and allows the user to retry.

### 2. Import Liked Songs
**Primary Actor:** User

**Preconditions:**
- The user is logged in.
- The user has connected their Spotify account.
- The user has granted the necessary permissions to access their liked songs.

**Trigger:**
- The user selects Import Liked Songs.

**Success Outcome:**
- The user's liked songs are retrieved from Spotify and made accessible within the application.

**Main Success Scenario:**
1. The user navigates to the music library.
2. The user selects Import Liked Songs.
3. The application sends a request to the Spotify API.
4. Spotify returns the user's liked songs.
5. The application processes and stores the retrieved song information.
6. The application displays the imported songs to the user.

**Extensions:**
- 3a. The user's Spotify account is not connected. The application prompts the user to connect their account.
- 3b. The user has not granted the necessary permissions. The application requests authorization.
- 4a. The user has no liked songs. The application informs the user that their collection is empty.
- 4b. The Spotify API request fails. The application displays an error and allows the user to retry.

### 3. Search for Songs
**Primary Actor:** User

**Preconditions:**
- The user is logged in and on the logged-in screen.
- The user has connected their Spotify account, and the Spotify session has not expired.

**Trigger:**
- The user types a query in the search bar and clicks Search (or presses Enter).

**Success Outcome:**
- The song panel below the search bar shows the top 10 songs matching the query, with each song's title, artist(s), album, and release year.

**Main Success Scenario:**
1. The user types a song title, artist name, or keyword into the search bar on the logged-in screen.
2. The user clicks Search or presses Enter.
3. The application removes extra spaces from the start and end of the query and checks that it is not empty.
4. The application checks that a user is logged in and that their Spotify account is connected and the session has not expired.
5. The application searches Spotify for tracks that match the query, in the background so the screen does not freeze.
6. Spotify returns the matching tracks.
7. The application shows up to 10 results in the song panel, with the message `Top N results for "query"`.

**Extensions:**
- 2a. The user starts a new search before the previous one finishes. Searches run one at a time in order, so the panel ends up showing the results of the latest search.
- 3a. The query is empty or only spaces. The application shows `Enter a song title, artist name, or keyword to search.`
- 4a. No user is logged in. The application shows an error saying so.
- 4b. The user has not connected Spotify. The application asks them to connect their Spotify account.
- 4c. The Spotify session has expired. The application asks the user to disconnect and reconnect Spotify.
- 5a. Spotify cannot be reached, rejects the session, limits the number of requests, or returns an unexpected response. The application shows an error explaining what went wrong, and the user can search again.
- 6a. No songs match the query. The application shows `No songs found for "query".` and an empty list.
- 7a. A song has no listed artist or no release year. The application shows `Unknown artist` or leaves the year blank.
- 7b. The user logs out. The song list is cleared, so the next user does not see it.

### 4. Generate Personalized Playlist
**Primary Actor:** User

**Preconditions:**
- The user is logged in.
- The user has connected their Spotify account so candidate tracks can be queried.
- At least one seed collection is available (imported Liked Songs, an open playlist or search view, selected tracks, or a saved playlist).

**Trigger:**
- The user clicks Get Recommendations on the logged-in screen (or chooses Get Recommendations from Selection from a track's context menu), configures options, and clicks Generate Playlist.

**Success Outcome:**
- The application generates, displays, and saves a personalized playlist of tracks similar to the chosen seed collection, along with a match percentage and short explanation for each track.

**Main Success Scenario:**
1. The user opens the Generate Personalized Playlist screen.
2. The user chooses a Seed Source (Selected Tracks, Current/Filtered View, Liked Songs, or any saved playlist), and optionally sets a playlist name, track count (1–50), genre filter, and artist filter.
3. The user clicks Generate Playlist.
4. In the background (so the UI stays responsive), the application retrieves the seed songs, fetches their audio features from ReccoBeats (using the local cache when available), and builds a taste profile using K-Means clustering along with genre and release-era preferences.
5. The application queries the Spotify API for candidate tracks, filters out unplayable or cover/karaoke tracks, and removes duplicates against the seed songs (checking Spotify ID, ISRC, and normalized title + primary artist).
6. The application scores each candidate using a weighted composite scorer (audio vector similarity, genre overlap, and release era proximity, with confidence scaling when audio features are unavailable) and re-ranks tracks for artist and sonic diversity.
7. If genre or artist filters were entered, the application narrows the ranked candidates to matching tracks.
8. The application saves the generated playlist to `playlists.json` and displays the ranked songs with Match % and match explanations.
9. When the user clicks Back, the Library sidebar refreshes so the newly generated playlist appears immediately.

**Extensions:**
- 3a. No user is logged in. The application displays an error message.
- 4a. The chosen seed source has no songs (for example, Liked Songs has not been imported yet). The application prompts the user to import their liked songs or select a non-empty source.
- 4b. There is insufficient song metadata (no audio features, genres, or release years) to build a taste profile. The application informs the user and suggests providing more songs.
- 5a. No suitable candidate tracks are found from Spotify (for example, Spotify is disconnected or the session expired). The application informs the user and suggests checking their connection or modifying preferences.
- 7a. The selected genre or artist filters produce no matching songs. The application informs the user so they can adjust or clear the filters.
- 9a. The user logs out. The generated playlist view is cleared so the next user does not see it.

### 5. Export Playlist to Spotify
**Primary Actor:** User

**Preconditions:**
- The user is logged in.
- The user has connected their Spotify account.
- The user has granted the necessary permissions to create and modify playlists.
- A playlist containing at least one song is available for export.

**Trigger:**
- The user selects a playlist and chooses Export to Spotify.

**Success Outcome:**
- The selected playlist is successfully created in the user's Spotify account with its available songs.

**Main Success Scenario:**
1. The user selects a playlist they want to export.
2. The user selects Export to Spotify.
3. The application verifies the user's Spotify authorization.
4. The application creates a new playlist in the user's Spotify account.
5. The application retrieves the Spotify identifiers for the songs in the selected playlist.
6. The application adds the songs to the newly created Spotify playlist.
7. The application confirms that the export was successful.

**Extensions:**
- 3a. The user has not connected their Spotify account. The application prompts them to authenticate.
- 3b. The user has not granted the necessary permissions. The application requests authorization.
- 5a. Some songs cannot be found on Spotify. The application informs the user and allows the export to continue with the available songs.
- 6a. An error occurs while adding songs. The application displays an error and allows the user to retry.

### 6. Library
**Primary Actor:** User

**Preconditions:**
- The user is logged in and on the logged-in screen.

**Trigger:**
- The user logs in (which loads the library sidebar) or interacts with the `Your Library` sidebar or the song table's `...` / right-click menu.

**Success Outcome:**
- The user's Liked Songs and saved playlists are listed in the sidebar, selecting any collection displays its tracks in the shared song table, and all playlist changes are saved to `playlists.json`.

**Main Success Scenario:**
1. On login, the application loads the user's Liked Songs and saved playlists into the `Your Library` sidebar along with each collection's track count.
2. The user clicks Liked Songs or any saved playlist in the sidebar to display its tracks in the song table.
3. The user can type in the live Filter bar above the table to narrow visible songs by title, artist, album, or year, and select one or more tracks using multi-select.
4. The user clicks New Playlist (or selects tracks and picks New Playlist from Selection... in the `...` / right-click menu) and enters a name to create and open a new local playlist.
5. While viewing search results or any playlist, the user selects one or more songs and clicks Add Song to Playlist (or Add to Playlist... in the `...` / right-click menu), then chooses a destination playlist.
6. While viewing an editable playlist, the user selects one or more songs and clicks Remove Song (or Remove from Playlist in the `...` / right-click menu) to remove them.
7. The user selects a saved playlist in the sidebar, clicks Delete Playlist, and confirms to delete it.
8. From the `...` / right-click menu on selected rows, the user can also open a track in Spotify, copy track details and Spotify links to the clipboard, or jump directly to Get Recommendations from Selection.
9. The application persists all changes to `playlists.json` and refreshes the sidebar and song table.

**Extensions:**
- 1a. No user is logged in. The application displays an error message.
- 4a. The entered playlist name is empty, matches `"Liked Songs"`, or duplicates an existing playlist name (case-insensitive). The application rejects the name and displays an error.
- 5a. No songs are selected, or no editable playlists exist yet. The application prompts the user to select songs or create a playlist first.
- 5b. One or more selected songs are already in the destination playlist. Duplicates are skipped; if all selected songs are already present, the application displays an error.
- 5c. The user attempts to add songs to, remove songs from, or delete Liked Songs. The application blocks the action and explains that Liked Songs cannot be modified here.
- 6a. The song table is currently displaying search results rather than an editable playlist. Remove from Playlist is disabled in the context menu and rejected if triggered from the sidebar.
- 9a. The user logs out. The library sidebar is cleared so the next user does not see the previous user's playlists.

### 7. Analyze Tracks
**Primary Actor:** User

**Preconditions:**
- The user is logged in and on the logged-in screen.
- The song table shows at least one track (for example, search results, Liked Songs, or a saved playlist).

**Trigger:**
- The user clicks Analyze Tracks on the logged-in screen.

**Success Outcome:**
- A new screen shows a pie chart of how often each artist appears in the tracks currently shown in the song table.

**Main Success Scenario:**
1. The user opens a collection of songs in the song table, such as search results or a playlist.
2. The user can type in the Filter bar to narrow the songs that are shown.
3. The user clicks Analyze Tracks.
4. The application collects the tracks currently shown in the song table, after any filter is applied.
5. The application counts how many tracks each artist appears on, counting an artist once per song, and orders the artists from most to least frequent (ties alphabetically).
6. The application opens the Analyze Tracks screen and shows an `Artist Frequency` pie chart. Each slice is labeled with the artist, track count, and percentage, and the message below the chart reads `N artists across M tracks`.
7. The user clicks Back to return to the logged-in screen, with the song table unchanged.

**Extensions:**
- 4a. The song table shows no tracks, or the filter hides all of them. The application opens the Analyze Tracks screen with an empty chart and the message `There are no tracks to analyze. Search for songs or open a playlist first.`
- 5a. A song lists the same artist more than once. The application counts that artist only once for that song.
- 6a. More than 10 different artists appear. The application shows the 10 most frequent artists as their own slices and groups the rest into an `Other (N more)` slice.

---

## Minimal Viable Product (MVP)
| Team Member | MVP Use Case |
|-------------|--------------|
| Dayyan Karedia | Use Case 1: Login and Logout with Spotify |
| Dayyan Karedia | Use Case 2: Import Liked Songs |
| Mandon Kahn | Use Case 3: Search for Songs |
| Arjun Alwe | Use Case 4: Generate Personalized Playlist |
| Dayyan Karedia | Use Case 5: Export Playlist to Spotify |
| Arjun Alwe | Use Case 6: Library |
| Mandon Kahn | Use Case 7: Analyze Tracks |

---

## Entities
### User
Represents a Music Explorer user account (username and password).

### UserFactory
Creates `User` instances while keeping entity construction decoupled from interactors.

### SpotifyConnection
Stores a user's Spotify OAuth tokens, display name, and token expiration status.

### Playlist
Represents a named collection of `Song` objects identified by a unique ID.

### Song
Represents a music track with its Spotify ID, title, artists, artist IDs, album, genres, release year, and ISRC.

### AudioFeatures
Immutable 9-dimensional audio profile for a track (acousticness, danceability, energy, instrumentalness, liveness, loudness, speechiness, tempo, and valence) with normalization to `[0, 1]^9`.

---

## API Usage
**API Name:** Spotify Web API

**Documentation:** [https://developer.spotify.com/documentation/web-api](https://developer.spotify.com/documentation/web-api)

**How it is used in the program:** Used for OAuth authentication, searching tracks, fetching candidate songs and artist genres for personalized playlist generation, importing liked songs, and exporting playlists to Spotify.

**API Name:** ReccoBeats API

**Documentation:** [https://reccobeats.com/docs](https://reccobeats.com/docs)

**How it is used in the program:** Personalized playlist generation fetches 9-D audio features (such as energy, danceability, valence, acousticness, and tempo) in batches of up to 40 tracks. Responses are cached locally in `audio_features_cache.json` using a Decorator around the audio-feature DAO (`CachingAudioFeatureDAO`).

---

## Design Diagrams
### UML Class Diagram
### Sequence Diagrams

---

## How to Run

### Prerequisites
- **Java (JDK) 8 or newer.** Check with `java -version`.
- **Maven.** Check with `mvn -version`.
- **A Spotify account**, for connecting Spotify, searching for songs, and generating recommendations. The app's Spotify integration is in Development Mode, so your Spotify account's email must be added to the app's user list in the Spotify Developer Dashboard. Ask the team member who manages the Spotify app to add you.

### Steps
1. Clone the repository and go into it:
   ```bash
   git clone [https://github.com/DAKaredia/team-project.git]
   (https://github.com/DAKaredia/team-project.git)
   cd team-project
   ```
2. Build the app:
   ```bash
   mvn compile
   ```
3. Run the app:
   ```bash
   mvn exec:java -Dexec.mainClass=app.Main
   ```
4. *(Optional)* Run the unit tests and Checkstyle checks:
   ```bash
   mvn test
   mvn checkstyle:check
   ```

You can also run the app from IntelliJ by opening `src/main/java/app/Main.java` and clicking Run.

### Where the app stores data
Files without a full path are created in the folder you run the app from (normally the project folder).

| File | What it holds | When it is written |
|------|---------------|--------------------|
| `users.csv` | App accounts. | Created the first time someone signs up. |
| `~/.music-explorer/spotify-connections.json` | Each user's saved Spotify connection. | When a user's Spotify connection is saved or changed. |
| `playlists.json` | Saved and generated playlists, grouped by user. Each playlist has an ID, name, and list of songs. | Whenever a playlist is created, updated (songs added or removed), deleted, or generated. |
| `audio_features_cache.json` | A cache of audio features (danceability, energy, tempo, and so on) from the ReccoBeats API, keyed by Spotify track ID. | When features are fetched for songs that are not already cached. Delete it to force a fresh fetch. |
