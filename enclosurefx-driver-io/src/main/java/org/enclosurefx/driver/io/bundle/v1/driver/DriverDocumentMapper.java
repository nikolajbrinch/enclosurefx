package org.enclosurefx.driver.io.bundle.v1.driver;

import org.enclosurefx.domain.driver.Driver;
import org.enclosurefx.domain.driver.LoudspeakerDriver;
import org.enclosurefx.driver.io.bundle.v1.math.ValueDocumentMapper;
import org.enclosurefx.driver.io.bundle.v1.parameters.ParameterValueDocumentMapper;
import org.enclosurefx.driver.io.bundle.v1.quantity.LengthMapper;
import org.enclosurefx.driver.io.bundle.v1.quantity.NominalImpedanceMapper;

public final class DriverDocumentMapper {

  private final ParameterValueDocumentMapper parameterValueMapper;
  private final ValueDocumentMapper valueMapper;
  private final LengthMapper lengthMapper;
  private final NominalImpedanceMapper nominalImpedanceMapper;
  private final ThieleSmallParametersDocumentMapper parametersMapper;
  private final DriverLimitsDocumentMapper limitsMapper;
  private final DriverCharacteristicsDocumentMapper characteristicsMapper;

  public DriverDocumentMapper(
      ParameterValueDocumentMapper parameterValueMapper,
      ValueDocumentMapper valueMapper,
      LengthMapper lengthMapper,
      NominalImpedanceMapper nominalImpedanceMapper,
      ThieleSmallParametersDocumentMapper parametersMapper,
      DriverLimitsDocumentMapper limitsMapper,
      DriverCharacteristicsDocumentMapper characteristicsMapper
  ) {
    this.parameterValueMapper = parameterValueMapper;
    this.valueMapper = valueMapper;
    this.lengthMapper = lengthMapper;
    this.nominalImpedanceMapper = nominalImpedanceMapper;
    this.parametersMapper = parametersMapper;
    this.limitsMapper = limitsMapper;
    this.characteristicsMapper = characteristicsMapper;
  }

  public DriverDocument toDocument(
      Driver driver
  ) {
    return new DriverDocument(
        driver.manufacturer(),
        driver.model(),
        driver.active(),

        parameterValueMapper.toDocument(
            driver.nominalDiameter(),
            length -> valueMapper.toDocument(
                lengthMapper.map(length)
            )
        ),

        parameterValueMapper.toDocument(
            driver.nominalImpedance(),
            impedance -> valueMapper.toDocument(
                nominalImpedanceMapper.map(impedance)
            )
        ),

        parametersMapper.toDocument(
            driver.parameters()
        ),

        limitsMapper.toDocument(
            driver.limits()
        ),

        characteristicsMapper.toDocument(
            driver.characteristics()
        )
    );
  }

  public LoudspeakerDriver toDomain(
      DriverDocument document
  ) {
    return new LoudspeakerDriver(
        document.manufacturer(),
        document.model(),
        document.active(),

        parameterValueMapper.toDomain(
            document.nominalDiameter(),
            value -> lengthMapper.map(
                valueMapper.toDomain(value)
            )
        ),

        parameterValueMapper.toDomain(
            document.nominalImpedance(),
            value -> nominalImpedanceMapper.map(
                valueMapper.toDomain(value)
            )
        ),

        parametersMapper.toDomain(
            document.parameters()
        ),

        limitsMapper.toDomain(
            document.limits()
        ),

        characteristicsMapper.toDomain(
            document.characteristics()
        )
    );
  }
}
