package org.enclosurefx.application.calculation;

import java.util.Objects;
import org.enclosurefx.application.settings.CalculationPrecision;
import org.enclosurefx.kernel.Kernel;

/** Resolves a runtime preference without leaking wildcard numeric types into the UI. */
public final class PrecisionStrategies {
  private PrecisionStrategies() {}

  public static DesignCalculator create(CalculationPrecision precision, Kernel kernel) {
    return switch (Objects.requireNonNull(precision)) {
      case FAST -> new FastPrecisionStrategy().createCalculator(kernel);
      case PRECISE -> new PrecisePrecisionStrategy().createCalculator(kernel);
      case ULTRA_PRECISE -> new UltraPrecisePrecisionStrategy().createCalculator(kernel);
    };
  }
}
