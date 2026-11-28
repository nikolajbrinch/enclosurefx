package org.enclosurefx.ui;

import org.enclosurefx.math.Value;
import org.enclosurefx.math.Values;

public final class DecimalParser {

  public Value parse(String value) {
    return Values.decimal(value.trim().replace(',', '.'));
  }
}
