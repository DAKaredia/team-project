package interface_adapter.analyze_tracks;

/**
 * One slice of the Analyze Tracks pie chart: a label and how many tracks it covers.
 */
public class ChartSlice {

  private final String label;
  private final int count;

  /**
   * Creates a slice.
   *
   * @param label the artist or group shown on the slice
   * @param count how many tracks the slice covers
   */
  public ChartSlice(String label, int count) {
    this.label = label;
    this.count = count;
  }

  public String getLabel() {
    return label;
  }

  public int getCount() {
    return count;
  }
}
