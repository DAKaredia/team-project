package interface_adapter.analyze_tracks;

import interface_adapter.ViewManagerModel;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import use_case.analyze_tracks.AnalyzeTracksOutputBoundary;
import use_case.analyze_tracks.AnalyzeTracksOutputData;

/**
 * Presenter for the Analyze Tracks use case. Turns artist frequencies into pie slices,
 * grouping the long tail into an "Other" slice, and switches to the analysis view.
 */
public class AnalyzeTracksPresenter implements AnalyzeTracksOutputBoundary {

  /** Most individual slices shown before the rest are grouped into "Other". */
  static final int MAX_SLICES = 10;

  private static final String CHART_TITLE = "Artist Frequency";

  private final AnalyzeTracksViewModel viewModel;
  private final ViewManagerModel viewManagerModel;

  /**
   * Creates the presenter.
   *
   * @param viewModel        the view model for the analysis view
   * @param viewManagerModel switches the active view
   */
  public AnalyzeTracksPresenter(AnalyzeTracksViewModel viewModel,
                                ViewManagerModel viewManagerModel) {
    this.viewModel = viewModel;
    this.viewManagerModel = viewManagerModel;
  }

  @Override
  public void prepareSuccessView(AnalyzeTracksOutputData outputData) {
    final List<ChartSlice> slices = new ArrayList<>();
    int otherCount = 0;
    int otherLabels = 0;
    for (Map.Entry<String, Integer> entry : outputData.getArtistFrequencies().entrySet()) {
      if (slices.size() < MAX_SLICES) {
        slices.add(new ChartSlice(entry.getKey(), entry.getValue()));
      } else {
        otherCount += entry.getValue();
        otherLabels++;
      }
    }
    if (otherLabels > 0) {
      slices.add(new ChartSlice("Other (" + otherLabels + " more)", otherCount));
    }

    final int distinct = outputData.getArtistFrequencies().size();
    final int tracks = outputData.getTrackCount();

    final AnalyzeTracksState state = viewModel.getState();
    state.setChartTitle(CHART_TITLE);
    state.setSlices(slices);
    state.setMessage(distinct + " artist" + (distinct == 1 ? "" : "s")
        + " across " + tracks + " track" + (tracks == 1 ? "" : "s"));
    show(state);
  }

  @Override
  public void prepareFailView(String errorMessage) {
    final AnalyzeTracksState state = viewModel.getState();
    state.setChartTitle(CHART_TITLE);
    state.setSlices(new ArrayList<ChartSlice>());
    state.setMessage(errorMessage);
    show(state);
  }

  private void show(AnalyzeTracksState state) {
    viewModel.setState(state);
    viewModel.fireStateChanged();
    viewManagerModel.setState(AnalyzeTracksViewModel.VIEW_NAME);
    viewManagerModel.notifyViewChanged();
  }
}
