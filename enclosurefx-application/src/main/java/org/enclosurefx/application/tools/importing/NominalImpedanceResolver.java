package org.enclosurefx.application.tools.importing;

import static org.enclosurefx.domain.parameter.Parameters.missing;
import static org.enclosurefx.domain.parameter.Parameters.supplied;

import java.math.BigDecimal;
import java.util.List;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.parameter.Parameters;
import org.enclosurefx.domain.quantity.NominalImpedance;
import org.enclosurefx.math.DecimalMath;
import org.enclosurefx.math.Values;

public final class NominalImpedanceResolver {

  private static final List<Integer> NOMINAL_IMPEDANCES =
      List.of(
          1,
          2,
          4,
          6,
          8,
          16
      );

  private static final BigDecimal MIN_RATIO = new BigDecimal("0.55");

  private static final BigDecimal MAX_RATIO = new BigDecimal("0.90");

  private static final BigDecimal TYPICAL_RATIO = new BigDecimal("0.70");

  public ParameterValue<NominalImpedance> resolve(DriverRow row) {
    var nominal = row.nominalImpedanceOhms();

    if (nominal != null && !nominal.isBlank()) {
      var value = new BigDecimal(nominal).stripTrailingZeros();

      return supplied(new NominalImpedance(value.scale() <= 0 ? Values.of(value.longValueExact()) : Values.decimal(value)));
    }

    var reValue = row.reOhms();

    if (reValue == null || reValue.isBlank()) {
      return missing();
    }

    var re = new BigDecimal(reValue);

    return NOMINAL_IMPEDANCES.stream()
        .filter(candidate -> isPlausible(re, candidate))
        .min((left, right) -> distanceFromTypicalRatio(re, left).compareTo(distanceFromTypicalRatio(re, right)))
        .map(Values::of)
        .map(NominalImpedance::new)
        .<ParameterValue<NominalImpedance>>map(Parameters::calculated)
        .orElseGet(Parameters::missing);
  }

  private boolean isPlausible(BigDecimal re, int nominal) {
    var ratio = ratio(re, nominal);

    return ratio.compareTo(MIN_RATIO) >= 0 && ratio.compareTo(MAX_RATIO) <= 0;
  }

  private BigDecimal distanceFromTypicalRatio(BigDecimal re, int nominal) {
    return ratio(re, nominal).subtract(TYPICAL_RATIO).abs();
  }

  private BigDecimal ratio(BigDecimal re, int nominal) {
    return re.divide(BigDecimal.valueOf(nominal), DecimalMath.MC);
  }
}
