package view;

import interface_adapter.analyze_tracks.AnalyzeTracksState;
import interface_adapter.analyze_tracks.AnalyzeTracksViewModel;
import interface_adapter.analyze_tracks.AnalyzeTracksViewModelListener;
import interface_adapter.analyze_tracks.ChartSlice;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.plot.PiePlot;
import org.jfree.data.general.DefaultPieDataset;

/**
 * Screen for the Analyze Tracks use case: a pie chart of how often each artist
 * appears among the tracks the user was looking at.
 */
public class AnalyzeTracksView extends JPanel implements AnalyzeTracksViewModelListener {

  private Runnable backAction;

  private final JButton backButton = new JButton("Back");
  private final JLabel messageLabel = new JLabel(" ", SwingConstants.CENTER);

  private final DefaultPieDataset<String> dataset = new DefaultPieDataset<>();
  private final JFreeChart chart;

  /**
   * Creates the view and subscribes it to the given view model.
   *
   * @param viewModel the view model whose state this view displays
   */
  public AnalyzeTracksView(AnalyzeTracksViewModel viewModel) {
    viewModel.addListener(this);

    chart = ChartFactory.createPieChart("", dataset, true, true, false);
    configureChart();

    setLayout(new BorderLayout(0, 12));
    setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
    add(buildHeader(), BorderLayout.NORTH);
    add(new ChartPanel(chart), BorderLayout.CENTER);
    add(messageLabel, BorderLayout.SOUTH);

    wireActions();
  }

  private void configureChart() {
    chart.setBackgroundPaint(getBackground());
    @SuppressWarnings("unchecked")
    final PiePlot<String> plot = (PiePlot<String>) chart.getPlot();
    plot.setBackgroundPaint(Color.WHITE);
    plot.setOutlineVisible(false);
    plot.setLabelGenerator(new StandardPieSectionLabelGenerator("{0}: {1} ({2})"));
    plot.setNoDataMessage("No tracks to analyze");
  }

  private JPanel buildHeader() {
    final JPanel header = new JPanel(new BorderLayout());
    final JLabel title = new JLabel("Analyze Tracks");
    title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
    header.add(title, BorderLayout.WEST);

    final JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
    controls.add(backButton);
    header.add(controls, BorderLayout.EAST);
    return header;
  }

  private void wireActions() {
    backButton.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent evt) {
        if (backAction != null) {
          backAction.run();
        }
      }
    });
  }

  public void setBackAction(Runnable backAction) {
    this.backAction = backAction;
  }

  @Override
  public void onAnalyzeTracksStateChanged(final AnalyzeTracksState state) {
    if (SwingUtilities.isEventDispatchThread()) {
      render(state);
    } else {
      SwingUtilities.invokeLater(new Runnable() {
        @Override
        public void run() {
          render(state);
        }
      });
    }
  }

  private void render(AnalyzeTracksState state) {
    dataset.clear();
    for (ChartSlice slice : state.getSlices()) {
      dataset.setValue(slice.getLabel(), slice.getCount());
    }
    chart.setTitle(state.getChartTitle());

    final String message = state.getMessage();
    messageLabel.setText(message.isEmpty() ? " " : message);
  }
}
