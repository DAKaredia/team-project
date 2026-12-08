package app;

import data_access.CachingAudioFeatureDAO;
import data_access.FilePlaylistDataAccessObject;
import data_access.FileUserDataAccessObject;
import data_access.ReccoBeatsAudioFeatureDAO;
import data_access.spotify.CachingSpotifyLibraryDAO;
import data_access.spotify.FileSpotifyConnectionDataAccessObject;
import data_access.spotify.PlaylistBackedLikedSongsDAO;
import data_access.spotify.SpotifyCandidateSongDAO;
import data_access.spotify.SpotifyLibraryDataAccessObject;
import data_access.spotify.SpotifyOAuthService;
import data_access.spotify.SpotifyPlaylistExportDataAccessObject;
import data_access.spotify.SpotifyTrackSearchDataAccessObject;
import entity.Playlist;
import entity.Song;
import entity.SpotifyConnection;
import entity.UserFactory;
import interface_adapter.ViewManagerModel;
import interface_adapter.analyze_tracks.AnalyzeTracksController;
import interface_adapter.analyze_tracks.AnalyzeTracksPresenter;
import interface_adapter.analyze_tracks.AnalyzeTracksViewModel;
import interface_adapter.connect_spotify.ConnectSpotifyController;
import interface_adapter.connect_spotify.ConnectSpotifyPresenter;
import interface_adapter.disconnect_spotify.DisconnectSpotifyController;
import interface_adapter.disconnect_spotify.DisconnectSpotifyPresenter;
import interface_adapter.export_spotify_playlist.ExportSpotifyPlaylistController;
import interface_adapter.export_spotify_playlist.ExportSpotifyPlaylistPresenter;
import interface_adapter.export_spotify_playlist.LibraryExportSpotifyPlaylistPresenter;
import interface_adapter.generate_playlist.GeneratePlaylistController;
import interface_adapter.generate_playlist.GeneratePlaylistPresenter;
import interface_adapter.generate_playlist.GeneratePlaylistSourceOption;
import interface_adapter.generate_playlist.GeneratePlaylistViewModel;
import interface_adapter.import_spotify_collection.ImportSpotifyCollectionController;
import interface_adapter.import_spotify_collection.ImportSpotifyCollectionPresenter;
import interface_adapter.library.LibraryController;
import interface_adapter.library.LibraryPresenter;
import interface_adapter.library.LibraryViewModel;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginPresenter;
import interface_adapter.login.LoginViewModel;
import interface_adapter.logout.LogoutController;
import interface_adapter.logout.LogoutPresenter;
import interface_adapter.search_tracks.SearchTracksController;
import interface_adapter.search_tracks.SearchTracksPresenter;
import interface_adapter.signup.SignupController;
import interface_adapter.signup.SignupPresenter;
import interface_adapter.signup.SignupViewModel;
import interface_adapter.song_collection.SongCollectionViewModel;
import interface_adapter.view_spotify_library.SpotifyLibraryViewModel;
import interface_adapter.view_spotify_library.ViewSpotifyLibraryController;
import interface_adapter.view_spotify_library.ViewSpotifyLibraryPresenter;
import java.awt.CardLayout;
import java.awt.Desktop;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.function.Supplier;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import use_case.analyze_tracks.AnalyzeTracksInputBoundary;
import use_case.analyze_tracks.AnalyzeTracksInteractor;
import use_case.analyze_tracks.AnalyzeTracksOutputBoundary;
import use_case.common.CurrentUserDataAccessInterface;
import use_case.connect_spotify.ConnectSpotifyInputBoundary;
import use_case.connect_spotify.ConnectSpotifyInteractor;
import use_case.connect_spotify.ConnectSpotifyOutputBoundary;
import use_case.disconnect_spotify.DisconnectSpotifyInputBoundary;
import use_case.disconnect_spotify.DisconnectSpotifyInteractor;
import use_case.disconnect_spotify.DisconnectSpotifyOutputBoundary;
import use_case.export_spotify_playlist.ExportSpotifyPlaylistInputBoundary;
import use_case.export_spotify_playlist.ExportSpotifyPlaylistInteractor;
import use_case.export_spotify_playlist.ExportSpotifyPlaylistOutputBoundary;
import use_case.generate_playlist.AudioFeatureDataAccessInterface;
import use_case.generate_playlist.CandidateSongDataAccessInterface;
import use_case.generate_playlist.GeneratePlaylistInputBoundary;
import use_case.generate_playlist.GeneratePlaylistInteractor;
import use_case.generate_playlist.GeneratePlaylistOutputBoundary;
import use_case.generate_playlist.LikedSongsDataAccessInterface;
import use_case.generate_playlist.scoring.AudioVectorScorer;
import use_case.generate_playlist.scoring.CompositeSimilarityScorer;
import use_case.generate_playlist.scoring.EraProximityScorer;
import use_case.generate_playlist.scoring.GenreJaccardScorer;
import use_case.generate_playlist.scoring.KMeansClusterer;
import use_case.import_spotify_collection.ImportSpotifyCollectionInputBoundary;
import use_case.import_spotify_collection.ImportSpotifyCollectionInteractor;
import use_case.import_spotify_collection.ImportSpotifyCollectionOutputBoundary;
import use_case.library.LibraryInputBoundary;
import use_case.library.LibraryInteractor;
import use_case.library.LibraryOutputBoundary;
import use_case.login.LoginInputBoundary;
import use_case.login.LoginInteractor;
import use_case.login.LoginOutputBoundary;
import use_case.logout.LogoutInputBoundary;
import use_case.logout.LogoutInteractor;
import use_case.logout.LogoutOutputBoundary;
import use_case.search_tracks.SearchTracksInputBoundary;
import use_case.search_tracks.SearchTracksInteractor;
import use_case.search_tracks.SearchTracksOutputBoundary;
import use_case.signup.SignupInputBoundary;
import use_case.signup.SignupInteractor;
import use_case.signup.SignupOutputBoundary;
import use_case.view_spotify_library.SpotifyLibraryDataAccessInterface;
import use_case.view_spotify_library.ViewSpotifyLibraryInputBoundary;
import use_case.view_spotify_library.ViewSpotifyLibraryInteractor;
import use_case.view_spotify_library.ViewSpotifyLibraryOutputBoundary;
import view.AnalyzeTracksView;
import view.GeneratePlaylistView;
import view.LibraryView;
import view.LoggedInView;
import view.LoginView;
import view.SignupView;
import view.SongCollectionView;
import view.SpotifyLibraryView;
import view.ViewManager;

public class AppBuilder {
    private static final String SPOTIFY_CLIENT_ID =
            "7ffc436c98c0423fac9d1175aeebad3f";

    /**
     * How many songs a search shows: Spotify's per-request maximum, which also
     * fits in the Logged In View's results table without scrolling.
     */
    private static final int SEARCH_RESULT_LIMIT =
            SpotifyTrackSearchDataAccessObject.MAX_RESULTS_PER_REQUEST;

    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();

    final UserFactory userFactory = new UserFactory();
    final ViewManagerModel viewManagerModel = new ViewManagerModel();
    ViewManager viewManager =
            new ViewManager(cardPanel, cardLayout, viewManagerModel);

    // User data access
    final FileUserDataAccessObject userDataAccessObject =
            new FileUserDataAccessObject("users.csv", userFactory);

    // Spotify connection data access
    final FileSpotifyConnectionDataAccessObject
            spotifyConnectionDataAccessObject = new FileSpotifyConnectionDataAccessObject();

    private SignupView signupView;
    private SignupViewModel signupViewModel;
    private LoginViewModel loginViewModel;
    private LoggedInViewModel loggedInViewModel;
    private LoggedInView loggedInView;
    private LoginView loginView;
    private SongCollectionViewModel songCollectionViewModel;
    private SongCollectionView songCollectionView;

    private GeneratePlaylistViewModel generatePlaylistViewModel;
    private GeneratePlaylistView generatePlaylistView;
    private AnalyzeTracksViewModel analyzeTracksViewModel;
    private AnalyzeTracksView analyzeTracksView;
    private LibraryViewModel libraryViewModel;
    private LibraryView libraryView;
    private LibraryController libraryController;
    private SpotifyLibraryViewModel spotifyLibraryViewModel;
    private SpotifyLibraryView spotifyLibraryView;
    private final SpotifyLibraryDataAccessInterface spotifyLibraryDAO =
            new CachingSpotifyLibraryDAO(
                    new SpotifyLibraryDataAccessObject(), "spotify_library_cache.json");
    private final FilePlaylistDataAccessObject playlistDataAccessObject =
            new FilePlaylistDataAccessObject("playlists.json");
    private final ExecutorService exportExecutor =
            Executors.newSingleThreadExecutor(new ThreadFactory() {
                @Override
                public Thread newThread(Runnable runnable) {
                    final Thread thread = new Thread(runnable, "library-export-worker");
                    thread.setDaemon(true);
                    return thread;
                }
            });

    public AppBuilder() {
        cardPanel.setLayout(cardLayout);
    }

    public AppBuilder addSignupView() {
        signupViewModel = new SignupViewModel();
        signupView = new SignupView(signupViewModel);
        cardPanel.add(signupView, SignupViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addLoginView() {
        loginViewModel = new LoginViewModel();
        loginView = new LoginView(loginViewModel);
        cardPanel.add(loginView, LoginViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addLoggedInView() {
        loggedInViewModel = new LoggedInViewModel();
        loggedInView = new LoggedInView(loggedInViewModel);
        cardPanel.add(loggedInView, LoggedInViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Adds the Song Collection View inside the Logged In View. Any use case that shows
     * a list of songs (search, playlists, ...) does so through its view model.
     * Must be called after {@link #addLoggedInView()} and before the use cases that use it.
     *
     * @return this builder
     */
    public AppBuilder addSongCollectionView() {
        songCollectionViewModel = new SongCollectionViewModel();
        songCollectionView = new SongCollectionView(songCollectionViewModel);
        loggedInView.setSongCollectionView(songCollectionView);
        return this;
    }

    /** Creates the saved-playlist sidebar and wires the shared song table's row context menu. */
    public AppBuilder addLibraryView() {
        libraryViewModel = new LibraryViewModel();
        libraryView = new LibraryView(libraryViewModel);
        if (songCollectionView != null) {
            songCollectionView.setAddToPlaylistAction(new Runnable() {
                @Override
                public void run() {
                    libraryView.promptAddSelectedSongsToPlaylist();
                }
            });
            songCollectionView.setNewPlaylistFromSelectionAction(new Runnable() {
                @Override
                public void run() {
                    libraryView.promptCreatePlaylistFromSelectedSongs();
                }
            });
            songCollectionView.setRemoveFromPlaylistAction(new Runnable() {
                @Override
                public void run() {
                    libraryView.removeSelectedSongs();
                }
            });
            songCollectionView.setRecommendSelectionAction(new Runnable() {
                @Override
                public void run() {
                    openGeneratePlaylistScreen(true);
                }
            });
            songCollectionView.setOpenInSpotifyAction(new Runnable() {
                @Override
                public void run() {
                    openFirstSelectedSongInSpotify();
                }
            });
            songCollectionView.setCopySongInfoAction(new Runnable() {
                @Override
                public void run() {
                    copySelectedSongsToClipboard();
                }
            });
        }
        loggedInView.setLibraryView(libraryView);
        return this;
    }

    /** Wires the app's saved playlists to the existing shared song table. */
    public AppBuilder addLibraryUseCase() {
        return addLibraryUseCase(new PlaylistBackedLikedSongsDAO(playlistDataAccessObject));
    }

    public AppBuilder addLibraryUseCase(LikedSongsDataAccessInterface likedSongsDAO) {
        final LibraryOutputBoundary presenter =
                new LibraryPresenter(libraryViewModel, songCollectionViewModel);
        final LibraryInputBoundary interactor = new LibraryInteractor(
                userDataAccessObject, playlistDataAccessObject, likedSongsDAO, presenter);
        libraryController = new LibraryController(interactor,
                () -> songCollectionViewModel.getState());
        libraryView.setLibraryController(libraryController);
        libraryView.setSelectedSongRowsSupplier(() -> songCollectionView.getSelectedModelRowIndices());
        libraryView.setImportSpotifyAction(() -> {
            if (spotifyLibraryView != null) {
                spotifyLibraryView.showLibrary();
            }
        });
        libraryController.loadLibrary();
        return this;
    }

    /** Creates the separate Spotify browser and import workflow. */
    public AppBuilder addSpotifyLibraryUseCases() {
        spotifyLibraryViewModel = new SpotifyLibraryViewModel();
        final ViewSpotifyLibraryOutputBoundary viewPresenter =
                new ViewSpotifyLibraryPresenter(spotifyLibraryViewModel);
        final ViewSpotifyLibraryInputBoundary viewInteractor =
                new ViewSpotifyLibraryInteractor(userDataAccessObject,
                        spotifyConnectionDataAccessObject, spotifyLibraryDAO, viewPresenter);
        final ViewSpotifyLibraryController viewController =
                new ViewSpotifyLibraryController(viewInteractor);

        final ImportSpotifyCollectionOutputBoundary importPresenter =
                new ImportSpotifyCollectionPresenter(spotifyLibraryViewModel, () -> {
                    if (libraryViewModel != null) {
                        // Refresh the saved playlist list after the import is persisted.
                        libraryControllerRefresh();
                    }
                });
        final ImportSpotifyCollectionInputBoundary importInteractor =
                new ImportSpotifyCollectionInteractor(userDataAccessObject,
                        spotifyConnectionDataAccessObject, spotifyLibraryDAO,
                        playlistDataAccessObject, importPresenter);
        final ImportSpotifyCollectionController importController =
                new ImportSpotifyCollectionController(importInteractor);
        spotifyLibraryView = new SpotifyLibraryView(null, spotifyLibraryViewModel,
                viewController, importController);
        return this;
    }

    private void libraryControllerRefresh() {
        if (libraryController != null) {
            libraryController.loadLibrary();
        }
    }

    public AppBuilder addSignupUseCase() {
        final SignupOutputBoundary signupOutputBoundary =
                new SignupPresenter(
                        viewManagerModel, signupViewModel, loginViewModel);

        final SignupInputBoundary userSignupInteractor =
                new SignupInteractor(
                        userDataAccessObject,
                        signupOutputBoundary,
                        userFactory);

        SignupController controller =
                new SignupController(userSignupInteractor);

        signupView.setSignupController(controller);
        return this;
    }

    public AppBuilder addLoginUseCase() {
        final LoginOutputBoundary loginOutputBoundary =
                new LoginPresenter(
                        viewManagerModel, loggedInViewModel, loginViewModel);

        final LoginInputBoundary loginInteractor =
                new LoginInteractor(
                        userDataAccessObject,
                        loginOutputBoundary,
                        spotifyConnectionDataAccessObject);

        LoginController loginController =
                new LoginController(loginInteractor);

        loginView.setLoginController(loginController);
        return this;
    }

    /**
     * Adds the Logout Use Case to the application.
     *
     * @return this builder
     */
    public AppBuilder addLogoutUseCase() {
        final LogoutOutputBoundary logoutOutputBoundary =
                new LogoutPresenter(
                        viewManagerModel, loggedInViewModel, loginViewModel,
                        songCollectionViewModel, generatePlaylistViewModel);

        final LogoutInputBoundary logoutInteractor =
                new LogoutInteractor(
                        userDataAccessObject, logoutOutputBoundary);

        final LogoutController logoutController =
                new LogoutController(logoutInteractor);

        loggedInView.setLogoutController(logoutController);
        return this;
    }

    public AppBuilder addSpotifyUseCases() {

        // Connect Spotify
        final ConnectSpotifyOutputBoundary connectPresenter =
                new ConnectSpotifyPresenter(loggedInViewModel);

        final ConnectSpotifyInputBoundary connectInteractor =
                new ConnectSpotifyInteractor(
                        (CurrentUserDataAccessInterface) userDataAccessObject,
                        spotifyConnectionDataAccessObject,
                        new SpotifyOAuthService(SPOTIFY_CLIENT_ID),
                        connectPresenter);

        final ConnectSpotifyController connectController =
                new ConnectSpotifyController(connectInteractor);

        loggedInView.setConnectSpotifyController(connectController);

        // Disconnect Spotify
        final DisconnectSpotifyOutputBoundary disconnectPresenter =
                new DisconnectSpotifyPresenter(loggedInViewModel);

        final DisconnectSpotifyInputBoundary disconnectInteractor =
                new DisconnectSpotifyInteractor(
                        (CurrentUserDataAccessInterface) userDataAccessObject,
                        spotifyConnectionDataAccessObject,
                        disconnectPresenter);

        final DisconnectSpotifyController disconnectController =
                new DisconnectSpotifyController(disconnectInteractor);

        loggedInView.setDisconnectSpotifyController(disconnectController);

        return this;
    }

    /**
     * Adds the Search Tracks Use Case to the application.
     *
     * @return this builder
     */
    public AppBuilder addSearchTracksUseCase() {
        final SearchTracksOutputBoundary searchTracksPresenter =
                new SearchTracksPresenter(songCollectionViewModel);

        final SearchTracksInputBoundary searchTracksInteractor =
                new SearchTracksInteractor(
                        userDataAccessObject,
                        spotifyConnectionDataAccessObject,
                        new SpotifyTrackSearchDataAccessObject(),
                        searchTracksPresenter,
                        SEARCH_RESULT_LIMIT);

        final SearchTracksController searchTracksController =
                new SearchTracksController(searchTracksInteractor);

        loggedInView.setSearchTracksController(searchTracksController);
        return this;
    }

    public AppBuilder addGeneratePlaylistView() {
        generatePlaylistViewModel = new GeneratePlaylistViewModel();
        generatePlaylistView = new GeneratePlaylistView(generatePlaylistViewModel);
        generatePlaylistView.setBackAction(new Runnable() {
            @Override
            public void run() {
                generatePlaylistView.clearResults();
                libraryControllerRefresh();

                viewManagerModel.setState(LoggedInViewModel.VIEW_NAME);
                viewManagerModel.notifyViewChanged();
            }
        });
        if (loggedInView != null) {
            loggedInView.setGeneratePlaylistAction(new Runnable() {
                @Override
                public void run() {
                    openGeneratePlaylistScreen(false);
                }
            });
        }
        cardPanel.add(generatePlaylistView, GeneratePlaylistViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addGeneratePlaylistUseCase() {
        return addGeneratePlaylistUseCase(
                new PlaylistBackedLikedSongsDAO(playlistDataAccessObject));
    }

    public AppBuilder addGeneratePlaylistUseCase(
            LikedSongsDataAccessInterface likedSongsDataAccess) {
        // Composite Pattern: combines 9-D audio vectors, genres, and release era.
        final CompositeSimilarityScorer compositeScorer = new CompositeSimilarityScorer();
        compositeScorer.addScorer(new AudioVectorScorer(), 0.60);
        compositeScorer.addScorer(new GenreJaccardScorer(), 0.25);
        compositeScorer.addScorer(new EraProximityScorer(), 0.15);

        // Decorator Pattern: adds local JSON caching around ReccoBeats API calls.
        final AudioFeatureDataAccessInterface audioFeatureDao =
                new CachingAudioFeatureDAO(
                        new ReccoBeatsAudioFeatureDAO(),
                        "audio_features_cache.json");

        // Dynamic token supplier reads the active user's Spotify connection.
        final CandidateSongDataAccessInterface candidateDao =
                new SpotifyCandidateSongDAO(new Supplier<String>() {
                    @Override
                    public String get() {
                        final String userId =
                                userDataAccessObject.getCurrentUserId();

                        if (userId == null) {
                            return null;
                        }

                        SpotifyConnection connection =
                                spotifyConnectionDataAccessObject.get(userId);

                        if (connection == null) {
                            return null;
                        }

                        // Reuse the token if it is still valid.
                        if (!connection.isExpired()) {
                            return connection.getAccessToken();
                        }

                        // Refresh an expired token before searching Spotify.
                        try {
                            final SpotifyOAuthService oauthService =
                                    new SpotifyOAuthService(SPOTIFY_CLIENT_ID);

                            connection = oauthService.refresh(connection);

                            spotifyConnectionDataAccessObject.save(
                                    userId, connection);

                            return connection.getAccessToken();

                        } catch (Exception ex) {
                            System.err.println(
                                    "Could not refresh Spotify token: "
                                            + ex.getMessage());
                            return null;
                        }
                    }
                });

        final GeneratePlaylistOutputBoundary presenter =
                new GeneratePlaylistPresenter(generatePlaylistViewModel);

        final GeneratePlaylistInputBoundary interactor =
                new GeneratePlaylistInteractor(
                        userDataAccessObject,
                        likedSongsDataAccess,
                        candidateDao,
                        audioFeatureDao,
                        playlistDataAccessObject,
                        compositeScorer,
                        new KMeansClusterer(),
                        presenter);

        final GeneratePlaylistController controller =
                new GeneratePlaylistController(
                        interactor,
                        new Supplier<List<Song>>() {
                            @Override
                            public List<Song> get() {
                                return getVisibleSongsFromCollectionView();
                            }
                        },
                        sourceId -> resolveGeneratePlaylistSource(
                                sourceId, likedSongsDataAccess));

        generatePlaylistView.setGeneratePlaylistController(controller);
        return this;
    }

    /**
     * Adds the use case that exports generated or saved playlists to Spotify.
     */
    public AppBuilder addExportSpotifyPlaylistUseCase() {
        final ExportSpotifyPlaylistOutputBoundary generatePresenter =
                new ExportSpotifyPlaylistPresenter(generatePlaylistViewModel);

        final ExportSpotifyPlaylistInputBoundary generateInteractor =
                new ExportSpotifyPlaylistInteractor(
                        userDataAccessObject,
                        spotifyConnectionDataAccessObject,
                        new SpotifyOAuthService(SPOTIFY_CLIENT_ID),
                        new SpotifyPlaylistExportDataAccessObject(),
                        generatePresenter);

        final ExportSpotifyPlaylistController generateExportController =
                new ExportSpotifyPlaylistController(generateInteractor);

        generatePlaylistView.setExportSpotifyPlaylistController(generateExportController);

        if (libraryView != null && libraryViewModel != null) {
            final ExportSpotifyPlaylistOutputBoundary libraryPresenter =
                    new LibraryExportSpotifyPlaylistPresenter(libraryViewModel);
            final ExportSpotifyPlaylistInputBoundary libraryInteractor =
                    new ExportSpotifyPlaylistInteractor(
                            userDataAccessObject,
                            spotifyConnectionDataAccessObject,
                            new SpotifyOAuthService(SPOTIFY_CLIENT_ID),
                            new SpotifyPlaylistExportDataAccessObject(),
                            libraryPresenter);
            final ExportSpotifyPlaylistController libraryExportController =
                    new ExportSpotifyPlaylistController(libraryInteractor);

            libraryView.setExportPlaylistAction(playlistId -> {
                final Playlist playlist = resolveLibraryPlaylistForExport(playlistId);
                if (playlist == null || playlist.getSongs().isEmpty()) {
                    libraryPresenter.prepareFailView("Selected playlist has no songs to export.");
                    return;
                }
                exportExecutor.submit(new Runnable() {
                    @Override
                    public void run() {
                        libraryExportController.execute(playlist);
                    }
                });
            });
        }
        return this;
    }

    private Playlist resolveLibraryPlaylistForExport(String playlistId) {
        final String userId = userDataAccessObject.getCurrentUserId();
        if (userId == null || playlistId == null || playlistId.trim().isEmpty()) {
            return null;
        }
        if (LibraryInputBoundary.LIKED_SONGS_ID.equals(playlistId)) {
            final List<Song> liked =
                    new PlaylistBackedLikedSongsDAO(playlistDataAccessObject)
                            .getLikedSongs(userId);
            return new Playlist(playlistId, "Liked Songs", liked);
        }
        return playlistDataAccessObject.getPlaylistById(userId, playlistId);
    }

    private void openGeneratePlaylistScreen(boolean preferSelection) {
        if (generatePlaylistView == null) {
            return;
        }
        generatePlaylistView.clearResults();
        refreshGeneratePlaylistSourceOptions(preferSelection);
        viewManagerModel.setState(GeneratePlaylistViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    /**
     * Refreshes the seed-source dropdown whenever the user opens the generator.
     * Pre-selects Selected Songs when invoked from the selection menu or when multiple
     * rows are highlighted, otherwise prefers a filtered view, open playlist, or Liked Songs.
     */
    private void refreshGeneratePlaylistSourceOptions(boolean preferSelection) {
        if (generatePlaylistView == null) {
            return;
        }

        final List<GeneratePlaylistSourceOption> options = new ArrayList<>();
        String defaultId = GeneratePlaylistSourceOption.LIKED_SONGS_SOURCE_ID;

        final List<Song> selectedSongs = getSelectedSongsFromCollectionView();
        if (!selectedSongs.isEmpty()) {
            options.add(new GeneratePlaylistSourceOption(
                    GeneratePlaylistSourceOption.SELECTED_SOURCE_ID,
                    "Selected Songs (" + selectedSongs.size() + " tracks)"));
            if (preferSelection || selectedSongs.size() > 1) {
                defaultId = GeneratePlaylistSourceOption.SELECTED_SOURCE_ID;
            }
        }

        final List<Song> visibleSongs = getVisibleSongsFromCollectionView();
        final String activePlaylistId = songCollectionViewModel == null
                ? ""
                : songCollectionViewModel.getState().getActivePlaylistId();
        final boolean filterActive = songCollectionView != null
                && songCollectionView.isFilterActive();

        if (!visibleSongs.isEmpty() && (filterActive
                || activePlaylistId == null || activePlaylistId.isEmpty())) {
            final String label = filterActive
                    ? "Filtered View (" + visibleSongs.size() + " tracks)"
                    : "Current Song Collection (" + visibleSongs.size() + " tracks)";
            options.add(new GeneratePlaylistSourceOption(
                    GeneratePlaylistSourceOption.CURRENT_VIEW_SOURCE_ID, label));
            if (defaultId.equals(GeneratePlaylistSourceOption.LIKED_SONGS_SOURCE_ID)) {
                defaultId = GeneratePlaylistSourceOption.CURRENT_VIEW_SOURCE_ID;
            }
        }

        options.add(new GeneratePlaylistSourceOption(
                GeneratePlaylistSourceOption.LIKED_SONGS_SOURCE_ID,
                "Liked Songs"));

        final String userId = userDataAccessObject.getCurrentUserId();
        if (userId != null && !userId.trim().isEmpty()) {
            for (Playlist playlist : playlistDataAccessObject.getPlaylists(userId)) {
                if (playlist == null || playlist.getSongs().isEmpty()) {
                    continue;
                }
                // Liked Songs already has its own stable dropdown entry above.
                if (playlist.getId().startsWith("spotify:")
                        && playlist.getId().endsWith(":liked-songs")) {
                    continue;
                }
                options.add(new GeneratePlaylistSourceOption(
                        playlist.getId(),
                        playlist.getName() + " (" + playlist.size() + " tracks)"));
                if (defaultId.equals(GeneratePlaylistSourceOption.LIKED_SONGS_SOURCE_ID)
                        && playlist.getId().equals(activePlaylistId)) {
                    defaultId = playlist.getId();
                }
            }
        }

        generatePlaylistView.setSourceOptions(options, defaultId);
    }

    /**
     * Resolves a dropdown selection into the songs used to build the taste profile.
     */
    private List<Song> resolveGeneratePlaylistSource(
            String sourceId,
            LikedSongsDataAccessInterface likedSongsDataAccess) {

        if (sourceId == null || sourceId.trim().isEmpty()) {
            return Collections.emptyList();
        }

        final String userId = userDataAccessObject.getCurrentUserId();
        if (userId == null || userId.trim().isEmpty()) {
            return Collections.emptyList();
        }

        if (GeneratePlaylistSourceOption.LIKED_SONGS_SOURCE_ID.equals(sourceId)) {
            final List<Song> likedSongs = likedSongsDataAccess.getLikedSongs(userId);
            return likedSongs == null ? Collections.<Song>emptyList() : likedSongs;
        }

        if (GeneratePlaylistSourceOption.CURRENT_VIEW_SOURCE_ID.equals(sourceId)) {
            return getVisibleSongsFromCollectionView();
        }

        if (GeneratePlaylistSourceOption.SELECTED_SOURCE_ID.equals(sourceId)) {
            return getSelectedSongsFromCollectionView();
        }

        for (Playlist playlist : playlistDataAccessObject.getPlaylists(userId)) {
            if (playlist != null && sourceId.equals(playlist.getId())) {
                return playlist.getSongs();
            }
        }

        return Collections.emptyList();
    }

    /**
     * Adds the Analyze Tracks view, with a Back button that returns to the Logged In View.
     *
     * @return this builder
     */
    public AppBuilder addAnalyzeTracksView() {
        analyzeTracksViewModel = new AnalyzeTracksViewModel();
        analyzeTracksView = new AnalyzeTracksView(analyzeTracksViewModel);
        analyzeTracksView.setBackAction(new Runnable() {
            @Override
            public void run() {
                viewManagerModel.setState(LoggedInViewModel.VIEW_NAME);
                viewManagerModel.notifyViewChanged();
            }
        });
        cardPanel.add(analyzeTracksView, AnalyzeTracksViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Adds the Analyze Tracks Use Case: the "Analyze Tracks" button charts the selected
     * tracks when multiple rows are selected, or all visible tracks otherwise.
     * Must be called after {@link #addLoggedInView()}, {@link #addSongCollectionView()}
     * and {@link #addAnalyzeTracksView()}.
     *
     * @return this builder
     */
    public AppBuilder addAnalyzeTracksUseCase() {
        final AnalyzeTracksOutputBoundary presenter =
                new AnalyzeTracksPresenter(analyzeTracksViewModel, viewManagerModel);

        final AnalyzeTracksInputBoundary interactor = new AnalyzeTracksInteractor(presenter);

        final AnalyzeTracksController controller = new AnalyzeTracksController(
                interactor,
                new Supplier<List<Song>>() {
                    @Override
                    public List<Song> get() {
                        final List<Song> selected = getSelectedSongsFromCollectionView();
                        if (selected.size() > 1) {
                            return selected;
                        }
                        return getVisibleSongsFromCollectionView();
                    }
                });

        loggedInView.setAnalyzeTracksAction(new Runnable() {
            @Override
            public void run() {
                controller.execute();
            }
        });
        return this;
    }

    private List<Song> getSelectedSongsFromCollectionView() {
        if (songCollectionView == null || songCollectionViewModel == null) {
            return Collections.emptyList();
        }
        return songsAtIndices(songCollectionView.getSelectedModelRowIndices());
    }

    /**
     * Returns the songs currently visible in the Song Collection View, in display order,
     * after any filter is applied.
     */
    private List<Song> getVisibleSongsFromCollectionView() {
        if (songCollectionView == null || songCollectionViewModel == null) {
            return Collections.emptyList();
        }
        return songsAtIndices(songCollectionView.getVisibleModelRowIndices());
    }

    private List<Song> songsAtIndices(int[] indices) {
        final List<Song> source = songCollectionViewModel.getState().getSourceSongs();
        final List<Song> result = new ArrayList<>();
        for (int row : indices) {
            if (row >= 0 && row < source.size()) {
                result.add(source.get(row));
            }
        }
        return result;
    }

    private void openFirstSelectedSongInSpotify() {
        final List<Song> selected = getSelectedSongsFromCollectionView();
        if (selected.isEmpty() || !Desktop.isDesktopSupported()) {
            return;
        }
        final String spotifyId = selected.get(0).getSpotifyId();
        if (spotifyId.isEmpty()) {
            return;
        }
        try {
            Desktop.getDesktop().browse(new URI("https://open.spotify.com/track/" + spotifyId));
        } catch (Exception ex) {
            // Ignore browser launch errors gracefully.
        }
    }

    private void copySelectedSongsToClipboard() {
        final List<Song> selected = getSelectedSongsFromCollectionView();
        if (selected.isEmpty()) {
            return;
        }
        final StringBuilder sb = new StringBuilder();
        for (int i = 0; i < selected.size(); i++) {
            final Song song = selected.get(i);
            if (i > 0) {
                sb.append('\n');
            }
            sb.append(song.getTitle())
                    .append(" - ")
                    .append(String.join(", ", song.getArtists()));
            if (!song.getSpotifyId().isEmpty()) {
                sb.append(" (https://open.spotify.com/track/")
                        .append(song.getSpotifyId())
                        .append(')');
            }
        }
        Toolkit.getDefaultToolkit()
                .getSystemClipboard()
                .setContents(new StringSelection(sb.toString()), null);
    }

    public JFrame build() {
        final JFrame application = new JFrame("Music Explorer");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        application.add(cardPanel);

        viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();

        return application;
    }
}