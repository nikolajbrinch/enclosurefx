package org.enclosurefx.physics.calculations;

import java.util.function.Function;
import org.enclosurefx.domain.driver.ThieleSmallParameters;
import org.enclosurefx.domain.enclosure.Enclosure;
import org.enclosurefx.domain.enclosure.EnclosureLossMode;
import org.enclosurefx.domain.enclosure.VentedEnclosure;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.math.Value;

/**
 * Check physically impossible supplied or derived inputs before scheduling curves.
 *
 * <p>Absent inputs are not treated as invalid: other validation handles missing
 * values. Only losses used by the selected loss model participate.
 */
public final class PhysicalInputValidation {

  private PhysicalInputValidation() {}

  /** Reuse the shared numeric positivity rule; do not introduce a second evaluator. */
  public static <T> boolean nonPositive(ParameterValue<T> parameter,
      Function<T, Value> value) {
    return parameter.optional()
        .map(value)
        .map(v -> !CalculationInputs.positive(v))
        .orElse(false);
  }

  public static boolean invalidDriver(ThieleSmallParameters p) {
    return nonPositive(p.fs(), v -> v.hertz())
        || nonPositive(p.qes(), v -> v.value())
        || nonPositive(p.qms(), v -> v.value())
        || nonPositive(p.qts(), v -> v.value())
        || nonPositive(p.vas(), v -> v.cubicMetres())
        || nonPositive(p.re(), v -> v.ohms())
        || nonPositive(p.sd(), v -> v.squareMetres())
        || nonPositive(p.mms(), v -> v.kilograms())
        || nonPositive(p.cms(), v -> v.metresPerNewton())
        || nonPositive(p.bl(), v -> v.teslaMetres())
        || nonPositive(p.rms(), v -> v.newtonSecondsPerMetre());
  }

  public static boolean invalidLosses(Enclosure enclosure) {
    var losses = enclosure.losses();
    if (losses.mode() == EnclosureLossMode.COMBINED) {
      return nonPositive(losses.qb(), v -> v.value());
    }
    return nonPositive(losses.qa(), v -> v.value())
        || nonPositive(losses.ql(), v -> v.value())
        || enclosure instanceof VentedEnclosure vented
            && nonPositive(vented.qp(), v -> v.value());
  }
}
