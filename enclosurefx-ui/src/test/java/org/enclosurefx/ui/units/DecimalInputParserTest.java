package org.enclosurefx.ui.units;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

final class DecimalInputParserTest {

  @Test
  void acceptsBothDecimalSeparatorsAndLeadingOrTrailingDecimalPoints() {
    assertNumber("12", "12");
    assertNumber("12,", "12");
    assertNumber("12.", "12");
    assertNumber(".012", "0.012");
    assertNumber(",25", "0.25");
    assertNumber("-0,25", "-0.25");
    assertNumber("+12.5", "12.5");
  }

  @Test
  void interpretsOnlyLastSeparatorAsDecimalPoint() {
    assertNumber("1,2,3", "12.3");
    assertNumber("1.2345,34", "12345.34");
    assertNumber("1,34.25", "134.25");
    assertNumber("1.234,56", "1234.56");
    assertNumber("1,234.56", "1234.56");
    assertNumber("1.000", "1");
    assertNumber("1,000", "1");
    assertNumber("1.000.25", "1000.25");
    assertNumber("1,000,25", "1000.25");
  }

  @Test
  void rejectsInvalidCharactersAndMissingDigits() {
    for (var value : new String[] {"", " ", ".", ",", "-", "+", "1_000", "1 000", "12a", "--1"}) {
      assertThrows(IllegalArgumentException.class, () -> DecimalInputParser.parse(value), value);
    }
  }

  private static void assertNumber(String input, String expected) {
    assertEquals(0, new BigDecimal(expected).compareTo(DecimalInputParser.parse(input)), input);
  }
}
