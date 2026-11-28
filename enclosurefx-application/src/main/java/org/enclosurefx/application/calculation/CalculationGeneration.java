package org.enclosurefx.application.calculation;

/**
 * Monotonically increasing generation token for asynchronous calculations.
 * A callback may publish its result only while its token is current.
 *
 * Owned by the UI thread; all calls, including publication, must occur on
 * the JavaFX application thread. Not intended as a thread-safe counter.
 */
public final class CalculationGeneration {
  private long current;

  public long next() {
    return ++current;
  }

  public boolean isCurrent(long token) {
    return token == current;
  }
}
