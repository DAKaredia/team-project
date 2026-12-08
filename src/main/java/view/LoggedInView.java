package view;

import interface_adapter.logged_in.LoggedInState;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.logged_in.LoggedInViewModelListener;
import interface_adapter.logout.LogoutController;
import interface_adapter.connect_spotify.ConnectSpotifyController;
import interface_adapter.disconnect_spotify.DisconnectSpotifyController;
import interface_adapter.search_tracks.SearchTracksController;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoggedInView extends JPanel
        implements ActionListener, LoggedInViewModelListener {

    private final LoggedInViewModel loggedInViewModel;

    private LogoutController logoutController;
    private ConnectSpotifyController connectSpotifyController;
    private DisconnectSpotifyController disconnectSpotifyController;
    private SearchTracksController searchTracksController;

    private final JLabel username;
    private final JLabel spotifyStatus;

    private final JTextField searchField;
    private final JButton search;
    private final JButton logOut;
    private final JButton connectSpotify;
    private final JButton disconnectSpotify;

    private final JPanel content;
    private SongCollectionView songCollectionView;
    private LibraryView libraryView;

    private String displayedUsername;

    private final JButton generatePlaylistButton;
    private Runnable generatePlaylistAction;

    private final JButton analyzeTracksButton;
    private Runnable analyzeTracksAction;

    public LoggedInView(LoggedInViewModel loggedInViewModel) {

        this.loggedInViewModel = loggedInViewModel;
        this.loggedInViewModel.addListener(this);
        this.displayedUsername = loggedInViewModel.getState().getUsername();

        username = new JLabel(
                "Logged in as " +
                        loggedInViewModel.getState().getUsername(),
                SwingConstants.CENTER);

        spotifyStatus = new JLabel(
                "Spotify is not connected",
                SwingConstants.CENTER);

        searchField = new JTextField();
        search = new JButton("Search");
        logOut = new JButton("Log Out");
        connectSpotify = new JButton("Connect Spotify");
        disconnectSpotify = new JButton("Disconnect Spotify");
        generatePlaylistButton  = new JButton("Get Recommendations");
        analyzeTracksButton = new JButton("Analyze Tracks");

        analyzeTracksButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                if (analyzeTracksAction != null) {
                    analyzeTracksAction.run();
                }
            }
        });

        generatePlaylistButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                if (generatePlaylistAction != null) {
                    generatePlaylistAction.run();
                }
            }
        });

        // Pressing Enter in the search field searches, just like the Search button.
        searchField.addActionListener(this);
        search.addActionListener(this);
        logOut.addActionListener(this);
        connectSpotify.addActionListener(this);
        disconnectSpotify.addActionListener(this);

        this.setLayout(new BorderLayout());

        final JPanel searchBar = new JPanel(new BorderLayout(8, 0));
        searchBar.setBorder(
                BorderFactory.createEmptyBorder(12, 12, 12, 12));

        searchBar.add(searchField, BorderLayout.CENTER);

        final JPanel searchActions =
                new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));

        searchActions.add(search);
        searchActions.add(generatePlaylistButton);
        searchActions.add(analyzeTracksButton);
        searchActions.add(connectSpotify);
        searchActions.add(disconnectSpotify);
        searchActions.add(logOut);

        searchBar.add(searchActions, BorderLayout.EAST);

        this.add(searchBar, BorderLayout.NORTH);

        content = new JPanel(new BorderLayout(0, 8));
        content.setPreferredSize(new Dimension(800, 500));
        content.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));
        content.add(spotifyStatus, BorderLayout.NORTH);

        this.add(content, BorderLayout.CENTER);

        final JPanel footer = new JPanel(new BorderLayout());

        username.setBorder(
                BorderFactory.createEmptyBorder(0, 0, 12, 0));

        footer.add(username, BorderLayout.CENTER);

        this.add(footer, BorderLayout.SOUTH);

        updateSpotifyStatus();
    }

    @Override
    public void actionPerformed(ActionEvent evt) {

        Object source = evt.getSource();

        if (source == search || source == searchField) {
            if (searchTracksController != null) {
                if (songCollectionView != null) {
                    songCollectionView.showPending("Searching...");
                }
                searchTracksController.execute(searchField.getText());
            }
        } else if (source == logOut) {
            if (logoutController != null) {
                logoutController.execute();
            }
        } else if (source == connectSpotify) {
            if (connectSpotifyController != null) {
                connectSpotifyController.execute();
            }
        } else if (source == disconnectSpotify) {
            if (disconnectSpotifyController != null) {
                disconnectSpotifyController.execute();
            }
        }
    }

    public void setLogoutController(LogoutController controller) {
        this.logoutController = controller;
    }

    public void setConnectSpotifyController(
            ConnectSpotifyController controller) {

        this.connectSpotifyController = controller;
    }

    public void setDisconnectSpotifyController(
            DisconnectSpotifyController controller) {

        this.disconnectSpotifyController = controller;
    }

    public void setSearchTracksController(
            SearchTracksController controller) {

        this.searchTracksController = controller;
    }

    /**
     * Places the song collection panel below the search bar.
     *
     * @param view the view that displays the current collection of songs
     */
    public void setSongCollectionView(SongCollectionView view) {

        if (songCollectionView != null) {
            content.remove(songCollectionView);
        }
        songCollectionView = view;
        content.add(view, BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }

    /** Places the saved-playlist library beside the shared song table. */
    public void setLibraryView(LibraryView view) {
        if (libraryView != null) {
            content.remove(libraryView);
        }
        libraryView = view;
        if (libraryView != null) {
            content.add(libraryView, BorderLayout.WEST);
        }
        content.revalidate();
        content.repaint();
    }

    @Override
    public void stateChanged() {

        LoggedInState state = loggedInViewModel.getState();

        if (!state.getUsername().equals(displayedUsername)) {
            // A different user is now shown, so drop the previous user's query.
            displayedUsername = state.getUsername();
            searchField.setText("");
            if (libraryView != null) {
                libraryView.refreshLibrary();
            }
        }

        username.setText("Logged in as " + state.getUsername());

        updateSpotifyStatus();
    }

    private void updateSpotifyStatus() {

        LoggedInState state = loggedInViewModel.getState();

        if (state.isSpotifyConnected()) {
            spotifyStatus.setText(
                    "Connected to Spotify as " +
                            state.getSpotifyDisplayName());

            connectSpotify.setEnabled(false);
            disconnectSpotify.setEnabled(true);

        } else {
            spotifyStatus.setText("Spotify is not connected");

            connectSpotify.setEnabled(true);
            disconnectSpotify.setEnabled(false);
        }

        if (state.getSpotifyError() != null) {
            spotifyStatus.setText(
                    "Spotify error: " + state.getSpotifyError());
        }
    }

    public void setGeneratePlaylistAction(Runnable generatePlaylistAction) {
        this.generatePlaylistAction = generatePlaylistAction;
    }

    public void setAnalyzeTracksAction(Runnable analyzeTracksAction) {
        this.analyzeTracksAction = analyzeTracksAction;
    }
}
