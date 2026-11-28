package org.enclosurefx.physics.calculations;

import org.enclosurefx.domain.filter.Filter;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.math.ComplexValue;

public interface FilterTransferFunctionCalculator<T, F extends Filter> {

  ComplexValue calculate(F filter, Frequency frequency);
}
