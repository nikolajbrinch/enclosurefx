package org.enclosurefx.serialization.v1.port;

import org.enclosurefx.domain.port.EndCorrectionCoefficient;
import org.enclosurefx.domain.port.FlaredTermination;
import org.enclosurefx.domain.port.FlushTermination;
import org.enclosurefx.domain.port.FreeTermination;
import org.enclosurefx.domain.port.PortInletTermination;
import org.enclosurefx.domain.port.PortOutletTermination;
import org.enclosurefx.domain.port.PortTermination;
import org.enclosurefx.domain.port.UserDefinedTermination;
import org.enclosurefx.domain.port.WallAdjacentTermination;
import org.enclosurefx.serialization.v1.math.ValueDocument;
import org.enclosurefx.serialization.v1.math.ValueDocumentMapper;
import org.enclosurefx.serialization.v1.parameters.ParameterValueDocumentMapper;
import org.enclosurefx.serialization.v1.quantity.LengthMapper;

public final class PortTerminationDocumentMapper {

  private final ValueDocumentMapper valueDocumentMapper;
  private final ParameterValueDocumentMapper parameterValueDocumentMapper;
  private final EndCorrectionCoefficientMapper endCorrectionCoefficientMapper;
  private final LengthMapper lengthMapper;

  public PortTerminationDocumentMapper(LengthMapper lengthMapper,
      ValueDocumentMapper valueDocumentMapper,
      ParameterValueDocumentMapper parameterValueDocumentMapper,
      EndCorrectionCoefficientMapper endCorrectionCoefficientMapper) {
    this.lengthMapper = lengthMapper;
    this.valueDocumentMapper = valueDocumentMapper;
    this.parameterValueDocumentMapper = parameterValueDocumentMapper;
    this.endCorrectionCoefficientMapper = endCorrectionCoefficientMapper;
  }

  public PortTerminationDocument toDocument(PortTermination termination) {
    return switch (termination) {
      case FlaredTermination flared -> new FlaredTerminationDocument(
          parameterValueDocumentMapper.toDocument(
              flared.flareRadius(),
              flareRadius -> valueDocumentMapper.toDocument(lengthMapper.map(flareRadius))
          ),
          endCorrectionCoefficientDocument(flared)
      );
      case FlushTermination flush -> new FlushTerminationDocument();
      case FreeTermination free -> new FreeTerminationDocument();
      case WallAdjacentTermination wall -> new WallAdjacentTerminationDocument(wall.wallCount(), endCorrectionCoefficientDocument(wall));
      case UserDefinedTermination userDefined -> new UserDefinedTerminationDocument(endCorrectionCoefficientDocument(userDefined));
    };
  }

  public PortInletTermination toDomain(PortInletTerminationDocument document) {
    return switch (document) {
      case FlaredTerminationDocument flared -> createdFlaredTermination(flared);
      case FlushTerminationDocument ignored -> new FlushTermination();
      case FreeTerminationDocument ignored -> new FreeTermination();
      case WallAdjacentTerminationDocument wall -> new WallAdjacentTermination(
          wall.wallCount(),
          EndCorrectionCoefficient.of(valueDocumentMapper.toDomain(wall.endCorrectionCoefficient()))
      );
      case UserDefinedTerminationDocument userDefined -> new UserDefinedTermination(
          EndCorrectionCoefficient.of(valueDocumentMapper.toDomain(userDefined.endCorrectionCoefficient()))
      );
    };
  }

  public PortOutletTermination toDomain(PortOutletTerminationDocument document) {
    return switch (document) {
      case FlaredTerminationDocument flared -> createdFlaredTermination(flared);
      case FlushTerminationDocument ignored -> new FlushTermination();
      case FreeTerminationDocument ignored -> new FreeTermination();
      case UserDefinedTerminationDocument userDefined -> new UserDefinedTermination(
          EndCorrectionCoefficient.of(valueDocumentMapper.toDomain(userDefined.endCorrectionCoefficient()))
      );
    };
  }

  private FlaredTermination createdFlaredTermination(FlaredTerminationDocument flared) {
    return new FlaredTermination(
        parameterValueDocumentMapper.toDomain(
            flared.flareRadius(),
            valueDocument -> lengthMapper.map(valueDocumentMapper.toDomain(valueDocument))
        ),
        EndCorrectionCoefficient.of(valueDocumentMapper.toDomain(flared.endCorrectionCoefficient()))
    );
  }

  private ValueDocument endCorrectionCoefficientDocument(PortTermination portTermination) {
    return valueDocumentMapper.toDocument(endCorrectionCoefficientMapper.map(portTermination.endCorrectionCoefficient()));
  }

}
