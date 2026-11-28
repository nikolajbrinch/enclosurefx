package org.enclosurefx.ui.units;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Locale-independent numeric input: the final comma or dot is the decimal
 * separator; preceding commas and dots are ignored. Underscores are invalid.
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
