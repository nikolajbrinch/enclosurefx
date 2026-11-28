package org.enclosurefx.ui;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;
import org.enclosurefx.math.DecimalLiteral;
import org.enclosurefx.math.DecimalMath;
import org.enclosurefx.math.Rational;
import org.enclosurefx.math.Value;
import org.enclosurefx.math.function.BigDecimalEvaluator;
import org.enclosurefx.math.function.ValueSimplifier;
import org.enclosurefx.ui.units.DecimalInputParser;

public final class ValueFormatter {

  private final BigDecimalEvaluator evaluator = new BigDecimalEvaluator(DecimalMath.MC);

  private final ValueSimplifier simplifier = new ValueSimplifier();

  private final DecimalFormat decimalFormat = createDecimalFormat();

  private static DecimalFormat createDecimalFormat() {
    var format = (DecimalFormat) NumberFormat.getNumberInstance(Locale.getDefault());

    format.setGroupingUsed(false);
    format.setMinimumFractionDigits(0);
    format.setMaximumFractionDigits(DecimalMath.MC.getPrecision());
    format.setParseBigDecimal(true);

    return format;
  }

  public String formatValue(Value value) {
    return formatSimplifiedValue(simplifier.apply(value));
  }

  public BigDecimal parseValue(String value) {
    return DecimalInputParser.parse(value);
  }

  public String formatValue(BigDecimal value) {
    return decimalFormat.format(value);
  }


  public String formatNumericValue(Value value) {
    return decimalFormat.format(evaluator.apply(value));
  }

  public String formatNumericValue(Value value, int fractionDigits) {
    var format = (DecimalFormat) decimalFormat.clone();

    format.setMinimumFractionDigits(0);
    format.setMaximumFractionDigits(fractionDigits);

    return format.format(evaluator.apply(value));
  }

  private String formatSimplifiedValue(Value value) {
    if (value instanceof Rational(BigInteger numerator, BigInteger denominator)) {
      if (denominator.equals(BigInteger.ONE)) {
        return numerator.toString();
      }

      return numerator + "/" + denominator;
    }

    if (value instanceof DecimalLiteral(BigDecimal decimalValue)) {
      return decimalFormat.format(decimalValue.stripTrailingZeros());
    }

    return value.toString();
  }
}
