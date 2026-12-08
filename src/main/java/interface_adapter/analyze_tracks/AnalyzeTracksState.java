package interface_adapter.analyze_tracks;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The State for the Analyze Tracks View.
 */
public class AnalyzeTracksState {

  private String chartTitle = "";
  private List<ChartSlice> slices = Collections.emptyList();
  private String message = "";

  /**
   * Creates a copy of the given state.
   *
   * @param copy the state to copy
   */
  public AnalyzeTracksState(AnalyzeTracksState copy) {
    chartTitle = copy.chartTitle;
    slices = copy.slices;
    message = copy.message;
  }

  /**
   * Creates an empty state.
   */
  public AnalyzeTracksState() {
  }

  public String getChartTitle() {
    return chartTitle;
  }

  public void setChartTitle(String chartTitle) {
    this.chartTitle = chartTitle;
  }

  /**
   * Returns the pie slices in display order.
   *
   * @return an unmodifiable list of slices
   */
  public List<ChartSlice> getSlices() {
    return slices;
  }

  public void setSlices(List<ChartSlice> slices) {
    this.slices = Collections.unmodifiableList(new ArrayList<>(slices));
  }

  /**
   * Returns a line describing the analysis or explaining why there is none.
   *
   * @return the message, or "" if there is nothing to show
   */
  public String getMessage() {
    return message;
  }

  public void setMessage(String message) {
    this.message = message == null ? "" : message;
  }
}
