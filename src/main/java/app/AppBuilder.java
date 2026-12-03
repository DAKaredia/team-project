
package app;

import data_access.FileUserDataAccessObject;
import data_access.InMemorySpotifyConnectionDataAccessObject;
import data_access.spotify.SpotifyOAuthService;
import data_access.spotify.SpotifyTrackSearchDataAccessObject;
import entity.UserFactory;
import interface_adapter.ViewManagerModel;
import interface_adapter.connect_spotify.ConnectSpotifyController;
import interface_adapter.connect_spotify.ConnectSpotifyPresenter;
import interface_adapter.disconnect_spotify.DisconnectSpotifyController;
import interface_adapter.disconnect_spotify.DisconnectSpotifyPresenter;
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
import use_case.common.CurrentUserDataAccessInterface;
import use_case.connect_spotify.ConnectSpotifyInputBoundary;
import use_case.connect_spotify.ConnectSpotifyInteractor;
import use_case.connect_spotify.ConnectSpotifyOutputBoundary;
import use_case.disconnect_spotify.DisconnectSpotifyInputBoundary;
import use_case.disconnect_spotify.DisconnectSpotifyInteractor;
import use_case.disconnect_spotify.DisconnectSpotifyOutputBoundary;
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
import view.LoggedInView;
import view.LoginView;
import view.SignupView;
import view.SongCollectionView;
import view.ViewManager;

import javax.swing.*;
import java.awt.*;

public class AppBuilder {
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
    final InMemorySpotifyConnectionDataAccessObject spotifyConnectionDataAccessObject =
            new InMemorySpotifyConnectionDataAccessObject();

    private SignupView signupView;
    private SignupViewModel signupViewModel;
    private LoginViewModel loginViewModel;
    private LoggedInViewModel loggedInViewModel;
    private LoggedInView loggedInView;
    private LoginView loginView;
    private SongCollectionViewModel songCollectionViewModel;
    private SongCollectionView songCollectionView;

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
                        userDataAccessObject, loginOutputBoundary);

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
                        songCollectionViewModel);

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
                        new SpotifyOAuthService(
                                System.getenv("SPOTIFY_CLIENT_ID")),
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

    public JFrame build() {
        final JFrame application = new JFrame("Music Explorer");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        application.add(cardPanel);

        viewManagerModel.setState(SignupViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();

        return application;
    }
}
