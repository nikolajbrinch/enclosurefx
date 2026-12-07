package org.enclosurefx.ui.units;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Parses decimal numbers independently of the user's locale.
 *
 * <p>Both '.' and ',' are accepted as decimal separators. The rightmost
 * separator is always the decimal separator; any earlier commas or dots
 * are ignored, without validating grouping.
 *
 * <p>Examples:
 * <ul>
 *   <li>{@code 1.5} and {@code 1,5} both represent 1.5</li>
 *   <li>{@code 1.000,25} and {@code 1,000.25} both represent 1000.25</li>
 *   <li>{@code 1.000.25} and {@code 1,000,25} also represent 1000.25</li>
 *   <li>{@code 1.000} and {@code 1,000} both represent 1</li>
 * </ul>
 *
 * <p>This permissive interpretation is intentional. In particular, a
 * single separator is always a decimal separator, never a thousands
 * separator. Underscores and other non-numeric characters are rejected.
 */
public final class DecimalInputParser {

  private static final Pattern NORMALIZED_NUMBER =
      Pattern.compile("[+-]?(?:[0-9]+(?:\\.[0-9]*)?|\\.[0-9]+)");

  private DecimalInputParser() {
  }

  public static BigDecimal parse(String text) {
    var input = Objects.requireNonNull(text, "text").trim();
    var decimalIndex = Math.max(input.lastIndexOf('.'), input.lastIndexOf(','));
    var normalized = new StringBuilder(input.length());

    for (int i = 0; i < input.length(); i++) {
      var character = input.charAt(i);
      if (character == '.' || character == ',') {
        if (i == decimalIndex) {
          normalized.append('.');
        }
      } else {
        normalized.append(character);
      }
    }

    var number = normalized.toString();
    if (!NORMALIZED_NUMBER.matcher(number).matches()) {
      throw new IllegalArgumentException("Invalid numeric input: " + text);
    }

    return new BigDecimal(number);
  }
}
