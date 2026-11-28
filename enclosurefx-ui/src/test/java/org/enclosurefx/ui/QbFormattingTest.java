package org.enclosurefx.ui;

import static org.enclosurefx.domain.parameter.Parameters.missing;
import static org.enclosurefx.domain.parameter.Parameters.supplied;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.enclosurefx.domain.enclosure.EnclosureLosses;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.math.Value;
import org.junit.jupiter.api.Test;

/** Regression for accidentally displaying the symbolic Value AST in Qb UI. */
final class QbFormattingTest {

  @Test
  void derivedEquivalentQbIsRenderedAsANumber() {
    var losses = new EnclosureLosses(
        supplied(QFactor.of("70")), supplied(QFactor.of("7")));
    var equivalent = losses.detailedEquivalentQb(missing()).orElseThrow();
    Value expression = equivalent.value();

    // The domain deliberately preserves the reciprocal-sum expression.
    // A presentation field must evaluate it, not display its record toString().
    String display = new ValueFormatter().formatNumericValue(expression);
    assertFalse(display.contains("Division["));
    assertFalse(display.contains("Rational["));
    BigDecimal numeric = new ValueFormatter().parseValue(display);
    assertTrue(numeric.subtract(new BigDecimal("70").divide(new BigDecimal("11"),
        java.math.MathContext.DECIMAL64)).abs()
        .compareTo(new BigDecimal("0.00000000000001")) < 0,
        "expected equivalent Qb = 70/11 but got " + display);
  }

  @Test
  void symbolicCombinedQbIsRenderedAsANumber() {
    Value expression = QFactor.of("7").value().reciprocal().reciprocal();
    String display = new ValueFormatter().formatNumericValue(expression);
    BigDecimal numeric = new ValueFormatter().parseValue(display);
    assertTrue(numeric.subtract(new BigDecimal("7")).abs()
        .compareTo(new BigDecimal("0.00000000000001")) < 0,
        "expected combined Qb approximately 7 but got " + display);
    assertFalse(display.contains("Division["));
  }
}
