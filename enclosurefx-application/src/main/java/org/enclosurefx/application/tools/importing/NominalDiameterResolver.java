package org.enclosurefx.application.tools.importing;

import static org.enclosurefx.domain.parameter.Parameters.calculated;
import static org.enclosurefx.domain.parameter.Parameters.missing;
import static org.enclosurefx.domain.parameter.Parameters.supplied;

import java.math.BigDecimal;
import java.util.List;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.parameter.Parameters;
import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.math.Values;

public final class NominalDiameterResolver {

  private static final BigDecimal METRES_PER_INCH =
      new BigDecimal("0.0254");

  private static final List<SizeRange> OUTER_DIAMETER_RANGES =
      List.of(
          range("2", "0.040", "0.060"),
          range("3", "0.060", "0.085"),
          range("4", "0.085", "0.115"),
          range("5", "0.115", "0.140"),
          range("5.25", "0.140", "0.150"),
          range("6", "0.150", "0.165"),
          range("6.5", "0.165", "0.185"),
          range("8", "0.185", "0.225"),
          range("10", "0.235", "0.275"),
          range("12", "0.285", "0.325"),
          range("15", "0.360", "0.405"),
          range("18", "0.430", "0.475"),
          range("21", "0.500", "0.550")
      );

  private static final List<SizeRange> EFFECTIVE_DIAMETER_RANGES =
      List.of(
          range("2", "0.035", "0.050"),
          range("3", "0.050", "0.070"),
          range("4", "0.070", "0.090"),
          range("5", "0.090", "0.110"),
          range("5.25", "0.110", "0.120"),
          range("6", "0.120", "0.135"),
          range("6.5", "0.135", "0.155"),
          range("8", "0.155", "0.190"),
          range("10", "0.190", "0.225"),
          range("12", "0.225", "0.270"),
          range("15", "0.285", "0.340"),
          range("18", "0.350", "0.410"),
          range("21", "0.410", "0.470")
      );

  private static SizeRange range(String nominalInches, String minimumMetres, String maximumMetres) {
    return new SizeRange(new BigDecimal(nominalInches), new BigDecimal(minimumMetres), new BigDecimal(maximumMetres));
  }

  public ParameterValue<Length> resolve(DriverRow row) {
    var nominalDiameter = row.nominalDiameterMetres();

    if (hasValue(nominalDiameter)) {
      return supplied(new Length(Values.decimal(nominalDiameter)));
    }

    var outerDiameter =
        row.outerDiameterMetres();

    if (hasValue(outerDiameter)) {
      var inferred = infer(outerDiameter, OUTER_DIAMETER_RANGES);

      if (inferred.hasValue()) {
        return inferred;
      }
    }

    var effectiveDiameter = row.effectiveDiameterMetres();

    if (hasValue(effectiveDiameter)) {
      return infer(effectiveDiameter, EFFECTIVE_DIAMETER_RANGES);
    }

    return missing();
  }

  private ParameterValue<Length> infer(String diameterMetres, List<SizeRange> ranges) {
    var diameter = new BigDecimal(diameterMetres);

    return ranges.stream().filter(range -> range.contains(diameter))
        .findFirst()
        .<ParameterValue<Length>>map(range -> calculated(new Length(Values.decimal(range.nominalInches().multiply(METRES_PER_INCH)))))
        .orElseGet(Parameters::missing);
  }

  private boolean hasValue(String value) {
    return value != null && !value.isBlank() && new BigDecimal(value).signum() > 0;
  }

  private record SizeRange(
      BigDecimal nominalInches,
      BigDecimal minimumMetres,
      BigDecimal maximumMetres) {

    boolean contains(BigDecimal diameter) {
      return diameter.compareTo(minimumMetres) >= 0
          && diameter.compareTo(maximumMetres) <= 0;
    }
  }
}
