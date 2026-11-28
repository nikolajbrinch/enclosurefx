package org.enclosurefx.physics.vented.calculations;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import org.enclosurefx.physics.FrequencySweep;

import org.enclosurefx.domain.filter.Filter;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.calculations.FilterChainTransferFunctionCalculator;
import org.enclosurefx.physics.math.ComplexMath;
import org.enclosurefx.physics.vented.EffectiveVentedEnclosureValues;
import org.enclosurefx.physics.vented.VentedTransferFunctionPoint;
import org.enclosurefx.physics.vented.VentedTransferFunctionResponse;

public final class VentedSystemTransferFunctionCalculator<T> {

  private final BiFunction<EffectiveVentedEnclosureValues<T>, FrequencySweep, VentedTransferFunctionResponse> enclosureTransferCalculator;
  private final FilterChainTransferFunctionCalculator<T> filterChainCalculator;
  private final ComplexMath<T> complexMath;

  public VentedSystemTransferFunctionCalculator(VentedTransferFunctionCalculator<T> enclosureTransferCalculator,
      FilterChainTransferFunctionCalculator<T> filterChainCalculator, ValueEvaluator<T> evaluator) {

    this.enclosureTransferCalculator = enclosureTransferCalculator::calculate;
    this.filterChainCalculator = filterChainCalculator;
    this.complexMath = new ComplexMath<>(evaluator);
  }

  public VentedSystemTransferFunctionCalculator(VentedPhysicalTransferFunctionCalculator<T> enclosureTransferCalculator,
      FilterChainTransferFunctionCalculator<T> filterChainCalculator, ValueEvaluator<T> evaluator) {
    this.enclosureTransferCalculator = enclosureTransferCalculator::calculate;
    this.filterChainCalculator = filterChainCalculator;
    this.complexMath = new ComplexMath<>(evaluator);
  }

  public VentedTransferFunctionResponse calculate(EffectiveVentedEnclosureValues<T> values, List<Filter> filters, FrequencySweep sweep) {
    var enclosureTransfer = enclosureTransferCalculator.apply(values, sweep);
    var points = new ArrayList<VentedTransferFunctionPoint>(enclosureTransfer.points().size());

    for (var point : enclosureTransfer.points()) {
      var filterTransfer = filterChainCalculator.calculate(filters, point.frequency());
      var systemTransfer = complexMath.multiply(complexMath.fromValue(point.value()), complexMath.fromValue(filterTransfer));

      points.add(new VentedTransferFunctionPoint(point.frequency(), complexMath.toValue(systemTransfer)));
    }

    return new VentedTransferFunctionResponse(points);
  }
}
