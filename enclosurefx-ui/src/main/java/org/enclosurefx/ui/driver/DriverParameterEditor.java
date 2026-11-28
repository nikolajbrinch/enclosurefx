package org.enclosurefx.ui.driver;

import java.util.Objects;
import java.util.function.UnaryOperator;
import org.enclosurefx.domain.driver.ThieleSmallParameters;
import org.enclosurefx.domain.parameter.CalculatedValue;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.parameter.Parameters;
import org.enclosurefx.physics.calculations.ThieleSmallResolver;

public final class DriverParameterEditor {

  private final ThieleSmallResolver resolver = new ThieleSmallResolver();

  private ThieleSmallParameters parameters;

  public DriverParameterEditor(ThieleSmallParameters parameters) {
    this.parameters = resolve(Objects.requireNonNull(parameters));
  }

  public ThieleSmallParameters parameters() {
    return parameters;
  }

  public void update(UnaryOperator<ThieleSmallParameters> change) {
    parameters = resolve(
        Objects.requireNonNull(change.apply(parameters))
    );
  }

  private ThieleSmallParameters resolve(ThieleSmallParameters source) {
    return resolver.apply(clearCalculated(source));
  }

  private ThieleSmallParameters clearCalculated(ThieleSmallParameters source) {
    return new ThieleSmallParameters(
        clear(source.fs()),
        clear(source.qes()),
        clear(source.qms()),
        clear(source.qts()),
        clear(source.vas()),
        clear(source.re()),
        clear(source.le()),
        clear(source.sd()),
        clear(source.mms()),
        clear(source.cms()),
        clear(source.bl()),
        clear(source.rms())
    );
  }

  private <T> ParameterValue<T> clear(ParameterValue<T> parameter) {
    return parameter instanceof CalculatedValue<?>
        ? Parameters.missing()
        : parameter;
  }
}
