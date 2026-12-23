package org.enclosurefx.serialization.v1.port;

import org.enclosurefx.domain.port.Port;
import org.enclosurefx.domain.port.PortInletTermination;
import org.enclosurefx.domain.port.PortOutletTermination;
import org.enclosurefx.domain.port.EndCorrectionCoefficient;
import org.enclosurefx.domain.port.FlaredTermination;
import org.enclosurefx.domain.port.FlushTermination;
import org.enclosurefx.domain.port.FreeTermination;
import org.enclosurefx.domain.port.WallAdjacentTermination;
import org.enclosurefx.domain.port.UserDefinedTermination;
import org.enclosurefx.math.Values;
import org.enclosurefx.serialization.v1.math.ValueDocumentMapper;
import org.enclosurefx.serialization.v1.parameters.ParameterValueDocumentMapper;
import org.enclosurefx.serialization.v1.quantity.LengthMapper;

public class PortDocumentMapper {

  private static final String DIAMETER_BASIS = "DIAMETER";

  private final ValueDocumentMapper valueDocumentMapper;
  private final LengthMapper lengthMapper;
  private final PortGeometryDocumentMapper portGeometryDocumentMapper;
  private final ParameterValueDocumentMapper parameterValueDocumentMapper;
  private final PortTerminationDocumentMapper portTerminationDocumentMapper;

  public PortDocumentMapper(
      ValueDocumentMapper valueDocumentMapper,
      ParameterValueDocumentMapper parameterValueDocumentMapper,
      LengthMapper lengthMapper,
      PortGeometryDocumentMapper portGeometryDocumentMapper,
      PortTerminationDocumentMapper portTerminationDocumentMapper
  ) {
    this.valueDocumentMapper = valueDocumentMapper;
    this.lengthMapper = lengthMapper;
    this.portGeometryDocumentMapper = portGeometryDocumentMapper;
    this.parameterValueDocumentMapper = parameterValueDocumentMapper;
    this.portTerminationDocumentMapper = portTerminationDocumentMapper;
  }

  public PortDocument toDocument(Port port) {
    return new PortDocument(
        portGeometryDocumentMapper.toDocument(port.geometry()),
        parameterValueDocumentMapper.toDocument(
            port.length(),
            length -> valueDocumentMapper.toDocument(lengthMapper.map(length))
        ),
        (PortInletTerminationDocument) portTerminationDocumentMapper.toDocument(port.inlet()),
        (PortOutletTerminationDocument) portTerminationDocumentMapper.toDocument(port.outlet()),
        DIAMETER_BASIS
    );
  }

  public Port toDomain(PortDocument port) {
    var basis = port.endCorrectionBasis();
    if (basis != null && !DIAMETER_BASIS.equals(basis)) {
      throw new IllegalArgumentException("Unknown port end-correction basis: " + basis);
    }

    PortInletTermination inlet = portTerminationDocumentMapper.toDomain(port.inlet());
    PortOutletTermination outlet = portTerminationDocumentMapper.toDomain(port.outlet());
    if (basis == null) {
      // Legacy workspaces used k * sqrt(area). The corrected model uses
      // k * diameter, and diameter = 2 * sqrt(area / pi), so the
      // equivalent coefficient is k * sqrt(pi) / 2.
      // Predefined FREE/FLUSH terminations have no stored coefficient:
      // retain their type and apply the physically correct constants.
      inlet = migrateLegacyInlet(inlet);
      outlet = migrateLegacyOutlet(outlet);
    }

    return new Port(
        portGeometryDocumentMapper.toDomain(port.geometry()),
        parameterValueDocumentMapper.toDomain(
            port.length(),
            length -> lengthMapper.map(valueDocumentMapper.toDomain(length))
        ),
        inlet,
        outlet
    );
  }

  private static EndCorrectionCoefficient convertLegacy(EndCorrectionCoefficient coefficient) {
    return EndCorrectionCoefficient.of(coefficient.value()
        .multiply(Values.PI.sqrt().divide(Values.TWO)));
  }

  private static PortInletTermination migrateLegacyInlet(PortInletTermination inlet) {
    return switch (inlet) {
      case UserDefinedTermination custom ->
          new UserDefinedTermination(convertLegacy(custom.endCorrectionCoefficient()));
      case FlaredTermination flared ->
          new FlaredTermination(flared.flareRadius(), convertLegacy(flared.endCorrectionCoefficient()));
      case WallAdjacentTermination wall ->
          new WallAdjacentTermination(wall.wallCount(), convertLegacy(wall.endCorrectionCoefficient()));
      case FreeTermination free -> free;
      case FlushTermination flush -> flush;
    };
  }

  private static PortOutletTermination migrateLegacyOutlet(PortOutletTermination outlet) {
    return switch (outlet) {
      case UserDefinedTermination custom ->
          new UserDefinedTermination(convertLegacy(custom.endCorrectionCoefficient()));
      case FlaredTermination flared ->
          new FlaredTermination(flared.flareRadius(), convertLegacy(flared.endCorrectionCoefficient()));
      case FreeTermination free -> free;
      case FlushTermination flush -> flush;
    };
  }
}
