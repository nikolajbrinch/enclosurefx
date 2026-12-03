package org.enclosurefx.physics.calculations;

import static org.enclosurefx.test.math.TestMath.EVALUATOR;
import static org.enclosurefx.test.math.TestMath.assertValueCloseTo;

import java.math.BigDecimal;
import java.util.List;
import org.enclosurefx.domain.filter.ButterworthFilter;
import org.enclosurefx.domain.filter.FilterOrder;
import org.enclosurefx.domain.filter.FilterPass;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.Voltage;
import org.enclosurefx.math.function.ValueEvaluator;
import org.junit.jupiter.api.Test;

class DriverExcitationCalculatorTest {

  private static final String TOLERANCE = "1E-15";

  private final ValueEvaluator<BigDecimal> evaluator = EVALUATOR;

  private final FilterChainTransferFunctionCalculator<BigDecimal>
      filterChainCalculator =
      new FilterChainTransferFunctionCalculator<>(
          evaluator
      );

  private final DriverExcitationCalculator<BigDecimal> calculator =
      new DriverExcitationCalculator<>(
          filterChainCalculator,
          evaluator
      );

  @Test
  void emptyFilterChainLeavesVoltageUnchanged() {

    var result =
        calculator.calculate(
            Voltage.volts("2"),
            List.of(),
            Frequency.hertz("1000")
        );

    assertValueCloseTo(
        evaluator.toValue(
            evaluator.fromInt(2)
        ),
        result.real().volts(),
        TOLERANCE
    );

    assertValueCloseTo(
        evaluator.toValue(
            evaluator.fromInt(0)
        ),
        result.imaginary().volts(),
        TOLERANCE
    );
  }

  @Test
  void butterworthLowPassAtCutoffAppliesComplexTransferToVoltage() {

    var filter =
        new ButterworthFilter(
            FilterPass.LOW,
            FilterOrder.of(1),
            Frequency.hertz("1000"));

    var result =
        calculator.calculate(
            Voltage.volts("2"),
            List.of(filter),
            Frequency.hertz("1000")
        );

    /*
     * BW1 low-pass at cutoff:
     *
     * H = 0.5 - j0.5
     *
     * Therefore:
     *
     * 2 V * H = 1 - j1 V
     */
    assertValueCloseTo(
        evaluator.toValue(
            evaluator.one()
        ),
        result.real().volts(),
        TOLERANCE
    );

    assertValueCloseTo(
        evaluator.toValue(
            evaluator.negate(
                evaluator.one()
            )
        ),
        result.imaginary().volts(),
        TOLERANCE
    );
  }

  @Test
  void cascadedFiltersApplyCombinedComplexTransferToVoltage() {

    var filter =
        new ButterworthFilter(
            FilterPass.LOW,
            FilterOrder.of(1),
            Frequency.hertz("1000"));

    var result =
        calculator.calculate(
            Voltage.volts("2"),
            List.of(filter, filter),
            Frequency.hertz("1000")
        );

    /*
     * Each BW1 low-pass at cutoff:
     *
     * H = 0.5 - j0.5
     *
     * Cascaded:
     *
     * H^2 = -j0.5
     *
     * Therefore:
     *
     * 2 V * H^2 = -j1 V
     */
    assertValueCloseTo(
        evaluator.toValue(
            evaluator.fromInt(0)
        ),
        result.real().volts(),
        TOLERANCE
    );

    assertValueCloseTo(
        evaluator.toValue(
            evaluator.negate(
                evaluator.one()
            )
        ),
        result.imaginary().volts(),
        TOLERANCE
    );
  }
}
