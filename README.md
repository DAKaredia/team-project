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


## Design Diagrams

### UML Class Diagrams

#### 1. Login and Logout with Spotify

![Login and Logout UML](https://www.plantuml.com/plantuml/dsvg/dLJ1hjCm4BpxArRlJ2Euewgb1QaI4aWL7s0SjxAQsf6zEHJAlvEa9JLZnvHtQHNlxEpisBkhmD9pTsu46suqVGkQDhB_UKSB-koEnhuP_bp796rD-zQnELneuwpLYesp8foCRQMNPrAD367DxCttZlLEERitFpIz5QALwYIFcbvsbhK_IALfNSkMjGylz5CGqItvLh4dP--QHdkCVFKwQCiOwDL5EHZA9Ttrtzj9anD8ZcHhWYhp80geVaNE_35-CiHCLesjxspRyGVNsLhw2_eosYeLEvzB_T8nvWAYB-wtakLQAHt2T4a2iQEVe0JS1YcOd6X98S-9WVkP4uMel3Y0WKZ0ueNEraOWbaVAfnNSGOyXpDaLFwwFbWqR3SCs60sVdqPrSHD9hO4OnfGMYsNkbQP7zFvQLScRXUy77TYGnnNURoxXAVF-tZPKLTUy8W7RPzAKp0cUHMR0sC11J0dL2yY28tqqxImb5xWZunQBquSnR7b-A6S2kPAW5ZF_-yg10HmgxmSSNpIhl37IzDIouYufnB0ywiVwhxSFIT31VwwuqY3t54iQOZZHOo1UNBDQaIq1YfMsTNTkVWC0)

#### 2. Import Liked Songs

![Import Liked Songs UML](https://www.plantuml.com/plantuml/dsvg/lLXDZzis4BthLmnySjew_JWAXH7NIG03MpY8ixtJqbZBMYO5ShIjc-v_Roc96gkiA04ESbkJCs_Up7iKYNrZIHYgBsK29Ab4UBG8Ms4HVafXTwcq8NYGPypXe5LXuNiuL9hawGfRNPQOaTGg0NkMgX96N20hXRKR8YEFDU4kq-eW_qBu8O4IJmIamSZYYI2NfajEe1BPMHG8YvqYD2UH8MnoKH6Q1NnE05hGZarNdgjljIBZVfas6605qW69ZBH9nz9sgghf5rshN9YhpyC_CQkRh7VTN-tEjzqEBhCU88K0yrKAprhcBkSbcIJ-mQ15HRUydoN-yQlEiUp17-JH27FzpM_uoB9T_uWdW_Pfqp7wM2ibZYLwrfN1IXWyr5c6rZgGPIv8Z0vbNrDLqrj1mhSo17elPDcWND1QKU2_DCb8LOmqFjh3owtgtd6TsDARO9PoVdQia5HT2p7fkSdvUkrwKx5WMMqCAdgqQDvkzYbi-RShi6dctjkwpz9AjPXDag_4goEfh7kVn-ED95Mbk9RIKfFrmV-8n7jdHet28dmj2JYD5OWUI4-iGEB5vQkHo8O0-szUx_0vSjYqFqzVxSXDLl5ysHLiYPjn-IKtBDuEPnGtl2l62d3eBdUuRICXAawUY01xMJUeF9mG8bA7Jr2q28_JBcsR-JWe-ns89lsJFgEwuV8WBVqSQBA-WVvaH7OUGurxF5vKgsBzVvrxJQCzM_6CFh2Pi18NP5gXWRmfGn_P8DzJz14TpU7Tq3YsvJTu2xoN9KPCiZ_-ZXcDNKJZSLkHFKbL_2TyinyMzen3d07tTueaIHmG3-NZyoXxnVqAZulNo3bbgsj5gPEJxuKpvavjcy9HwnA5wd6RJu9x5WosNfXKC4dUyhtoYYlITZhz85kjrZFVNzDtxklNVtyvC4Si_kcQYHBExauizjqTG5wrEo3cNVpJRrkMxNwmS4Zyg9ose-EoddvPf90P58GscOvrV8BjPFeI7eWqp_pH8GRKvtqWdJWp7HnuCu8KyU_e5_PkW7a725B8iSJ23Gb89z7lkUCKFqkpPkV42mF3YSOIMU_vYUuxFSAUe_m-HyBYnmNerGeMtonQa3UeSlSVWdy0)

#### 3. Search for Songs

![Search Songs UML](https://www.plantuml.com/plantuml/dsvg/ZLF1JiCm3BtdAwmUaLeXSKNJHjbX9v3AFY1ateZM9PNZIWp6lxDbK4fN1uw9ttj-yNEcWJLnkwiLMwuHbW6Xr07X1dAeK9DvWRKdgBpR1AN2rhf6azw1gNK8CsQopotZmdXNsJU4QwKQRRPwWv0j72EjjK6OhNJ3I263TmK0P_AN_1CTyQ7qZidNDP80U2GCU19K7xqMttOxPTlrx9CNhcdvphTkfMalD8XkjM4lEOWYzvgrK7ze-H8GI_sAw362EfC3O8ISqIUPcJ4OGZVV0RXiYT3nCY3z3QuQptQzBxrpQDXw9r7YU_f6vgy6cnFZLo9pnvOj3gFsRjC_3ff6YV5rW3oV9B8KAt1xA0efO3L-7tkbHvrYfkUUOieX_9Clxv54Aug9iDqoGLhtyMlmUGxPLNRn1mRdg1mNH8r--6Fza7vYEh8VVNdCG_GGc1pZw9-Oebkrk_eJ)

#### 4. Generate Personalized Playlist

![Generate Playlist UML](https://www.plantuml.com/plantuml/dsvg/XLLDRnCn4BtxLrXxH4e44aTKDIm55QY8kj3xu9r6LhrsPC-g1Cf_9qw8bNNMdgldlVcOUJCMru70qpWOGPeCoXy1PGi1vLkva9_GeWT2kKOVd0MZVsClrmPsHWSI8ZnfkmKFWrG6GbWHUVrp9BnLpdPxh7nz1jc2Ue8DThGpA3qg0hinACJ_TzdSMaB_20hbgeSjeG-D_2Eab4VlAPjJ_DPPyiuOz1NGscD0IrNCWyRdEzUZgM0w0iAA_TuzYxzdnPpwc6hGgRgSUckt8xrte-t1xoeX3lq1HQvKItBs0GWgc6yZNOBkKRbXGDjZtpcxgUMSNAIaCtGxUe-MzZtmCSfAAGmXZJS3VzLFnv21nxPWUzq3OSJpyDNOQ_SHWKQFB3hfUWOv6MsddDTsSpdOJW_QWDUqYv29v5etR5tGX6NCCTi7Z0FERR7_7Z-3Kk3x2-EDXxLtl_Gmv_NB7O8DhHa3uTJo7GBXdlYepRco3nxkCOo69cNVMDAaSRgKgMbdJqa-gQmqX10zblTOBXPNp7fKhVBTot9PsnjHjiNOZ70PDgDaXin8c-CpMkVeLV5pt5pJ33wJ90TdRq-5lbnUbIyaJooUJL7wPYBpXKsvn4xr5hwdekMIbxwisLVf5WlPl6fclp6Hp_EuLkKJLhGaOQQpnkFpKySJPiwVo2GMvpczTxcdY9YSFb4U_sHXAhZKvVnl5Td3CNYqd9p8vasJw0TBmatlgM3sVeR2NPgKZQWUjCkaIw3KAd6DjXy78_u1)

#### 5. Export Playlist to Spotify

![Export Playlist UML](https://www.plantuml.com/plantuml/dsvg/rLR1RXen4BtlLumuqJP4xQ6NFKIXDAcGcXA9fdUpEn0NOw_6inIQvjzRlDWnMh9OQWxj3UmtR-RPRsPzQLaGrokLiMI5S6SHHi8YlC_XQbCPOhXLOgkaPM03qygmd6ypi4kfAq5Y1OKIrWwPISvgnd5Xz5J-H7YRWSAv2oAvk6Se9M71qkWiWqeKIx50w8qr8yr5WJ0iHSL8FNZ801hIVG7xdBwCaT5CHYca1Wem0BcZ4GKRoey7ZNLLymTJwrBGjebw0xZ1ecRiLtjG7gI-oc5jPBa3FcOdwhabjAWvBcSjySUDAL7by0arac3qw6z-onTH4LQ2S5eN1LgxsmxrV14hp67A9FNY39X4iHoPMdE-qti6jgdZZfG7-R8FgQ-5L8uNYGpTeBLY4NYVKVfPpaZGDbMmQk11NEu9_W-vNRVa8Mr1Zx6HVT_i_IkzhnFi20ylQyYnRuReWegQ23NVMQIFmqaEe-Y_O35qjn6QCKGPhPkUTK7xFAEmsX5gHCttKwIrB314JePXCG3HIOZvlOv6N4UEoXlncQQVrFntNHzkCOKV7lvLZmSPoISSMT91VC2HGpi3uMA_cYNgK8B_SQo8o7kTgHV84NHSzhjOJvcppTsl7MjKSekYoNFOw3jQQ7ZZRrNRub4wtqZzOqayXd1EQE_xk96MfLuSWNRKwCkubWexZc8o-uu51tYt8GByy0IkD4kMU2ZVCqJKHY_20FBEVZfll-6U7T6YlvwfRmKPtVkXrfRELZfdd5RAjc7zbh-4etkugIIX7N8EoZmjsy9KBG7INZcqC-tC68KYTjEfXyrWS97qZZar_y_FVxq8aIkeks-JE9AwD9MfrM_fWIapC8qjwSFJ_OpojvH0bFOiI-Vh9782Evv62TLualRZAMbEEIM9dacOP9umtG6fo3-y5z48zB-Wzwu7PZ20tkkUcuSf7NlXa933N2f6ie0kHCmKDWy6cyRIdeuvh8MIfM2q87JfXntQx19rMQ_KRm00)

#### 6. Library

![Library UML](https://www.plantuml.com/plantuml/dsvg/XLJ1YXGn4BtdAue-2ZtenPCiEuuU6XGNHxrdq-KI9fqCIOLbTVrt4oJIdQgbBmDTzTvBrQkQkasa8-N5ARBa4BudX9CkFszXX4_sFkhuf5IwM7_LKIzWd4xfI1JjVIQSJF1d-mlXjL9NRIxw0M6OF67ygGt2STPNmfW6-Aq0u1-vgPw2fnYSmyXpTn4JUf9IFom-VWupEfuwaoPSXU-SVd8sqKIuhCBdu1zEzM53DdYcnn2zRCr-3O_gpwhdPjl_LcqpeHKt-Mkczo7xkNpmsgUAruQ2qFANJ8NxGPCMcZldPIaO8VCjbkfIHsPrbNnN6CSqnQfoD0PJcXga8vnoZEYfs145C5E_u5pTJ09sO-z7JvPiSxTlj9jDPR8TWt6yaKSX1U7Ty-4WZ4QnKDNTwrecoTxk4sNRTZZoi0NmuN33rqx6zIkuWsBhgFe_Uu4_lr0gnvQk-4de0nMrlGxh3mZZ2CEhONieb70VcfPu6LXifTnkXTgVziOinORCe3MfL2F0y6ROlAfUydsBkaK_vyNz1G00)

#### 7. Analyze Tracks

![Analyze Tracks UML](https://www.plantuml.com/plantuml/dsvg/pLTVR-Cs37_tfo3oikxM5BUd0KOHN9RrW03NRK1ktUEWoAmZd29v8jrRr_MxhxB7EbOiRy1UxgqLoHz__4EQUKUi0hT7Mx1XY_0B8MmK8NnNmjef-_WdmiUWz2SgmE8z0ti8fZumL2QWPkDT0VJ9k4O5TOJcHLFLkED7Yn3bojKMJpMqLKHhvc3sBUDMUxSpBpxU5eKOmsBh6CEzqWZhIZMCWHRmL03qniAhfxNnZeEt5aEl0h044-sLPX_AiVBMDIr_xrjNgV0esheD0Htt6hksQQp15qFvw_g38RxUULUlLht9Du1_e6uPBxukuS6RAZu_5nc2FmSaT7pAxy7WvrjVeKtetSdxI54vLMFuH_ykUH56JS161TorMYDrG1U-vQRb7nIhnCrFhmBXFmPvhupj43047swHIDLOmew3SVLio6aSy2JGTzkRNt_xSNrx8pWIeZN4w31G2LsYfu6YA6gjn8nOCIPnxUAREAoHu_-nHZDQ95fPl2H5ggg4ouLG5xCSwGJYtWJie3S7vMgiphl83Fq_2poarxkK-G2V3orNobHnw5nzK84_nasHrf6iqIX5t4IrNNnPYVmuRgEJCcq4CzOg4TD8VEuzIMsDlLUAI2cJ0LEKSfpFKViXc2OeikD_6fJ1pP1Lg_PequHgtpekOo-SyFWGDON5E8jHFKfwW_dX74Jd--JvT1FBvq0MyD2P-RqAJ-cQD6vw4MtbFPEhH5cM-f2uHdRhv8OJGl-JJZviSIDnVudBU8XgI1jvLrC9muVjT7wYJCP7f3buuP_Wgy26-7t0trjqsiGHkrNDTS_v4c8bwvDTpX5eCzNkwnGe4ij0YKr7wsmQahw-SMpOuFYkYC7sUb_5EsYf5I7i--eQ952k0dDiB1xHiOgd3nNP7hsw-cirUtnaZWInopTpxlnPBkSSGWbQMKiv--XvbUcSQ1jGCMRZ5U_vuIXbM0a2KcivZpNF9A2gvcsp3PeFGpGMtox0BvUmU7jrzMRHTGIK_RnqRV5QfylkDeDZt9cNiJEw_xDLZTd9d4Wbj4qbfBB6wPwEh3uRrWUaUSz9FkIBFkzL38UFLJPtGo1lbij9Jt9WzpTRrZn9_RzSFYKup-RU97p4wHWiYSCxLiPD1J9CNzxrXDbyUQdTamvcFvcwV7q2kWf3nYOfJMMeiUgnxz6kQRMtjlzv1jJ_aAc0FV01GR-E_EmkaEOFgD4y8BsMaJlbuXswgZtQlm40)


### Sequence Diagrams
#### 1. Login and Logout
![Login and Logout](https://img.plantuml.biz/plantuml/dsvg/dLPTRzem57sFbFzmrKaLI6KR_HghnDGsj1rJMQkXxeaNDxbGgyRER0VM_VfTcq0210P3AesJSwwFpxaskJIMQPkDHHXORWN2aq6867qrB-1UZRY4G_TVPHOQqCTV6SeOeSFPIBDn68I1UUKoPJI0PnQ_ZhJAP18feJIyQs8JZx4CIN38Cc5lbRJVsHZX6zfhpRWqq5DIRK3s-H-ISrn-ci-Y9MfebH-O5vQeAPSZ639XbkOskVWhhTKqLzZw_7mwP5MeUpwaFudNIYUeS_XPw-pvqyUjy5KFJfednwUdLPH7Cfx7F6NI_YUhB6tpIaeCvsQEZvFaV5WvmrLibTv3qGo_cnQFtKd57KsUhgbejfgjuxFD-Dt2yjYlo0XRqiBEyOGrD-9tKjtX4qvLzt0lPsojBfNTfR4yhEp0-eeSf6AgC60k6BVvTHYaHSF0WJy3VdASmeU1fC48awuV7m0pu2wg23cOJes8PjDA2DIU45ajjXEwqgBsSZoX6AxGRhb0ftSWErSF7kf6T5s1wwVAyk4RQP45t8tMuIjg7ZKQT18yPJ5Q8JaRUYf1OU1muDtfCSb6gFtDcLCzPtExdH-gxROREiNG-E9jX0kuSQKXrfZG99ovQX0B7hzwMMJ5GHXuA56SaKJ1tnXd5ciPLP9qeXv1oeoPKXVKmy1Z25juM69u7LsPPhR3BAlx5k0JPd79yXAL2kKE-ohSM7FzvaxnnUHrqZj2MundAtICngeCl_GQNSfCYBflGM5dTwb9OUWw7UZnV3amvcRCRFmI1a2VPLsBNAXmgf6omLl6XVEgXdJSwnuQGtdKP-G2xhplGVvBjqZnlK7hxzmuRgq-a8TE57LGtv91qGkJj0rgUJKgq2Wox72J2lO6miVi9my3QWpwLItbEc629rKhAHmc3L6cDJ6USZlBlgupytOcvZo2Rf83vu_MGZ1iWWcKTWTI3oXPpcKdi_jP79F3tczlt4DcYyQgjlmfJLopbOyKRxupsqmv9Gsh6scRt-KwPBWaTnEiREdvBdIlD9NRC2gs7ArZyvxxrmxRTqzL99w7i5S0zOqhNmyX4iZqUWP70zbNSXIvSzjtHFd97T9R5vL-9Di5dGAx9RUSsW-qcPPWLR7pmk2IKgCtqRy0)](https://editor.plantuml.com/uml/dLPTRzem57sFbFzmrKaLI6KR_HghnDGsj1rJMQkXxeaNDxbGgyRER0VM_VfTcq0210P3AesJSwwFpxaskJIMQPkDHHXORWN2aq6867qrB-1UZRY4G_TVPHOQqCTV6SeOeSFPIBDn68I1UUKoPJI0PnQ_ZhJAP18feJIyQs8JZx4CIN38Cc5lbRJVsHZX6zfhpRWqq5DIRK3s-H-ISrn-ci-Y9MfebH-O5vQeAPSZ639XbkOskVWhhTKqLzZw_7mwP5MeUpwaFudNIYUeS_XPw-pvqyUjy5KFJfednwUdLPH7Cfx7F6NI_YUhB6tpIaeCvsQEZvFaV5WvmrLibTv3qGo_cnQFtKd57KsUhgbejfgjuxFD-Dt2yjYlo0XRqiBEyOGrD-9tKjtX4qvLzt0lPsojBfNTfR4yhEp0-eeSf6AgC60k6BVvTHYaHSF0WJy3VdASmeU1fC48awuV7m0pu2wg23cOJes8PjDA2DIU45ajjXEwqgBsSZoX6AxGRhb0ftSWErSF7kf6T5s1wwVAyk4RQP45t8tMuIjg7ZKQT18yPJ5Q8JaRUYf1OU1muDtfCSb6gFtDcLCzPtExdH-gxROREiNG-E9jX0kuSQKXrfZG99ovQX0B7hzwMMJ5GHXuA56SaKJ1tnXd5ciPLP9qeXv1oeoPKXVKmy1Z25juM69u7LsPPhR3BAlx5k0JPd79yXAL2kKE-ohSM7FzvaxnnUHrqZj2MundAtICngeCl_GQNSfCYBflGM5dTwb9OUWw7UZnV3amvcRCRFmI1a2VPLsBNAXmgf6omLl6XVEgXdJSwnuQGtdKP-G2xhplGVvBjqZnlK7hxzmuRgq-a8TE57LGtv91qGkJj0rgUJKgq2Wox72J2lO6miVi9my3QWpwLItbEc629rKhAHmc3L6cDJ6USZlBlgupytOcvZo2Rf83vu_MGZ1iWWcKTWTI3oXPpcKdi_jP79F3tczlt4DcYyQgjlmfJLopbOyKRxupsqmv9Gsh6scRt-KwPBWaTnEiREdvBdIlD9NRC2gs7ArZyvxxrmxRTqzL99w7i5S0zOqhNmyX4iZqUWP70zbNSXIvSzjtHFd97T9R5vL-9Di5dGAx9RUSsW-qcPPWLR7pmk2IKgCtqRy0)

#### 2. Import Liked Songs
[![](https://img.plantuml.biz/plantuml/dsvg/dLVRRjj647qdm7yOk40W0t5R-PAwRct4aP3MWHGRiUCd0y6A74aRKRlixjAE-_MPlP1QaPAXH80DaJndhcTcgRVQC6MgPP4cXfi2uRD6633wTtW6LyjIAWCZli0SRgMOQVWDRajf-FGP1h8eC3DS2ZY0M_olGf4X33cRARPCapJH2ovAHXSmOTbYfcGbSY991R_qiO-764DodBAgCE-bC1_P4k43cdUASQ5XB8NSWhpb_oFq3-EdmOiIgE0qVg3dB9TFNCnWoWgzvbk7u2-LaayXmjC_9yTJjWarubFw4_XEgXnLW9-Sdap--Fr5UBi6H_sZm-FZJPGRwWZFUCc4-KbM7DhsJ2A6hMR0Ptd-PhhHmsLcfFg1Y3n-jrWSTgSe_Y7dPIUA_cd_zF1aEtwtPZdilyW86yN2tk0Hws_5xnJra3zoile3rGkC5wqBQNOHbeF55UXcP24RNAK9iusnMq6bIRaI3Eo5FJ3Y4yNKyuEuv_Yq1qo3_TB2sbjj_82yARj3LCCQ65NimBmI1fMBgs7IhHRHxwv0NUsgZb-Fs-1vgu6MUu_h1l2U5zYm1V66bzUEOA_eUmi-ODcSjbDWF8YGRKsYoox7khWfs7F1jLdPh-zqyPjQDfOv5hwEunPyMwlelgzNcfoVmqYoVCEXeE7yt2AiSk3WmdK9pk2wH57N5gPABclgNfeuI81Q1mJ7RvXL1dlxQM8L2ehFvWRaDCPygiWPdKAhKoRGfF8s7IxOfJwjcwL6yaT6fXiPrJ1YX5OHOuQcLr4gLpbnwji7QqQZPliIkF4f37oK1Z9_byvHcYOZ5rG5_5PoXNcQ07qYf_TZCjRL_Or2ZLPw3qAZqO1qMYbOejPiXi78k0c9J0ovBaaAjMjxK3jEcY0TW73F2fv73pjnUCdvtAE-zhGFwxEhnckVpBvdknx9H-fuhLTmdo5cKZ5go1baSymM6eAHBuLFxaj6yiTVlseAidTtDzh_gwQIEd56_T7W8B3aMjE5aR1UdY4px3BBg1pNawyKgkSZYS46vQz2Hkjj6z6e_DqPyukVQ4jLvZxGQ0Zi8BxKdFZTwXMKONGrzKYGCdBiojCDNHYWMooygAANiOrZvu5htdgadjhV_eDu1Ld1iqKzcz4uhZPaD3ch7Adr4QB1hm_QbcLw9ShAsCx5WnWjr9MftOOnThrX7DVCnVA-ets-w2XxbUDAvP64OcTUH5JN2p3ELijPj9C9hTbZixT38g-1EppczODwvRbnMkVVeD9M9NOA6icuuKcJ6DcEqlhDMv4vMMzfJtlbwCeD6D1l1bErKmod0baBC_q9fyIVNuRV21TGq4aHfiPktaZSKSjhCpPs9s9RNCS1JUz34wP0USCqQK_Sp9l2DPL_IxD3lsY-0m00)](https://editor.plantuml.com/uml/dLVRRjj647qdm7yOk40W0t5R-PAwRct4aP3MWHGRiUCd0y6A74aRKRlixjAE-_MPlP1QaPAXH80DaJndhcTcgRVQC6MgPP4cXfi2uRD6633wTtW6LyjIAWCZli0SRgMOQVWDRajf-FGP1h8eC3DS2ZY0M_olGf4X33cRARPCapJH2ovAHXSmOTbYfcGbSY991R_qiO-764DodBAgCE-bC1_P4k43cdUASQ5XB8NSWhpb_oFq3-EdmOiIgE0qVg3dB9TFNCnWoWgzvbk7u2-LaayXmjC_9yTJjWarubFw4_XEgXnLW9-Sdap--Fr5UBi6H_sZm-FZJPGRwWZFUCc4-KbM7DhsJ2A6hMR0Ptd-PhhHmsLcfFg1Y3n-jrWSTgSe_Y7dPIUA_cd_zF1aEtwtPZdilyW86yN2tk0Hws_5xnJra3zoile3rGkC5wqBQNOHbeF55UXcP24RNAK9iusnMq6bIRaI3Eo5FJ3Y4yNKyuEuv_Yq1qo3_TB2sbjj_82yARj3LCCQ65NimBmI1fMBgs7IhHRHxwv0NUsgZb-Fs-1vgu6MUu_h1l2U5zYm1V66bzUEOA_eUmi-ODcSjbDWF8YGRKsYoox7khWfs7F1jLdPh-zqyPjQDfOv5hwEunPyMwlelgzNcfoVmqYoVCEXeE7yt2AiSk3WmdK9pk2wH57N5gPABclgNfeuI81Q1mJ7RvXL1dlxQM8L2ehFvWRaDCPygiWPdKAhKoRGfF8s7IxOfJwjcwL6yaT6fXiPrJ1YX5OHOuQcLr4gLpbnwji7QqQZPliIkF4f37oK1Z9_byvHcYOZ5rG5_5PoXNcQ07qYf_TZCjRL_Or2ZLPw3qAZqO1qMYbOejPiXi78k0c9J0ovBaaAjMjxK3jEcY0TW73F2fv73pjnUCdvtAE-zhGFwxEhnckVpBvdknx9H-fuhLTmdo5cKZ5go1baSymM6eAHBuLFxaj6yiTVlseAidTtDzh_gwQIEd56_T7W8B3aMjE5aR1UdY4px3BBg1pNawyKgkSZYS46vQz2Hkjj6z6e_DqPyukVQ4jLvZxGQ0Zi8BxKdFZTwXMKONGrzKYGCdBiojCDNHYWMooygAANiOrZvu5htdgadjhV_eDu1Ld1iqKzcz4uhZPaD3ch7Adr4QB1hm_QbcLw9ShAsCx5WnWjr9MftOOnThrX7DVCnVA-ets-w2XxbUDAvP64OcTUH5JN2p3ELijPj9C9hTbZixT38g-1EppczODwvRbnMkVVeD9M9NOA6icuuKcJ6DcEqlhDMv4vMMzfJtlbwCeD6D1l1bErKmod0baBC_q9fyIVNuRV21TGq4aHfiPktaZSKSjhCpPs9s9RNCS1JUz34wP0USCqQK_Sp9l2DPL_IxD3lsY-0m00)

#### 3. Search for Songs
[![](https://img.plantuml.biz/plantuml/dsvg/jLPTRnev57qVQVx35IkjG89io4UNLhjLKqXsMOKsAhHFUN5cBc1Xx5dR4qf__Lv_X9a2GQJLFZ32zhdt7jzpx9btnZ9jowL84ykjGFXi4FgC7kTlO8nCPtEOAWrZ9MS6EZJrRuaoGnXmDjDicIPfOXPS5em6yC2onKohKkPz9IZgbovsyGpha1odh1JsHadxWIqH_a7xNZCk3OoKLCyWn_mRGlUilXghQ8aQUlK5CsUvMd4vWoaJvhlQ9fA_qbgj8iFUwuUBATk7kkLJ-abyhtIEEi8lUvSFlvyUX6_tuBnxVdPniI_aZbhFCrumQNymgaxj-PtK8bmt8pxByrVJlHMkCglq2nW5_75SFFOe5dzHyMA7HRVNxPrTFey_JYoF_HiPOMjSs2iyPzrdyGTPIsMFaTx3wXntQph8db9fmbpht07LQL9KaaBZLircc0_b5uwh1Z03xiyM9fpbYIQAvbxsARzMGg3s-BxLuY1-A2rgNz_Zg-5Mr0qNw0ZUoy7LHmzr8_g_1pSkbENJDL6H5ToDTk4HwjdSoq3jAM8pEhY1Euq67MiVinbjnz0jrtTjoInNnChrSQHo5A6heoFW7ZbX3mA326dYEW2TjruKU0EJTO50hj9h-1KomRF54zT6cdWCOPqWXCMlc9KMcnxUIXDd3T1yDhUWfb4rW4ybtPvAWg5BJs37pZKPktONEqp8HFOnYapjgg41kllNuCs87iHa3f-78F6H64yruZSqQO8qwmgdYMT5x2hvQnph_HxAehG3PbdBkvO_Ck9TDqsQr79iPxIQBwatZqpmt0NwtMz7H5yHV8QsNsfDUhgvOTviXPwxrSvsxj93jfD5ruLapO2XB4_JErbgrWtQ--CfB5ml2xiEXDkkQI3yqGGksv1pauK0pDlKTkfSmMFd0Rudj34e5IiqaklmXd7XxD54Udlf4Hh3PjWAmHNS-Mn4GGPjX0HyovkD9A8NvuhEGvFyClPloUl196QXG0hVUDTbiTJ__fn9saCpeghrJfJ1DMIkLk0BmJAK9T_GsnU-E169ZJ6-IxixtHnVJxgoK3CsKV0bjtzsJzl0iepIJDG2PQIoiLRj3d3pLSuTvMwviN-uS_iMcZJXQmNuzTSC2wTbJ9xZllInC4bzTJU4t-Yis9NIYx3tiFZJQXwhw3uDZzVnHLewiDTpN7eLNh3J6E4tMxyZFfQskYGERjj_UpQTRrljC2vrXc7Mk6UhVIzhxMbCL04VW5BHvwCvEJbf_6-z6d1J2Bf4omAiWkufB9dDvgwCzPkCdNDti7_KJ5M_3j_H8ds3_mS0)](https://editor.plantuml.com/uml/jLPTRnev57qVQVx35IkjG89io4UNLhjLKqXsMOKsAhHFUN5cBc1Xx5dR4qf__Lv_X9a2GQJLFZ32zhdt7jzpx9btnZ9jowL84ykjGFXi4FgC7kTlO8nCPtEOAWrZ9MS6EZJrRuaoGnXmDjDicIPfOXPS5em6yC2onKohKkPz9IZgbovsyGpha1odh1JsHadxWIqH_a7xNZCk3OoKLCyWn_mRGlUilXghQ8aQUlK5CsUvMd4vWoaJvhlQ9fA_qbgj8iFUwuUBATk7kkLJ-abyhtIEEi8lUvSFlvyUX6_tuBnxVdPniI_aZbhFCrumQNymgaxj-PtK8bmt8pxByrVJlHMkCglq2nW5_75SFFOe5dzHyMA7HRVNxPrTFey_JYoF_HiPOMjSs2iyPzrdyGTPIsMFaTx3wXntQph8db9fmbpht07LQL9KaaBZLircc0_b5uwh1Z03xiyM9fpbYIQAvbxsARzMGg3s-BxLuY1-A2rgNz_Zg-5Mr0qNw0ZUoy7LHmzr8_g_1pSkbENJDL6H5ToDTk4HwjdSoq3jAM8pEhY1Euq67MiVinbjnz0jrtTjoInNnChrSQHo5A6heoFW7ZbX3mA326dYEW2TjruKU0EJTO50hj9h-1KomRF54zT6cdWCOPqWXCMlc9KMcnxUIXDd3T1yDhUWfb4rW4ybtPvAWg5BJs37pZKPktONEqp8HFOnYapjgg41kllNuCs87iHa3f-78F6H64yruZSqQO8qwmgdYMT5x2hvQnph_HxAehG3PbdBkvO_Ck9TDqsQr79iPxIQBwatZqpmt0NwtMz7H5yHV8QsNsfDUhgvOTviXPwxrSvsxj93jfD5ruLapO2XB4_JErbgrWtQ--CfB5ml2xiEXDkkQI3yqGGksv1pauK0pDlKTkfSmMFd0Rudj34e5IiqaklmXd7XxD54Udlf4Hh3PjWAmHNS-Mn4GGPjX0HyovkD9A8NvuhEGvFyClPloUl196QXG0hVUDTbiTJ__fn9saCpeghrJfJ1DMIkLk0BmJAK9T_GsnU-E169ZJ6-IxixtHnVJxgoK3CsKV0bjtzsJzl0iepIJDG2PQIoiLRj3d3pLSuTvMwviN-uS_iMcZJXQmNuzTSC2wTbJ9xZllInC4bzTJU4t-Yis9NIYx3tiFZJQXwhw3uDZzVnHLewiDTpN7eLNh3J6E4tMxyZFfQskYGERjj_UpQTRrljC2vrXc7Mk6UhVIzhxMbCL04VW5BHvwCvEJbf_6-z6d1J2Bf4omAiWkufB9dDvgwCzPkCdNDti7_KJ5M_3j_H8ds3_mS0)

#### 4. Generate Personalized Playlist
[![](https://img.plantuml.biz/plantuml/dsvg/jLTjRzis4FvkmF_Xa665ZRf5dIPPbXL5KxlftCLj46yT1WGe6EbaSw59bQIIUBz-TvHaqMzfLc064adKlJptyjpPRvmNrXTprMvvwHN27mvX8EZVmGcyHurMU8GBjCveeUG_cCA54WibdOTdCC6l1Ue4OIZ5r8fvkzLkkHkfSq4FS2sIcwarXKu7HXaBF_InZ_iOYwIOYKBvCwFzHp57-83-hHLIEnWRRNP8JWW6zFVZjvKNItZXE7xXPY8rTr9F8HFAhVXs5VXJQyrTXV3uv-k3J6oJEfSP_MbyQsoAjX8_F3wy_kd5W-BhENZPVxb_SB1DvO8A8HEP2-s_Kok6jZkII8EpMSadQNgKRVLmcdXZ_mEYKlvnM8Bier2y9-Vv1eh-SVzu_t2t_EEA5MH_HK6o4HPnX2z5VwVyWwYryOyfVH2BCMxwP94jhjejmQbZkjfsAszA2dirQskUNkdF4k_sG3ZWcszA3yYRDKgX3Je3RzKtTKRQqmaZ2ZhDuvhcG2Gp8kDfaKfpfSzG-CBYyFHJq0gdzB2cCycDbzbY87GgK_9wfIT6Jskbwkscsi3CS-Daa9TpgOILVZ59ZAtYAc_NbCwaYgAgVTGdcqusCt5XqI67NshMJu-gqTYagCf2ZRd4N5nuzZgK3KvWC3E61lC4QGXFJ64Jx879lJJQNUada2YPt3IcbwZtsgrWW0nnBSaGtcDIUEne6hazcAAsT65uplV0qNIb_y7-AEssMzo1OELqvi5aLJi0NA8pwXOTaOBWq7QOEdW2jg3HRJGBDDCVKe5peoktt1D8XsostGg825dJCH6-zIoDT5xueV2Y6zfVtdAOSQ-rMv6TTQktjB-uVw3Wj3w9W5_f3cq7nOZ16pYNDo7379BCG9CSSY9MRTVTIfQdwCDJrS-kmwP7gOjXDiqTycbk2KDp1Z14waT1jay8cEN4pgHta5apvzU2HRzabOCl2V48d_zDw7_XjzGsE2Kl3kRIERfG59UO9EOjAH2nBaPnpfV8dwsdQ2poLnDlYQ4zM8deTRkLufPO7apuTI5L-hjmL41hCc9MfqkP_csCGhk1AkYS20XFomPqT4Eg6sbk-4qMC_J9R3a8NAVKh7kNRkPI_sNf8kxveeZtFYv2F2mYmnjvE2ThhxW1NaEozBQIWjZIWqcWrYboOYOfHS0v4PK960rxC9fS3dfGVWDxMeNJ3LDUUVXem1NIYsjwsS01Caz99LSKBgM50G9zLh4i1n11oItI4C8p8HKFX0xI5nyxHkV45BkbSYFEOsSCt8p-NIJNwH9pCcbnuZcYcT1JJ3kLDYaqqyheTVgkg3X-gFN2U2BLCF1EO38pTn3GmRnqI-shmXVJPVGPJvPj4J_4osNsIdAoylUHeTHLnkHmHiBK5xEcD66eb1ARyCgrmudbcmPH3sfoKnz4dEasXfh1KUykM7wMs-wanFePWyFEY-T7BxgzMF8zS-Q3I19XKtw_VzZjmJihoDyzysN1X_t3o6ypEUgJAeYDb8LpsWpqHHqw8K1czNskX1QyfogZo9NRLhiLOoBFrU8iT7Z5z9heNLvtZcPUul-KVZQUsw6aj53uYxeLrrZGB73ElBXTzcI7by4exK5U7LJwJQvNTVcN48yQdh2rYWk3k29G9BsH7dQy8_8jF9qKIKBT7wYwJgLFXMzMuKxY1i9rwDUDQ-AZrKwdXGiv_B-9F9IE_O8LcbUgftXl7DnHpOXTDBFWHvecKN-uiAPM1csytj_GI_gf-Yy0)](https://editor.plantuml.com/uml/jLTjRzis4FvkmF_Xa665ZRf5dIPPbXL5KxlftCLj46yT1WGe6EbaSw59bQIIUBz-TvHaqMzfLc064adKlJptyjpPRvmNrXTprMvvwHN27mvX8EZVmGcyHurMU8GBjCveeUG_cCA54WibdOTdCC6l1Ue4OIZ5r8fvkzLkkHkfSq4FS2sIcwarXKu7HXaBF_InZ_iOYwIOYKBvCwFzHp57-83-hHLIEnWRRNP8JWW6zFVZjvKNItZXE7xXPY8rTr9F8HFAhVXs5VXJQyrTXV3uv-k3J6oJEfSP_MbyQsoAjX8_F3wy_kd5W-BhENZPVxb_SB1DvO8A8HEP2-s_Kok6jZkII8EpMSadQNgKRVLmcdXZ_mEYKlvnM8Bier2y9-Vv1eh-SVzu_t2t_EEA5MH_HK6o4HPnX2z5VwVyWwYryOyfVH2BCMxwP94jhjejmQbZkjfsAszA2dirQskUNkdF4k_sG3ZWcszA3yYRDKgX3Je3RzKtTKRQqmaZ2ZhDuvhcG2Gp8kDfaKfpfSzG-CBYyFHJq0gdzB2cCycDbzbY87GgK_9wfIT6Jskbwkscsi3CS-Daa9TpgOILVZ59ZAtYAc_NbCwaYgAgVTGdcqusCt5XqI67NshMJu-gqTYagCf2ZRd4N5nuzZgK3KvWC3E61lC4QGXFJ64Jx879lJJQNUada2YPt3IcbwZtsgrWW0nnBSaGtcDIUEne6hazcAAsT65uplV0qNIb_y7-AEssMzo1OELqvi5aLJi0NA8pwXOTaOBWq7QOEdW2jg3HRJGBDDCVKe5peoktt1D8XsostGg825dJCH6-zIoDT5xueV2Y6zfVtdAOSQ-rMv6TTQktjB-uVw3Wj3w9W5_f3cq7nOZ16pYNDo7379BCG9CSSY9MRTVTIfQdwCDJrS-kmwP7gOjXDiqTycbk2KDp1Z14waT1jay8cEN4pgHta5apvzU2HRzabOCl2V48d_zDw7_XjzGsE2Kl3kRIERfG59UO9EOjAH2nBaPnpfV8dwsdQ2poLnDlYQ4zM8deTRkLufPO7apuTI5L-hjmL41hCc9MfqkP_csCGhk1AkYS20XFomPqT4Eg6sbk-4qMC_J9R3a8NAVKh7kNRkPI_sNf8kxveeZtFYv2F2mYmnjvE2ThhxW1NaEozBQIWjZIWqcWrYboOYOfHS0v4PK960rxC9fS3dfGVWDxMeNJ3LDUUVXem1NIYsjwsS01Caz99LSKBgM50G9zLh4i1n11oItI4C8p8HKFX0xI5nyxHkV45BkbSYFEOsSCt8p-NIJNwH9pCcbnuZcYcT1JJ3kLDYaqqyheTVgkg3X-gFN2U2BLCF1EO38pTn3GmRnqI-shmXVJPVGPJvPj4J_4osNsIdAoylUHeTHLnkHmHiBK5xEcD66eb1ARyCgrmudbcmPH3sfoKnz4dEasXfh1KUykM7wMs-wanFePWyFEY-T7BxgzMF8zS-Q3I19XKtw_VzZjmJihoDyzysN1X_t3o6ypEUgJAeYDb8LpsWpqHHqw8K1czNskX1QyfogZo9NRLhiLOoBFrU8iT7Z5z9heNLvtZcPUul-KVZQUsw6aj53uYxeLrrZGB73ElBXTzcI7by4exK5U7LJwJQvNTVcN48yQdh2rYWk3k29G9BsH7dQy8_8jF9qKIKBT7wYwJgLFXMzMuKxY1i9rwDUDQ-AZrKwdXGiv_B-9F9IE_O8LcbUgftXl7DnHpOXTDBFWHvecKN-uiAPM1csytj_GI_gf-Yy0)

#### 5. Export to Playlist
[![](https://img.plantuml.biz/plantuml/dsvg/fLPHR-9647v7uZ-CKkaAKZXYabnfr5QNG7BDwJYGuFh4os8Fi8hPTNVNvDAg_xspwpKsjdEbxGF8w_rcvflvPdRzNXkcJBgBsot3JOpmHIEC6FrTty3zrqGg0xEOlSHS6p0IveaqVFq2FPZZxocA467CsKQnNRlLRkadBX962rYny6cZP2gYaOobWky23720PKY4QvR6va4Ayvdj43wYkLEC2mqJAUGho3d_0o4Ob7Tz52LGmR2yeRSiaizSR63DOdqKMtlojqh9Pyzm-EFgQisQK9_ucdu2xwIAK7duzV1wzSF5D-7L6bm6buEhgoQJ6Od0GvumOVwZLPdQwvcKB6mrFJwCedVhnWYteP7gNp3AyATnSTYJM7oWu4cDHJ0CXeFhr_6dYUMmlo8ZR8aBUuUNB7WL_qtMGffJf7UmCiTwJ0jf2DLkCLiwEwggtKeAIU7i0z8KC8FvoFx6yNaf2Fk9hnHJBtPz1ao3VQZOPjFk1pnti1GZ8g1a7ADoXYEZujCC7uKXBfQfCooM5VC77gCtfbXYASQtqomKhUYv0lVGwMrgjainHxNd8JgyUzMCBbXbPFCGXzLfAKrJawGqQwGh5TDvc2dKQ5EhU5WmjK7ZwZoH4SPBqQc9CpcIPjBDb9bOXQssqFl5sSCDZ68UFkMqIkVmMRlb48IqmX0IlsAO6kmaFaYttR9j18fljWRasWi8CESHhfWY0-jJWqe5I65tRfFaBkKnTURt6YA6EocyMwiTYiWrPhlb8bBaGjdc-BJ5zvJtKGkqMoMpgfCzAdl9fBO8iTniC09EZV46Sg_4GFHmbvYNgX_VDEI4oj-n7XuZuf2_xbL3bJeFYQUj036E3KourlRk20yxG0On3RO-qEZjP4J6lKHb2UfG9cXB273Cwj0b535HI9s23up7LhiEqXsa9gWrss0tCoxWjWKcPAJHt9TmdIwyiIhOAdM8sVruuKq9tIlwPiorvUf51XUA9AJR4EomI4NNQLHACVCX4mCB-OHMzeGhZBBNzRJSn54OXMjYlEqKZhg5IGQg5TxRO3IgHA-7AJJLR8zUrFCc3puizQYLiUxfCE-kK-rpFeo7XZq75ePKPLS0x-_GmQNpmhvtaoMfMwiR9E5qle3-FkZli9-xrhNDmqx_JnxzrJVAjLTdnKn8US5FFmSN5qLEVkxigaYaLbXzV6fzoSOTw2kgAOqJktMUkgAuXXNqjNOEZkk8ZaAgMAhYRhKYfOCnIthnB6cAwKMuPMA3R4LVcqaEegIderb__3ZhtkG6mLjeF8UFfgD-gERcWxVvqVhFNWvdS5Ej6wTnRfX9zVyRHngNDLSxblM-QzgIIENJyZrjqaVwtm00)](https://editor.plantuml.com/uml/fLPHR-9647v7uZ-CKkaAKZXYabnfr5QNG7BDwJYGuFh4os8Fi8hPTNVNvDAg_xspwpKsjdEbxGF8w_rcvflvPdRzNXkcJBgBsot3JOpmHIEC6FrTty3zrqGg0xEOlSHS6p0IveaqVFq2FPZZxocA467CsKQnNRlLRkadBX962rYny6cZP2gYaOobWky23720PKY4QvR6va4Ayvdj43wYkLEC2mqJAUGho3d_0o4Ob7Tz52LGmR2yeRSiaizSR63DOdqKMtlojqh9Pyzm-EFgQisQK9_ucdu2xwIAK7duzV1wzSF5D-7L6bm6buEhgoQJ6Od0GvumOVwZLPdQwvcKB6mrFJwCedVhnWYteP7gNp3AyATnSTYJM7oWu4cDHJ0CXeFhr_6dYUMmlo8ZR8aBUuUNB7WL_qtMGffJf7UmCiTwJ0jf2DLkCLiwEwggtKeAIU7i0z8KC8FvoFx6yNaf2Fk9hnHJBtPz1ao3VQZOPjFk1pnti1GZ8g1a7ADoXYEZujCC7uKXBfQfCooM5VC77gCtfbXYASQtqomKhUYv0lVGwMrgjainHxNd8JgyUzMCBbXbPFCGXzLfAKrJawGqQwGh5TDvc2dKQ5EhU5WmjK7ZwZoH4SPBqQc9CpcIPjBDb9bOXQssqFl5sSCDZ68UFkMqIkVmMRlb48IqmX0IlsAO6kmaFaYttR9j18fljWRasWi8CESHhfWY0-jJWqe5I65tRfFaBkKnTURt6YA6EocyMwiTYiWrPhlb8bBaGjdc-BJ5zvJtKGkqMoMpgfCzAdl9fBO8iTniC09EZV46Sg_4GFHmbvYNgX_VDEI4oj-n7XuZuf2_xbL3bJeFYQUj036E3KourlRk20yxG0On3RO-qEZjP4J6lKHb2UfG9cXB273Cwj0b535HI9s23up7LhiEqXsa9gWrss0tCoxWjWKcPAJHt9TmdIwyiIhOAdM8sVruuKq9tIlwPiorvUf51XUA9AJR4EomI4NNQLHACVCX4mCB-OHMzeGhZBBNzRJSn54OXMjYlEqKZhg5IGQg5TxRO3IgHA-7AJJLR8zUrFCc3puizQYLiUxfCE-kK-rpFeo7XZq75ePKPLS0x-_GmQNpmhvtaoMfMwiR9E5qle3-FkZli9-xrhNDmqx_JnxzrJVAjLTdnKn8US5FFmSN5qLEVkxigaYaLbXzV6fzoSOTw2kgAOqJktMUkgAuXXNqjNOEZkk8ZaAgMAhYRhKYfOCnIthnB6cAwKMuPMA3R4LVcqaEegIderb__3ZhtkG6mLjeF8UFfgD-gERcWxVvqVhFNWvdS5Ej6wTnRfX9zVyRHngNDLSxblM-QzgIIENJyZrjqaVwtm00)

#### 6. Library
[![](https://img.plantuml.biz/plantuml/dsvg/dLTjRo8t4FwEn7-mg5I1T70bRwMdvdGS9DUqS8d2DL8b96JmGDmizjRs1j5Vtndl2xkmIyb58dYzpymyddbcTlba7JSkMWVrcfCk0FQd1JRW-E_g0nl9kU5cozfi0lz4e1R0XfAl35_NQ_MQVP4gv7Z1vdpniZ8wKcAW0stO3rtemXda8GAMF0hShLRkAry3-ntSPyEbicoibQv0JkI_mBfd-Rj95AF0i5x-XdtcGc-aMh4b3smXjat8zutHcuHXxvVvnPANeKPoYHy5dxKHO1BuPUzo_lDFH-7xEJZldfzTN9IPF636vKA6NBdljCfJgpv9peAocU0NGbmjIoFq5qwRDp2AyQTnyTYJM7p1uE41YswlspkxhCQVLYoF_GquOdDS-1MSysub_YJMG_agqUiRifTO7FMkj3j5M1wMpy3XYGXI4gfUurGOwdfJhuKxmR16qlnF4ZRi_LHDj5gXSG0B9xMYtGRZbj6Yt72g1XZFa8dnq84pGHNqJZamdeg7xYxt36vb00y1tmRIkgaQzkyzFDt1wpryUeUI26AgHXA_w2WsjVKxXuOPimS35eXE72czge9JFiPQG90udp-Dzw35HEvRq5qogTUkhzbz22ecwFSjmqfD-2jUfkTYrzU4fVAnzaTV3VQ13GAvU66BB0YJYZN-qf599tgZNlDGDA6ge8d6KAdJPfWixaIhNlC01EvgSXIE2FdA7HHgo0DNE4TpDXlT_N4pd4tkltwPp6Pen_0l5m83ffN1S2jmkyer8pojZqKs6Qgzpt64b7ubYu-iQR3dsre5MxG2V3maQIHFBALVnY6dh9X69gZjdKY8l6E5192JlDa1hwnsJH3IyNa0H4g9UcqlTgerj0dZTMhw3L4ljbcyl8zS6BaXTnpz2IWjnCwdJp2g4vrRS7q2Pvs5Hskn7sbcoELsuj39u9ch5U3sdejOhh6Fk3YjT_4wCWj8TwRg8CHDSlGZWHBVxPskXz9IgfdpvoLLurFVO1qjGfdtbtHENw3KWEIVQSxfNEOnmmFK16RdFNk4jNwbnH0D7BJAUsgCxoIoRRrFV0lPMEIze3wRgWP5oxdlT3eDrhGutUVSKCys_CuQLDGwQ3mkH4hKy_ocixx2DpDK70biJVFX4OFc6ooUfsbxPfL04v_9PgkpsYj48QT9VAoc3gWNTkrIqVF4j98XLS0MTHVpAvNXuKJ023m8OZUuedxTfgelRSnYS-24XLik0qfk4_0zpup1Mhw2j24hT7-JWnwHOZnevaKrJfxrXlbONebnkPFnyiG3YUCb5EZd--TAcjwtJ9MoQCKoXZYx1HvKjKKKeeAfE3xl_q_Kybq7PopZKufqFo5BBnmC-yhikNW0O_72zsCwDstdRoHmmY4flZX13hHE7dNDvBim7Iib4Pyb8uRFq4WvQdNycUGYYptifLAXY4TOejFdd1PegbUCuazu4tzt_GS0)](https://editor.plantuml.com/uml/dLTjRo8t4FwEn7-mg5I1T70bRwMdvdGS9DUqS8d2DL8b96JmGDmizjRs1j5Vtndl2xkmIyb58dYzpymyddbcTlba7JSkMWVrcfCk0FQd1JRW-E_g0nl9kU5cozfi0lz4e1R0XfAl35_NQ_MQVP4gv7Z1vdpniZ8wKcAW0stO3rtemXda8GAMF0hShLRkAry3-ntSPyEbicoibQv0JkI_mBfd-Rj95AF0i5x-XdtcGc-aMh4b3smXjat8zutHcuHXxvVvnPANeKPoYHy5dxKHO1BuPUzo_lDFH-7xEJZldfzTN9IPF636vKA6NBdljCfJgpv9peAocU0NGbmjIoFq5qwRDp2AyQTnyTYJM7p1uE41YswlspkxhCQVLYoF_GquOdDS-1MSysub_YJMG_agqUiRifTO7FMkj3j5M1wMpy3XYGXI4gfUurGOwdfJhuKxmR16qlnF4ZRi_LHDj5gXSG0B9xMYtGRZbj6Yt72g1XZFa8dnq84pGHNqJZamdeg7xYxt36vb00y1tmRIkgaQzkyzFDt1wpryUeUI26AgHXA_w2WsjVKxXuOPimS35eXE72czge9JFiPQG90udp-Dzw35HEvRq5qogTUkhzbz22ecwFSjmqfD-2jUfkTYrzU4fVAnzaTV3VQ13GAvU66BB0YJYZN-qf599tgZNlDGDA6ge8d6KAdJPfWixaIhNlC01EvgSXIE2FdA7HHgo0DNE4TpDXlT_N4pd4tkltwPp6Pen_0l5m83ffN1S2jmkyer8pojZqKs6Qgzpt64b7ubYu-iQR3dsre5MxG2V3maQIHFBALVnY6dh9X69gZjdKY8l6E5192JlDa1hwnsJH3IyNa0H4g9UcqlTgerj0dZTMhw3L4ljbcyl8zS6BaXTnpz2IWjnCwdJp2g4vrRS7q2Pvs5Hskn7sbcoELsuj39u9ch5U3sdejOhh6Fk3YjT_4wCWj8TwRg8CHDSlGZWHBVxPskXz9IgfdpvoLLurFVO1qjGfdtbtHENw3KWEIVQSxfNEOnmmFK16RdFNk4jNwbnH0D7BJAUsgCxoIoRRrFV0lPMEIze3wRgWP5oxdlT3eDrhGutUVSKCys_CuQLDGwQ3mkH4hKy_ocixx2DpDK70biJVFX4OFc6ooUfsbxPfL04v_9PgkpsYj48QT9VAoc3gWNTkrIqVF4j98XLS0MTHVpAvNXuKJ023m8OZUuedxTfgelRSnYS-24XLik0qfk4_0zpup1Mhw2j24hT7-JWnwHOZnevaKrJfxrXlbONebnkPFnyiG3YUCb5EZd--TAcjwtJ9MoQCKoXZYx1HvKjKKKeeAfE3xl_q_Kybq7PopZKufqFo5BBnmC-yhikNW0O_72zsCwDstdRoHmmY4flZX13hHE7dNDvBim7Iib4Pyb8uRFq4WvQdNycUGYYptifLAXY4TOejFdd1PegbUCuazu4tzt_GS0)

#### 7. Analyze Tracks

[![](https://img.plantuml.biz/plantuml/dsvg/tLPTRzem57sFbFzmnQGAf24r_MJTL9LITMjLQ3MsFaoycEG2LeETsGwC_VfTEu4a52ZRuoA1OlkSUy_zi9qhRPWowJJsFSDDZF1T8tGO_PrVG5kmUF4RuPjYuOk69lJnPueYHBZXRApOrFTyJxzmaJ0Qm91GOoLJ4NLaB1My2p308on38XonD3QtKfWUcoBSexbMZ0iDNIda5cIVauRWgBoQUr425RJA2th28ZddOWmZ5kkARvsBRoibvxd2reVXoOXjGZtm4Vq4NaiLeShXfwtJuVdXJlXw3ew3uwEJaqsK9qey3td2XFb7LbdQzaXA39lD71z6qTbeeuTsQAJw2qKPVZyj3hkNYi_aF7cb8cW5hQFJxVZzYkMmNv0HjgI5dU4n2xRYTweMqknJUWShQtpjqq8skF8zPbDdjwVolQGeATGUv7YCqPruvZY7Wu7eIp4cTeoXuTBDre1fi2zhp7n_Pzjx83haLbcYSeIEKV4QeMfwu8ntPOIn8zZLv-vk7tV2e7AXE4ent4rxKgZHOXrhDTfDgghB5ry9T2Wcs1ZLG1Jm7fkz5SigjKlJBiE-Psi4pKkNSRY0Jip3bnKvFqnhlkUM2MRpJ33yXM5giDvmfUOpPZ0lWGCGCCilGSTeg3Tj5J02JRCQwdm4bq5Z8AX7Pbpp8Htb8nvJZfOGtylvpSBd0zVcavs-BBmK9Ic9gaH-9vBKt333I6g4Qs9Nmt9fQJesq9DWifl4I62PHTy3Uae-IS6gl2GWKKWbm5l6OvklEjBXhRgeDTMhaP4BE75NLIQkfZJXD34Bq5G2r700qumv40UK7OLzGqex4oPe0zKtcNDTa9bos6eYhAA6jKMRbeyMThXch91JqfQrXHGLMnKfsWxMJBXk8IkkkowWFv7pFBfmGarAmILAqjZta2w-vPsTPD5iIdEbq26TMmPImUd40zlpsX2PFDdUiI5gIJuYr26Ao5wlTSCfe-tcZyQU9Uod8TN0vQoQnSVK5FraJTaZ4EICoAMD3kwnKTlsII0uNCca7PWL-ECIPe_XH8F2ANrRMBLSKClL7is4ZDPxC9KA6xKCJV4uZsytKzyvgJVUsq7UW_LQhz0HAgdfIoRlybhZFsYphvGUUhc_LMXfr0Dj5otGXBiS5v1mp5gGEaz4bIEXV0PSqI9zP_u1)](https://editor.plantuml.com/uml/tLPTRzem57sFbFzmnQGAf24r_MJTL9LITMjLQ3MsFaoycEG2LeETsGwC_VfTEu4a52ZRuoA1OlkSUy_zi9qhRPWowJJsFSDDZF1T8tGO_PrVG5kmUF4RuPjYuOk69lJnPueYHBZXRApOrFTyJxzmaJ0Qm91GOoLJ4NLaB1My2p308on38XonD3QtKfWUcoBSexbMZ0iDNIda5cIVauRWgBoQUr425RJA2th28ZddOWmZ5kkARvsBRoibvxd2reVXoOXjGZtm4Vq4NaiLeShXfwtJuVdXJlXw3ew3uwEJaqsK9qey3td2XFb7LbdQzaXA39lD71z6qTbeeuTsQAJw2qKPVZyj3hkNYi_aF7cb8cW5hQFJxVZzYkMmNv0HjgI5dU4n2xRYTweMqknJUWShQtpjqq8skF8zPbDdjwVolQGeATGUv7YCqPruvZY7Wu7eIp4cTeoXuTBDre1fi2zhp7n_Pzjx83haLbcYSeIEKV4QeMfwu8ntPOIn8zZLv-vk7tV2e7AXE4ent4rxKgZHOXrhDTfDgghB5ry9T2Wcs1ZLG1Jm7fkz5SigjKlJBiE-Psi4pKkNSRY0Jip3bnKvFqnhlkUM2MRpJ33yXM5giDvmfUOpPZ0lWGCGCCilGSTeg3Tj5J02JRCQwdm4bq5Z8AX7Pbpp8Htb8nvJZfOGtylvpSBd0zVcavs-BBmK9Ic9gaH-9vBKt333I6g4Qs9Nmt9fQJesq9DWifl4I62PHTy3Uae-IS6gl2GWKKWbm5l6OvklEjBXhRgeDTMhaP4BE75NLIQkfZJXD34Bq5G2r700qumv40UK7OLzGqex4oPe0zKtcNDTa9bos6eYhAA6jKMRbeyMThXch91JqfQrXHGLMnKfsWxMJBXk8IkkkowWFv7pFBfmGarAmILAqjZta2w-vPsTPD5iIdEbq26TMmPImUd40zlpsX2PFDdUiI5gIJuYr26Ao5wlTSCfe-tcZyQU9Uod8TN0vQoQnSVK5FraJTaZ4EICoAMD3kwnKTlsII0uNCca7PWL-ECIPe_XH8F2ANrRMBLSKClL7is4ZDPxC9KA6xKCJV4uZsytKzyvgJVUsq7UW_LQhz0HAgdfIoRlybhZFsYphvGUUhc_LMXfr0Dj5otGXBiS5v1mp5gGEaz4bIEXV0PSqI9zP_u1)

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
