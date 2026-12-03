package use_case.search_tracks;

/**
 * Thrown by a {@link TrackSearchDataAccessInterface} when a search cannot be completed.
 * Its message is meant to be shown to the user.
 */
public class TrackSearchException extends Exception {

  /**
   * Creates the exception.
   *
   * @param message the explanation, suitable for showing to the user
   */
  public TrackSearchException(String message) {
    super(message);
  }

  /**
   * Creates the exception with the failure that caused it.
   *
   * @param message the explanation, suitable for showing to the user
   * @param cause the underlying failure
   */
  public TrackSearchException(String message, Throwable cause) {
    super(message, cause);
  }
}
