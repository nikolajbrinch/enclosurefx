package org.enclosurefx.physics;

import static org.enclosurefx.test.math.TestMath.EVALUATOR;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.enclosurefx.domain.parameter.CalculatedValue;
import org.enclosurefx.domain.parameter.SuppliedValue;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.math.Value;
import org.enclosurefx.physics.calculations.ThieleSmallResolver;
import org.enclosurefx.test.domain.TestDrivers;
import org.junit.jupiter.api.Test;

class ThieleSmallParametersTest {

  private final ThieleSmallResolver resolver =
      new ThieleSmallResolver();

  private static BigDecimal evaluate(
      Value value
  ) {
    return EVALUATOR.apply(value);
  }

  private static void assertBigDecimalCloseTo(
      String expected,
      BigDecimal actual,
      String tolerance
  ) {
    var difference = actual
        .subtract(new BigDecimal(expected))
        .abs();

    assertTrue(
        difference.compareTo(
            new BigDecimal(tolerance)
        ) <= 0,
        () -> "Expected "
            + expected
            + " ± "
            + tolerance
            + ", but was "
            + actual
    );
  }

  @Test
  void calculatesQtsWhenMissing() {
    var source = TestDrivers.eighteenSound10NW650Minimal()
        .parameters();

    var effective = resolver.apply(source);

    assertInstanceOf(
        CalculatedValue.class,
        effective.qts()
    );

    var qts = effective.qts()
        .optional()
        .orElseThrow();

    assertBigDecimalCloseTo(
        "0.27985524728588661037",
        evaluate(qts.value()),
        "0.00000000000000000001"
    );
  }

  @Test
  void usesSuppliedQtsWhenPresent() {
    var source = TestDrivers.eighteenSound10NW650Supplied()
        .parameters();

    var effective = resolver.apply(source);

    assertInstanceOf(
        SuppliedValue.class,
        effective.qts()
    );

    assertEquals(
        QFactor.of("0.28"),
        effective.qts()
            .optional()
            .orElseThrow()
    );
  }

  @Test
  void calculatesCmsWhenMissing() {
    var source = TestDrivers.eighteenSound10NW650Minimal()
        .parameters();

    var effective = resolver.apply(source);

    assertInstanceOf(
        CalculatedValue.class,
        effective.cms()
    );

    var cms = effective.cms()
        .optional()
        .orElseThrow();

    assertBigDecimalCloseTo(
        "0.00028643164292675264",
        evaluate(cms.metresPerNewton()),
        "0.00000000000000000001"
    );
  }

  @Test
  void calculatesRmsWhenMissing() {
    var source = TestDrivers.eighteenSound10NW650Minimal()
        .parameters();

    var effective = resolver.apply(source);

    assertInstanceOf(
        CalculatedValue.class,
        effective.rms()
    );

    var rms = effective.rms()
        .optional()
        .orElseThrow();

    assertBigDecimalCloseTo(
        "1.3618804153311753689",
        evaluate(rms.newtonSecondsPerMetre()),
        "0.0000000000000000001"
    );
  }

  @Test
  void calculatesBlWhenMissing() {
    var source = TestDrivers.eighteenSound10NW650Minimal()
        .parameters();

    var effective = resolver.apply(source);

    assertInstanceOf(
        CalculatedValue.class,
        effective.bl()
    );

    var bl = effective.bl()
        .optional()
        .orElseThrow();

    assertBigDecimalCloseTo(
        "13.705676726394723407",
        evaluate(bl.teslaMetres()),
        "0.000000000000000001"
    );
  }
}
