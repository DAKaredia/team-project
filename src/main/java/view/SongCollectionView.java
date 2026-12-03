package view;

import interface_adapter.song_collection.SongCollectionState;
import interface_adapter.song_collection.SongCollectionViewModel;
import interface_adapter.song_collection.SongCollectionViewModelListener;
import interface_adapter.song_collection.SongRow;
import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;

/**
 * The View that shows a collection of songs, such as search results or the songs on a playlist.
 *
 * <p>It displays whatever is in its {@link SongCollectionViewModel}, so any use case can
 * show songs here by updating that view model.
 */
public class SongCollectionView extends JPanel implements SongCollectionViewModelListener {

  private static final String[] COLUMNS = {"#", "Title", "Artist", "Album", "Year"};
  private static final int[] COLUMN_WIDTHS = {30, 260, 200, 230, 60};
  private static final int ROW_HEIGHT = 28;

  private final SongCollectionViewModel songCollectionViewModel;

  private final JLabel message;
  private final DefaultTableModel songsModel;

  /**
   * Creates the view and subscribes it to the given view model.
   *
   * @param songCollectionViewModel the view model whose state this view displays
   */
  public SongCollectionView(SongCollectionViewModel songCollectionViewModel) {

    this.songCollectionViewModel = songCollectionViewModel;
    this.songCollectionViewModel.addListener(this);

    message = new JLabel(" ", SwingConstants.CENTER);

    songsModel = new DefaultTableModel(COLUMNS, 0) {
      @Override
      public boolean isCellEditable(int row, int column) {
        return false;
      }
    };

    this.setLayout(new BorderLayout(0, 8));
    this.add(message, BorderLayout.NORTH);
    this.add(new JScrollPane(createSongsTable()), BorderLayout.CENTER);

    stateChanged();
  }

  private JTable createSongsTable() {
    final JTable table = new JTable(songsModel);
    table.setRowHeight(ROW_HEIGHT);
    table.setFillsViewportHeight(true);
    table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    table.getTableHeader().setReorderingAllowed(false);

    final TableColumnModel columns = table.getColumnModel();
    for (int i = 0; i < COLUMN_WIDTHS.length; i++) {
      columns.getColumn(i).setPreferredWidth(COLUMN_WIDTHS[i]);
    }
    return table;
  }

  /**
   * Shows that new songs are on their way, e.g. "Searching...". The songs replace this
   * message when they arrive.
   *
   * @param pendingMessage the message to show until then
   */
  public void showPending(String pendingMessage) {
    message.setText(pendingMessage);
  }

  @Override
  public void stateChanged() {

    final SongCollectionState state = songCollectionViewModel.getState();

    final String text = state.getMessage();
    // A single space keeps the label's height when there is nothing to say.
    message.setText(text == null || text.isEmpty() ? " " : text);

    songsModel.setRowCount(0);

    int position = 1;
    for (SongRow song : state.getSongs()) {
      songsModel.addRow(new Object[] {
          position++,
          song.getTitle(),
          song.getArtists(),
          song.getAlbum(),
          song.getReleaseYear()
      });
    }
  }
}
