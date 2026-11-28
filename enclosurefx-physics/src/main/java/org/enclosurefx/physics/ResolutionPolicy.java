package org.enclosurefx.physics;

import org.enclosurefx.domain.parameter.ParameterValue;

public sealed interface ResolutionPolicy permits MissingOnlyResolutionPolicy {

  boolean mayResolve(ParameterValue<?> current);
}
