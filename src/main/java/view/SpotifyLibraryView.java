
package view;

import entity.SpotifyCollection;

import interface_adapter.import_spotify_collection.ImportSpotifyCollectionController;
import interface_adapter.view_spotify_library.SpotifyLibraryViewModel;
import interface_adapter.view_spotify_library.ViewSpotifyLibraryController;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

/**
 * Dialog for browsing and importing Spotify playlists and Liked Songs.
 */
public class SpotifyLibraryView extends JDialog {

    private final SpotifyLibraryViewModel viewModel;

    private final ViewSpotifyLibraryController viewController;

    private final ImportSpotifyCollectionController importController;

    private final DefaultListModel<SpotifyCollection> listModel =
            new DefaultListModel<>();

    private final JList<SpotifyCollection> collections =
            new JList<>(listModel);

    private final JLabel message = new JLabel(" ");

    private final JButton loadButton =
            new JButton("Refresh Library");

    private final JButton importButton =
            new JButton("Import Selected Collection");

    public SpotifyLibraryView(
            JFrame owner,
            SpotifyLibraryViewModel viewModel,
            ViewSpotifyLibraryController viewController,
            ImportSpotifyCollectionController importController) {

        super(owner, "Spotify Library", true);

        this.viewModel = viewModel;
        this.viewController = viewController;
        this.importController = importController;

        setLayout(new BorderLayout(8, 8));

        add(message, BorderLayout.NORTH);

        collections.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        add(new JScrollPane(collections), BorderLayout.CENTER);

        final JPanel actions =
                new JPanel(new FlowLayout(FlowLayout.RIGHT));

        actions.add(loadButton);
        actions.add(importButton);

        add(actions, BorderLayout.SOUTH);

        loadButton.addActionListener(
                event -> loadLibrary());

        importButton.addActionListener(
                event -> importSelected());

        viewModel.addListener(this::refreshFromState);

        setSize(560, 420);
        setLocationRelativeTo(owner);

        refreshFromState();
    }

    /**
     * Opens the library and starts loading collections.
     */
    public void showLibrary() {
        loadLibrary();
        setVisible(true);
    }

    /**
     * Requests the Spotify library.
     */
    private void loadLibrary() {

        message.setText("Loading Spotify library...");

        viewModel.setBusy(true);

        loadButton.setEnabled(false);

        viewController.execute();
    }

    /**
     * Imports the selected collection.
     */
    private void importSelected() {

        final SpotifyCollection selected =
                collections.getSelectedValue();

        if (selected == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Select a collection first.",
                    "No collection selected",
                    JOptionPane.INFORMATION_MESSAGE);

            return;
        }

        if (!selected.isImportable()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Only playlists you own or collaborate on "
                            + "can be imported.",
                    "Collection unavailable",
                    JOptionPane.INFORMATION_MESSAGE);

            return;
        }

        message.setText(
                "Importing " + selected.getName() + "...");

        viewModel.setBusy(true);

        importButton.setEnabled(false);

        importController.execute(selected);
    }

    /**
     * Refreshes the Swing components from the view model.
     */
    private void refreshFromState() {

        message.setText(viewModel.getMessage());

        listModel.clear();

        for (SpotifyCollection collection
                : viewModel.getCollections()) {

            listModel.addElement(collection);
        }

        loadButton.setEnabled(!viewModel.isBusy());

        importButton.setEnabled(!viewModel.isBusy());
    }
}
