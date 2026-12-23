package org.enclosurefx.driver.io.bundle.v1.driver;


import org.enclosurefx.domain.driver.DriverLimits;
import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.domain.quantity.Power;
import org.enclosurefx.driver.io.bundle.v1.math.ValueDocumentMapper;
import org.enclosurefx.driver.io.bundle.v1.parameters.ParameterValueDocumentMapper;

public final class DriverLimitsDocumentMapper {

  private final ParameterValueDocumentMapper parameterValueMapper;
  private final ValueDocumentMapper valueMapper;

  public DriverLimitsDocumentMapper(
      ParameterValueDocumentMapper parameterValueMapper,
      ValueDocumentMapper valueMapper
  ) {
    this.parameterValueMapper = parameterValueMapper;
    this.valueMapper = valueMapper;
  }

  public DriverLimitsDocument toDocument(
      DriverLimits limits
  ) {
    return new DriverLimitsDocument(
        parameterValueMapper.toDocument(
            limits.xmax(),
            length -> valueMapper.toDocument(
                length.metres()
            )
        ),
        parameterValueMapper.toDocument(
            limits.aesPower(),
            power -> valueMapper.toDocument(
                power.watts()
            )
        ),
        parameterValueMapper.toDocument(
            limits.programPower(),
            power -> valueMapper.toDocument(
                power.watts()
            )
        )
    );
  }

  public DriverLimits toDomain(
      DriverLimitsDocument document
  ) {
    return new DriverLimits(
        parameterValueMapper.toDomain(
            document.xmax(),
            value -> new Length(
                valueMapper.toDomain(value)
            )
        ),
        parameterValueMapper.toDomain(
            document.aesPower(),
            value -> new Power(
                valueMapper.toDomain(value)
            )
        ),
        parameterValueMapper.toDomain(
            document.programPower(),
            value -> new Power(
                valueMapper.toDomain(value)
            )
        )
    );
  }
}
