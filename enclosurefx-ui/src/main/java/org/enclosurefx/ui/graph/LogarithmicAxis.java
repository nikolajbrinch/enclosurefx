package org.enclosurefx.ui.graph;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.chart.ValueAxis;

public final class LogarithmicAxis extends ValueAxis<Number> {

  public LogarithmicAxis(double lowerBound, double upperBound) {
    if (lowerBound <= 0) {
      throw new IllegalArgumentException("Lower bound must be greater than zero");
    }

    if (upperBound <= lowerBound) {
      throw new IllegalArgumentException("Upper bound must be greater than lower bound");
    }

    setLowerBound(lowerBound);
    setUpperBound(upperBound);

    setAutoRanging(false);
  }

  public double frequencyLowerBound() {
    return getLowerBound();
  }

  public double frequencyUpperBound() {
    return getUpperBound();
  }

  public void setFrequencyBounds(double minimum, double maximum) {
    if (!(minimum > 0) || !(maximum > minimum) || !Double.isFinite(maximum)) {
      throw new IllegalArgumentException("Invalid logarithmic frequency bounds");
    }
    setLowerBound(minimum);
    setUpperBound(maximum);
  }

  @Override
  protected Object getRange() {
    return new double[]{getLowerBound(), getUpperBound()};
  }

  @Override
  protected void setRange(Object range, boolean animate) {
    var values = (double[]) range;

    setLowerBound(values[0]);
    setUpperBound(values[1]);
  }

  private static final double[] MULTIPLIERS = {1, 2, 5};
  private static final DecimalFormat FREQUENCY_LABEL =
      new DecimalFormat("0.########", DecimalFormatSymbols.getInstance());

  @Override
  protected List<Number> calculateTickValues(double length, Object range) {
    var bounds = (double[]) range;
    double lower = bounds[0], upper = bounds[1];
    var ticks = new ArrayList<Number>();
    // Select a uniform logarithmic subdivision, rather than greedily selecting labels.
    double pixelsPerDecade = length / Math.log10(upper / lower);
    int decadeStep = Math.max(1, (int) Math.ceil(85 / pixelsPerDecade));
    boolean subdivisions = pixelsPerDecade >= 320;

    int firstDecade = (int) Math.floor(Math.log10(lower));
    for (int decade = firstDecade;
         decade <= (int) Math.ceil(Math.log10(upper)); decade++) {
      if ((decade - firstDecade) % decadeStep != 0) continue;
      double base = Math.pow(10, decade);
      for (double multiplier : MULTIPLIERS) {
        if (multiplier != 1 && (!subdivisions || decadeStep != 1)) continue;
        double tick = base * multiplier;
        if (tick > lower && tick < upper
            && length * Math.log10(tick / lower) / Math.log10(upper / lower) >= 55
            && length * Math.log10(upper / tick) / Math.log10(upper / lower) >= 55) {
          ticks.add(tick);
        }
      }
    }
    // Show explicit endpoints, without changing the data-to-pixel transformation.
    ticks.add(0, lower);
    ticks.add(upper);
    return ticks;
  }

  @Override
  protected List<Number> calculateMinorTickMarks() {
    return minorFrequencies();
  }

  public List<Number> minorFrequencies() {
    var lower = getLowerBound();
    var upper = getUpperBound();
    double width = getWidth();
    var result = new ArrayList<Number>();
    if (width <= 0) return result;

    var major = calculateTickValues(width, new double[]{lower, upper});
    double lastPosition = Double.NEGATIVE_INFINITY;
    for (int decade = (int) Math.floor(Math.log10(lower));
         decade <= (int) Math.ceil(Math.log10(upper)); decade++) {
      double base = Math.pow(10, decade);
      for (int multiplier = 1; multiplier <= 9; multiplier++) {
        double value = base * multiplier;
        if (value <= lower || value >= upper) continue;
        double position = getDisplayPosition(value);
        if (position - lastPosition < 14) continue;
        boolean majorTick = false;
        for (Number tick : major) {
          if (Math.abs(getDisplayPosition(tick) - position) < 3) {
            majorTick = true;
            break;
          }
        }
        if (!majorTick) {
          result.add(value);
          lastPosition = position;
        }
      }
    }
    return result;
  }

  @Override
  protected String getTickMarkLabel(Number value) {
    double frequency = value.doubleValue();
    return frequency >= 1000
        ? FREQUENCY_LABEL.format(frequency / 1000) + "k"
        : FREQUENCY_LABEL.format(frequency);
  }

  @Override
  public double getDisplayPosition(Number value) {
    var numeric = value.doubleValue();

    if (numeric <= 0) {
      return Double.NaN;
    }

    var logLower = Math.log10(getLowerBound());
    var logUpper = Math.log10(getUpperBound());

    var position = (Math.log10(numeric) - logLower) / (logUpper - logLower);

    if (getSide().isVertical()) {
      return (1.0 - position) * getHeight();
    }

    return position * getWidth();
  }

  @Override
  public Number getValueForDisplay(double displayPosition) {
    double position;

    if (getSide().isVertical()) {
      position = 1.0 - displayPosition / getHeight();
    } else {
      position = displayPosition / getWidth();
    }

    var logLower = Math.log10(getLowerBound());
    var logUpper = Math.log10(getUpperBound());

    return Math.pow(10, logLower + position * (logUpper - logLower));
  }

  @Override
  public boolean isValueOnAxis(Number value) {
    var numeric = value.doubleValue();

    return numeric >= getLowerBound() && numeric <= getUpperBound();
  }

  @Override
  public double toNumericValue(Number value) {
    return value.doubleValue();
  }

  @Override
  public Number toRealValue(double value) {
    return value;
  }
}
