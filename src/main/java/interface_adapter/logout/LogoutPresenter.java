package interface_adapter.logout;

import interface_adapter.ViewManagerModel;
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

    public LogoutPresenter(ViewManagerModel viewManagerModel,
                          LoggedInViewModel loggedInViewModel,
                           LoginViewModel loginViewModel,
                           SongCollectionViewModel songCollectionViewModel) {
        this.viewManagerModel = viewManagerModel;
        this.loggedInViewModel = loggedInViewModel;
        this.loginViewModel = loginViewModel;
        this.songCollectionViewModel = songCollectionViewModel;
    }

    @Override
    public void prepareSuccessView() {
        loggedInViewModel.setState(new LoggedInState());
        loggedInViewModel.notifyStateChanged();

        // The next user should not see the songs this user was looking at.
        songCollectionViewModel.setState(new SongCollectionState());
        songCollectionViewModel.notifyStateChanged();

        final LoginState loginState = new LoginState();
        loginViewModel.setState(loginState);
        loginViewModel.notifyStateChanged();

        this.viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        this.viewManagerModel.notifyViewChanged();
    }
}
