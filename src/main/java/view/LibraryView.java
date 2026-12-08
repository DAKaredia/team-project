package view;

import interface_adapter.library.LibraryController;
import interface_adapter.library.LibraryState;
import interface_adapter.library.LibraryViewModel;
import interface_adapter.library.LibraryViewModelListener;
import interface_adapter.library.PlaylistItem;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

/**
 * Sidebar panel for the Library use case. Displays Liked Songs and user playlists,
 * and lets the user create/delete/export playlists or add/remove selected songs.
 */
public class LibraryView extends JPanel implements LibraryViewModelListener {

    private static final int SIDEBAR_WIDTH = 220;

    private LibraryController controller;
    private Supplier<int[]> selectedSongRowsSupplier;
    private Runnable importSpotifyAction;
    private Consumer<String> exportPlaylistAction;

    private final DefaultListModel<PlaylistItem> listModel = new DefaultListModel<>();
    private final JList<PlaylistItem> playlistList = new JList<>(listModel);

    private final JButton importSpotifyButton = new JButton("Import from Spotify");
    private final JButton exportPlaylistButton = new JButton("Export to Spotify");
    private final JButton newPlaylistButton = new JButton("New Playlist");
    private final JButton deletePlaylistButton = new JButton("Delete Playlist");
    private final JButton addSongButton = new JButton("Add Song to Playlist");
    private final JButton removeSongButton = new JButton("Remove Song");
    private final JLabel statusLabel = new JLabel(" ");

    /**
     * Creates the Library sidebar view and subscribes to its ViewModel.
     *
     * @param viewModel the observable library view model
     */
    public LibraryView(LibraryViewModel viewModel) {
        viewModel.addListener(this);

        setLayout(new BorderLayout(0, 8));
        setPreferredSize(new Dimension(SIDEBAR_WIDTH, 460));
        setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 12));

        final JLabel title = new JLabel("Your Library");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));
        add(title, BorderLayout.NORTH);

        playlistList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        playlistList.setFixedCellHeight(28);
        add(new JScrollPane(playlistList), BorderLayout.CENTER);

        final JPanel controls = new JPanel(new GridLayout(6, 1, 0, 6));
        controls.add(importSpotifyButton);
        controls.add(exportPlaylistButton);
        controls.add(newPlaylistButton);
        controls.add(addSongButton);
        controls.add(removeSongButton);
        controls.add(deletePlaylistButton);

        final JPanel footer = new JPanel(new BorderLayout(0, 6));
        footer.add(controls, BorderLayout.NORTH);
        footer.add(statusLabel, BorderLayout.SOUTH);
        add(footer, BorderLayout.SOUTH);

        wireListeners();
    }

    private void wireListeners() {
        importSpotifyButton.addActionListener(evt -> {
            if (importSpotifyAction != null) {
                importSpotifyAction.run();
            } else {
                showLocalError("Spotify import is not available.");
            }
        });

        exportPlaylistButton.addActionListener(evt -> {
            if (exportPlaylistAction == null) {
                showLocalError("Spotify export is not available.");
                return;
            }
            final PlaylistItem selected = playlistList.getSelectedValue();
            if (selected == null) {
                showLocalError("Select a playlist to export.");
                return;
            }
            if (selected.getTrackCount() <= 0) {
                showLocalError("Cannot export an empty playlist.");
                return;
            }
            showLocalStatus("Exporting \"" + selected.getName() + "\"...", Color.DARK_GRAY);
            exportPlaylistAction.accept(selected.getId());
        });

        playlistList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                if (controller == null || listModel.isEmpty()) {
                    return;
                }
                final int index = playlistList.locationToIndex(evt.getPoint());
                if (index < 0) {
                    return;
                }
                final Rectangle bounds = playlistList.getCellBounds(index, index);
                if (bounds != null && bounds.contains(evt.getPoint())) {
                    final PlaylistItem item = listModel.getElementAt(index);
                    controller.openPlaylist(item.getId());
                }
            }
        });

        newPlaylistButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                if (controller == null) {
                    return;
                }
                final String name = JOptionPane.showInputDialog(
                        LibraryView.this,
                        "Enter a name for the new playlist:",
                        "New Playlist",
                        JOptionPane.PLAIN_MESSAGE);
                if (name != null) {
                    controller.createPlaylist(name);
                }
            }
        });

        deletePlaylistButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                if (controller == null) {
                    return;
                }
                final PlaylistItem selected = playlistList.getSelectedValue();
                if (selected == null) {
                    showLocalError("Select a playlist to delete.");
                    return;
                }
                if (!selected.isEditable()) {
                    showLocalError("Liked Songs cannot be deleted.");
                    return;
                }
                final int confirm = JOptionPane.showConfirmDialog(
                        LibraryView.this,
                        "Delete playlist \"" + selected.getName() + "\"?",
                        "Delete Playlist",
                        JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    controller.deletePlaylist(selected.getId());
                }
            }
        });

        addSongButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                promptAddSelectedSongsToPlaylist();
            }
        });

        removeSongButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                removeSelectedSongs();
            }
        });
    }

    /**
     * Prompts the user to pick an existing editable playlist and adds all selected songs to it.
     */
    public void promptAddSelectedSongsToPlaylist() {
        if (controller == null) {
            return;
        }
        final int[] selectedRows = selectedSongRowsSupplier == null
                ? new int[0]
                : selectedSongRowsSupplier.get();
        if (selectedRows.length == 0) {
            showLocalError("Select one or more songs in the table first.");
            return;
        }

        final List<PlaylistItem> editablePlaylists = getEditablePlaylists();
        if (editablePlaylists.isEmpty()) {
            showLocalError("Create a playlist first.");
            return;
        }

        final PlaylistItem[] options = editablePlaylists.toArray(
                new PlaylistItem[editablePlaylists.size()]);
        final String prompt = selectedRows.length == 1
                ? "Add selected song to which playlist?"
                : "Add " + selectedRows.length + " selected songs to which playlist?";
        final PlaylistItem chosen = (PlaylistItem) JOptionPane.showInputDialog(
                LibraryView.this,
                prompt,
                "Add to Playlist",
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]);
        if (chosen != null) {
            controller.addSelectedSongsToPlaylist(chosen.getId(), selectedRows);
        }
    }

    /**
     * Prompts the user for a playlist name and creates a new playlist containing all selected songs.
     */
    public void promptCreatePlaylistFromSelectedSongs() {
        if (controller == null) {
            return;
        }
        final int[] selectedRows = selectedSongRowsSupplier == null
                ? new int[0]
                : selectedSongRowsSupplier.get();
        if (selectedRows.length == 0) {
            showLocalError("Select one or more songs in the table first.");
            return;
        }

        final String name = JOptionPane.showInputDialog(
                LibraryView.this,
                "Create new playlist with " + selectedRows.length
                        + (selectedRows.length == 1 ? " song:" : " songs:"),
                "New Playlist from Selection",
                JOptionPane.PLAIN_MESSAGE);
        if (name != null) {
            controller.createPlaylistFromSelectedSongs(name, selectedRows);
        }
    }

    /**
     * Removes all currently selected songs from the open editable playlist.
     */
    public void removeSelectedSongs() {
        if (controller == null) {
            return;
        }
        final int[] selectedRows = selectedSongRowsSupplier == null
                ? new int[0]
                : selectedSongRowsSupplier.get();
        controller.removeSelectedSongsFromOpenPlaylist(selectedRows);
    }

    private List<PlaylistItem> getEditablePlaylists() {
        final List<PlaylistItem> editable = new ArrayList<>();
        for (int i = 0; i < listModel.getSize(); i++) {
            final PlaylistItem item = listModel.getElementAt(i);
            if (item.isEditable()) {
                editable.add(item);
            }
        }
        return editable;
    }

    private void showLocalError(String message) {
        showLocalStatus(message, new Color(180, 35, 24));
    }

    private void showLocalStatus(String message, Color color) {
        statusLabel.setForeground(color);
        statusLabel.setText(message);
        statusLabel.setToolTipText(message);
    }

    public void setImportSpotifyAction(Runnable action) {
        this.importSpotifyAction = action;
    }

    public void setExportPlaylistAction(Consumer<String> action) {
        this.exportPlaylistAction = action;
    }

    public void setLibraryController(LibraryController controller) {
        this.controller = controller;
    }

    public void refreshLibrary() {
        if (controller != null) {
            controller.loadLibrary();
        }
    }

    public void setSelectedSongRowsSupplier(Supplier<int[]> selectedSongRowsSupplier) {
        this.selectedSongRowsSupplier = selectedSongRowsSupplier;
    }

    @Override
    public void onLibraryStateChanged(LibraryState state) {
        final String activeId = state.getActivePlaylistId();
        listModel.clear();
        int activeIndex = -1;
        final List<PlaylistItem> items = state.getPlaylists();
        for (int i = 0; i < items.size(); i++) {
            final PlaylistItem item = items.get(i);
            listModel.addElement(item);
            if (!activeId.isEmpty() && item.getId().equals(activeId)) {
                activeIndex = i;
            }
        }
        if (activeIndex >= 0) {
            playlistList.setSelectedIndex(activeIndex);
        } else {
            playlistList.clearSelection();
        }

        if (!state.getErrorMessage().isEmpty()) {
            showLocalStatus(state.getErrorMessage(), new Color(180, 35, 24));
        } else if (!state.getStatusMessage().isEmpty()) {
            showLocalStatus(state.getStatusMessage(), new Color(22, 110, 55));
        } else {
            statusLabel.setText(" ");
            statusLabel.setToolTipText(null);
        }
    }
}