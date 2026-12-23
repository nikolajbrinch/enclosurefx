package org.enclosurefx.serialization.v1.port;

import org.enclosurefx.serialization.v1.math.ValueDocument;
import org.enclosurefx.serialization.v1.parameters.ParameterValueDocument;

public record PortDocument(
    PortGeometryDocument geometry,
    ParameterValueDocument<ValueDocument> length,
    PortInletTerminationDocument inlet,
    PortOutletTerminationDocument outlet,
    String endCorrectionBasis
) {
  /** Backward-compatible construction for existing Java callers. */
  public PortDocument(PortGeometryDocument geometry,
      ParameterValueDocument<ValueDocument> length,
      PortInletTerminationDocument inlet, PortOutletTerminationDocument outlet) {
    this(geometry, length, inlet, outlet, null);
  }
}

