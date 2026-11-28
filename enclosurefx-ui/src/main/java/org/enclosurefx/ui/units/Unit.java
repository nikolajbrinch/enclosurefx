package org.enclosurefx.ui.units;

import org.enclosurefx.math.Value;

/**
 * Converts between a displayed numeric value and a domain quantity.
 * Domain quantities retain their SI representation.
 *
 * @param <T> domain quantity type
 */
public interface Unit<T> {

  String symbol();

  T fromDisplay(Value value);

  Value toDisplay(T quantity);
}
