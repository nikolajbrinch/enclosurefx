package org.enclosurefx.physics;

import org.enclosurefx.domain.parameter.MissingValue;
import org.enclosurefx.domain.parameter.ParameterValue;

public final class MissingOnlyResolutionPolicy implements ResolutionPolicy {

  @Override
  public boolean mayResolve(ParameterValue<?> current) {
    return current instanceof MissingValue<?>;
  }
}
