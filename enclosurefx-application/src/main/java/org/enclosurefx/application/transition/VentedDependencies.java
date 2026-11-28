package org.enclosurefx.application.transition;

import static org.enclosurefx.domain.parameter.Parameters.calculated;
import static org.enclosurefx.domain.parameter.Parameters.missing;

import org.enclosurefx.domain.enclosure.VentedEnclosure;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.parameter.SuppliedValue;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.physics.formulas.AcousticConstants;
import org.enclosurefx.physics.vented.calculations.PortCalculator;

/** Pure dependency resolution after an explicit edit has been applied. */
final class VentedDependencies {
  private final PortCalculator calculator = new PortCalculator();

  VentedEnclosure afterPortLengthEdit(VentedEnclosure enclosure) {
    var volume = enclosure.netVolume().optional();
    if (volume.isEmpty()) return enclosure.withTuning(missing());
    var tuning = calculator.tuningFrequency(
        enclosure.port(), volume.orElseThrow(), AcousticConstants.SPEED_OF_SOUND);
    ParameterValue<Frequency> value = tuning.<ParameterValue<Frequency>>map(
        v -> calculated(v)).orElseGet(() -> missing());
    return enclosure.withTuning(value);
  }

  VentedEnclosure afterTuningEdit(VentedEnclosure enclosure) {
    var volume = enclosure.netVolume().optional();
    var tuning = enclosure.tuning().optional();
    if (volume.isEmpty() || tuning.isEmpty())
      return enclosure.withPort(enclosure.port().withLength(missing()));
    var length = calculator.requiredPhysicalLength(
        enclosure.port(), volume.orElseThrow(), tuning.orElseThrow(),
        AcousticConstants.SPEED_OF_SOUND);
    ParameterValue<Length> value = length.<ParameterValue<Length>>map(
        v -> calculated(v)).orElseGet(() -> missing());
    return enclosure.withPort(enclosure.port().withLength(value));
  }

  /**
   * Changing an inlet/outlet termination affects acoustic end correction.
   * Unlike a volume/geometry edit, this does not invalidate an existing
   * calculated Fb when both tuning and length are derived (e.g. imported
   * or legacy designs): retain Fb and solve the new physical length.
   */
  VentedEnclosure afterTerminationEdit(VentedEnclosure enclosure) {
    if (enclosure.tuning() instanceof SuppliedValue<?>) return afterTuningEdit(enclosure);
    if (enclosure.port().length() instanceof SuppliedValue<?>) return afterPortLengthEdit(enclosure);
    if (enclosure.tuning().optional().isPresent()) return afterTuningEdit(enclosure);
    return afterIndirectEdit(enclosure);
  }

  VentedEnclosure afterIndirectEdit(VentedEnclosure enclosure) {
    if (enclosure.tuning() instanceof SuppliedValue<?>) return afterTuningEdit(enclosure);
    if (enclosure.port().length() instanceof SuppliedValue<?>) return afterPortLengthEdit(enclosure);
    return enclosure.withTuning(missing()).withPort(enclosure.port().withLength(missing()));
  }
}
