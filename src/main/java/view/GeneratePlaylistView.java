package view;

import interface_adapter.generate_playlist.GeneratePlaylistController;
import interface_adapter.generate_playlist.GeneratePlaylistRow;
import interface_adapter.generate_playlist.GeneratePlaylistSourceOption;
import interface_adapter.generate_playlist.GeneratePlaylistState;
import interface_adapter.generate_playlist.GeneratePlaylistViewModel;
import interface_adapter.generate_playlist.GeneratePlaylistViewModelListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import interface_adapter.export_spotify_playlist.ExportSpotifyPlaylistController;
import java.awt.Desktop;
import java.net.URI;

/**
 * Swing panel for Use Case 5: Generate Personalized Playlist.
 * Lets the user choose a seed source, set a playlist name, optional genre/artist filters,
 * and size, then displays the ranked tracks along with match scores and explanations.
 */
public class GeneratePlaylistView extends JPanel implements GeneratePlaylistViewModelListener {

    private static final String[] COLUMNS = {
            "Title", "Artist", "Album", "Year", "Match %", "Why It Matches"
    };

    private final GeneratePlaylistViewModel viewModel;
    private GeneratePlaylistController controller;
    private Runnable backAction;

    private final JComboBox<GeneratePlaylistSourceOption> sourceComboBox = new JComboBox<>();
    private final JTextField playlistNameField = new JTextField(16);
    private final JTextField genreFilterField = new JTextField(14);
    private final JTextField artistFilterField = new JTextField(14);
    private final JSpinner sizeSpinner = new JSpinner(new SpinnerNumberModel(15, 1, 50, 1));
    private final JButton generateButton = new JButton("Generate Playlist");
    private final JButton clearFiltersButton = new JButton("Clear Filters");
    private final JButton backButton = new JButton("Back");
    private final JLabel statusLabel = new JLabel(" ");

    private final DefaultTableModel tableModel;
    private final JTable resultsTable;
    private ExportSpotifyPlaylistController exportController;

    private final JButton exportButton = new JButton("Export to Spotify");
    private final JLabel exportStatusLabel = new JLabel(" ");

    /**
     * Constructs the GeneratePlaylistView and subscribes to its ViewModel.
     *
     * @param viewModel the observable view model for this screen
     */
    public GeneratePlaylistView(GeneratePlaylistViewModel viewModel) {
        this.viewModel = viewModel;
        this.viewModel.addListener(this);

        this.tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        this.resultsTable = new JTable(tableModel);

        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        add(buildTopSection(), BorderLayout.NORTH);
        add(buildTableSection(), BorderLayout.CENTER);
        add(buildStatusSection(), BorderLayout.SOUTH);

        wireActions();
    }

    private JPanel buildTopSection() {
        final JPanel top = new JPanel(new BorderLayout(0, 10));

        final JPanel header = new JPanel(new BorderLayout());
        final JLabel title = new JLabel("Generate Personalized Playlist");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        header.add(title, BorderLayout.WEST);
        header.add(backButton, BorderLayout.EAST);
        top.add(header, BorderLayout.NORTH);

        final JPanel controls = new JPanel(new GridBagLayout());
        final GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        controls.add(new JLabel("Seed Source:"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        controls.add(sourceComboBox, gbc);
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;

        gbc.gridx = 0;
        gbc.gridy = 1;
        controls.add(new JLabel("Playlist Name:"), gbc);
        gbc.gridx = 1;
        controls.add(playlistNameField, gbc);

        gbc.gridx = 2;
        controls.add(new JLabel("Tracks:"), gbc);
        gbc.gridx = 3;
        controls.add(sizeSpinner, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        controls.add(new JLabel("Genre Filter:"), gbc);
        gbc.gridx = 1;
        controls.add(genreFilterField, gbc);

        gbc.gridx = 2;
        controls.add(new JLabel("Artist Filter:"), gbc);
        gbc.gridx = 3;
        controls.add(artistFilterField, gbc);

        final JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttonRow.add(generateButton);
        buttonRow.add(clearFiltersButton);
        buttonRow.add(exportButton);

        exportButton.setEnabled(false);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 4;
        controls.add(buttonRow, gbc);

        top.add(controls, BorderLayout.CENTER);
        return top;
    }

    private JScrollPane buildTableSection() {
        resultsTable.setRowHeight(26);
        resultsTable.setFillsViewportHeight(true);
        resultsTable.getColumnModel().getColumn(0).setPreferredWidth(160);
        resultsTable.getColumnModel().getColumn(1).setPreferredWidth(130);
        resultsTable.getColumnModel().getColumn(2).setPreferredWidth(130);
        resultsTable.getColumnModel().getColumn(3).setPreferredWidth(50);
        resultsTable.getColumnModel().getColumn(4).setPreferredWidth(70);
        resultsTable.getColumnModel().getColumn(5).setPreferredWidth(240);

        final JScrollPane scrollPane = new JScrollPane(resultsTable);
        scrollPane.setPreferredSize(new Dimension(780, 340));
        return scrollPane;
    }

    private JPanel buildStatusSection() {
        final JPanel footer = new JPanel(new BorderLayout());

        final JPanel labels = new JPanel(new java.awt.GridLayout(2, 1));
        labels.add(statusLabel);
        labels.add(exportStatusLabel);

        footer.add(labels, BorderLayout.CENTER);
        return footer;
    }

    private void wireActions() {
        final ActionListener triggerGenerate = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                triggerGeneration();
            }
        };

        generateButton.addActionListener(triggerGenerate);
        playlistNameField.addActionListener(triggerGenerate);
        genreFilterField.addActionListener(triggerGenerate);
        artistFilterField.addActionListener(triggerGenerate);

        clearFiltersButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                genreFilterField.setText("");
                artistFilterField.setText("");
            }
        });

        exportButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                exportCurrentPlaylist();
            }
        });

        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                if (backAction != null) {
                    backAction.run();
                }
            }
        });
    }

    private void triggerGeneration() {
        if (controller == null) {
            return;
        }

        generateButton.setEnabled(false);

        // Clear the previous generated playlist and export result.
        final GeneratePlaylistState currentState = viewModel.getState();
        currentState.setGeneratedPlaylist(null);
        currentState.setSpotifyPlaylistUrl("");
        currentState.setExportStatusMessage("");
        currentState.setExportErrorMessage("");
        currentState.setExporting(false);
        currentState.setErrorMessage("");

        // Save the cleared state without notifying listeners yet.
        viewModel.setState(currentState);

        // Display the loading message while generation runs.
        statusLabel.setForeground(Color.DARK_GRAY);
        statusLabel.setText(
                "Analyzing your taste and generating recommendations...");

        exportStatusLabel.setText(" ");
        exportButton.setEnabled(false);

        final String name = playlistNameField.getText();
        final String genre = genreFilterField.getText();
        final String artist = artistFilterField.getText();
        final int size = ((Number) sizeSpinner.getValue()).intValue();

        final GeneratePlaylistSourceOption selectedSource =
                (GeneratePlaylistSourceOption) sourceComboBox.getSelectedItem();

        if (selectedSource != null) {
            controller.execute(name, genre, artist, size, selectedSource.getId());
        } else {
            controller.execute(name, genre, artist, size);
        }
    }

    public void setGeneratePlaylistController(GeneratePlaylistController controller) {
        this.controller = controller;
    }

    public void setBackAction(Runnable backAction) {
        this.backAction = backAction;
    }

    /**
     * Populates the seed source dropdown and selects the default option.
     *
     * @param options         available seed sources
     * @param defaultSourceId the option ID to pre-select
     */
    public void setSourceOptions(List<GeneratePlaylistSourceOption> options,
                                 String defaultSourceId) {
        sourceComboBox.removeAllItems();
        int defaultIndex = 0;
        for (int i = 0; i < options.size(); i++) {
            final GeneratePlaylistSourceOption option = options.get(i);
            sourceComboBox.addItem(option);
            if (defaultSourceId != null && defaultSourceId.equals(option.getId())) {
                defaultIndex = i;
            }
        }
        if (sourceComboBox.getItemCount() > 0) {
            sourceComboBox.setSelectedIndex(defaultIndex);
        }
    }

    public void setExportSpotifyPlaylistController(
            ExportSpotifyPlaylistController controller) {
        this.exportController = controller;
    }

    private void exportCurrentPlaylist() {
        final GeneratePlaylistState state = viewModel.getState();

        // If the playlist has already been exported, open it in Spotify.
        if (!state.getSpotifyPlaylistUrl().isEmpty()) {
            try {
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().browse(
                            new URI(state.getSpotifyPlaylistUrl()));
                } else {
                    exportStatusLabel.setText(
                            "Open this Spotify URL: " + state.getSpotifyPlaylistUrl());
                }
            } catch (Exception ex) {
                exportStatusLabel.setText(
                        "Could not open Spotify: " + ex.getMessage());
            }
            return;
        }

        if (exportController == null
                || state.getGeneratedPlaylist() == null
                || state.isExporting()) {
            return;
        }

        state.setExporting(true);
        state.setExportErrorMessage("");
        state.setExportStatusMessage(
                "Creating your private Spotify playlist...");

        viewModel.setState(state);
        viewModel.fireStateChanged();

        exportController.execute(state.getGeneratedPlaylist());
    }

    public void clearResults() {
        viewModel.clear();

        tableModel.setRowCount(0);

        statusLabel.setForeground(Color.DARK_GRAY);
        statusLabel.setText(" ");

        exportStatusLabel.setText(" ");
        exportButton.setText("Export to Spotify");
        exportButton.setEnabled(false);

        generateButton.setEnabled(true);
    }

    @Override
    public void onGeneratePlaylistStateChanged(final GeneratePlaylistState state) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                generateButton.setEnabled(true);

                exportButton.setEnabled(
                        state.getGeneratedPlaylist() != null && !state.isExporting());

                exportButton.setText(state.getSpotifyPlaylistUrl().isEmpty()
                        ? "Export to Spotify" : "Open in Spotify");

                if (state.isExporting()) {
                    exportButton.setEnabled(false);
                }

                tableModel.setRowCount(0);
                for (GeneratePlaylistRow row : state.getRows()) {
                    final String yearDisplay = row.getReleaseYear() > 0
                            ? String.valueOf(row.getReleaseYear())
                            : "-";
                    tableModel.addRow(new Object[] {
                            row.getTitle(),
                            row.getArtists(),
                            row.getAlbum(),
                            yearDisplay,
                            row.getMatchPercentage() + "%",
                            row.getExplanation()
                    });
                }

                if (!state.getErrorMessage().isEmpty()) {
                    statusLabel.setForeground(new Color(180, 35, 24));
                    statusLabel.setText(state.getErrorMessage());
                } else {
                    statusLabel.setForeground(new Color(22, 110, 55));
                    statusLabel.setText(state.getStatusMessage().isEmpty()
                            ? " "
                            : state.getStatusMessage());
                }
                if (!state.getExportErrorMessage().isEmpty()) {
                    exportStatusLabel.setForeground(new Color(180, 35, 24));
                    exportStatusLabel.setText(state.getExportErrorMessage());
                } else {
                    exportStatusLabel.setForeground(new Color(22, 110, 55));
                    exportStatusLabel.setText(state.getExportStatusMessage().isEmpty()
                            ? " " : state.getExportStatusMessage());
                }
            }
        });
    }
}