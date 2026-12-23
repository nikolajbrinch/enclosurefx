package org.enclosurefx.physics.vented.calculations;

import org.enclosurefx.domain.enclosure.VentedEnclosure;
import org.enclosurefx.domain.parameter.CalculatedValue;
import org.enclosurefx.domain.port.CircularPortGeometry;
import org.enclosurefx.domain.port.RectangularPortGeometry;
import org.enclosurefx.physics.calculations.CalculationInputs;
import org.enclosurefx.physics.formulas.AcousticConstants;

/** Distinguishes incomplete editing from invalid dimensions and impossible physical ports. */
public final class PortTuningValidation {
  public enum Status {
    INCOMPLETE, INVALID_DIMENSIONS, UNREALIZABLE, VALID
  }

  private static final PortCalculator CALCULATOR = new PortCalculator();

  private PortTuningValidation() {}

  public static Status assess(VentedEnclosure enclosure) {
    var volume = enclosure.netVolume().optional();
    var tuning = enclosure.tuning().optional();
    if (volume.isEmpty() || tuning.isEmpty()) return Status.INCOMPLETE;
    if (!CalculationInputs.positive(volume.orElseThrow().cubicMetres())
        || !CalculationInputs.positive(tuning.orElseThrow().hertz())) {
      return Status.INVALID_DIMENSIONS;
    }

    switch (enclosure.port().geometry()) {
      case CircularPortGeometry circular -> {
        var diameter = circular.diameter().optional();
        if (diameter.isEmpty()) return Status.INCOMPLETE;
        if (!CalculationInputs.positive(diameter.orElseThrow().metres())) {
          return Status.INVALID_DIMENSIONS;
        }
      }
      case RectangularPortGeometry rectangular -> {
        var width = rectangular.width().optional();
        var height = rectangular.height().optional();
        if (width.isEmpty() || height.isEmpty()) return Status.INCOMPLETE;
        if (!CalculationInputs.positive(width.orElseThrow().metres())
            || !CalculationInputs.positive(height.orElseThrow().metres())) {
          return Status.INVALID_DIMENSIONS;
        }
      }
    }

    var length = enclosure.port().length().optional();
    if (length.isPresent() && !CalculationInputs.positive(length.orElseThrow().metres())) {
      return enclosure.port().length() instanceof CalculatedValue<?>
          ? Status.UNREALIZABLE : Status.INVALID_DIMENSIONS;
    }
    var required = CALCULATOR.requiredPhysicalLength(enclosure.port(),
        volume.orElseThrow(), tuning.orElseThrow(), AcousticConstants.SPEED_OF_SOUND);
    if (required.isEmpty()) return Status.INCOMPLETE;

    return CalculationInputs.positive(required.orElseThrow().metres())
        ? Status.VALID : Status.UNREALIZABLE;
  }
}
