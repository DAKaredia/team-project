package interface_adapter.logout;

import interface_adapter.ViewManagerModel;
import interface_adapter.generate_playlist.GeneratePlaylistViewModel;
import interface_adapter.logged_in.LoggedInState;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
import interface_adapter.song_collection.SongCollectionState;
import interface_adapter.song_collection.SongCollectionViewModel;
import use_case.logout.LogoutOutputBoundary;

/**
 * The Presenter for the Logout Use Case.
 */
public class LogoutPresenter implements LogoutOutputBoundary {

    private LoggedInViewModel loggedInViewModel;
    private ViewManagerModel viewManagerModel;
    private LoginViewModel loginViewModel;
    private SongCollectionViewModel songCollectionViewModel;

    private final GeneratePlaylistViewModel generatePlaylistViewModel;

    public LogoutPresenter(ViewManagerModel viewManagerModel,
                           LoggedInViewModel loggedInViewModel,
                           LoginViewModel loginViewModel,
                           SongCollectionViewModel songCollectionViewModel) {
        this(viewManagerModel, loggedInViewModel, loginViewModel,
                songCollectionViewModel, null);
    }

    public LogoutPresenter(ViewManagerModel viewManagerModel,
                           LoggedInViewModel loggedInViewModel,
                           LoginViewModel loginViewModel,
                           SongCollectionViewModel songCollectionViewModel,
                           GeneratePlaylistViewModel generatePlaylistViewModel) {
        this.viewManagerModel = viewManagerModel;
        this.loggedInViewModel = loggedInViewModel;
        this.loginViewModel = loginViewModel;
        this.songCollectionViewModel = songCollectionViewModel;
        this.generatePlaylistViewModel = generatePlaylistViewModel;
    }

    @Override
    public void prepareSuccessView() {
        loggedInViewModel.setState(new LoggedInState());
        loggedInViewModel.notifyStateChanged();

        // The next user should not see the songs this user was looking at.
        songCollectionViewModel.setState(new SongCollectionState());
        songCollectionViewModel.notifyStateChanged();

        // Do not leave the previous user's generated playlist on screen.
        if (generatePlaylistViewModel != null) {
            generatePlaylistViewModel.clear();
        }

        final LoginState loginState = new LoginState();
        loginViewModel.setState(loginState);
        loginViewModel.notifyStateChanged();

        this.viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        this.viewManagerModel.notifyViewChanged();
    }
}
