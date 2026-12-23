package org.enclosurefx.driver.io.bundle.v1.driver;

import org.enclosurefx.domain.driver.ThieleSmallParameters;
import org.enclosurefx.domain.quantity.Area;
import org.enclosurefx.domain.quantity.Compliance;
import org.enclosurefx.domain.quantity.ForceFactor;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.Inductance;
import org.enclosurefx.domain.quantity.Mass;
import org.enclosurefx.domain.quantity.MechanicalResistance;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Resistance;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.driver.io.bundle.v1.math.ValueDocumentMapper;
import org.enclosurefx.driver.io.bundle.v1.parameters.ParameterValueDocumentMapper;

public final class ThieleSmallParametersDocumentMapper {

  private final ParameterValueDocumentMapper parameterValueMapper;
  private final ValueDocumentMapper valueMapper;

  public ThieleSmallParametersDocumentMapper(
      ParameterValueDocumentMapper parameterValueMapper,
      ValueDocumentMapper valueMapper
  ) {
    this.parameterValueMapper = parameterValueMapper;
    this.valueMapper = valueMapper;
  }

  public ThieleSmallParametersDocument toDocument(
      ThieleSmallParameters parameters
  ) {
    return new ThieleSmallParametersDocument(
        parameterValueMapper.toDocument(
            parameters.fs(),
            value -> valueMapper.toDocument(value.hertz())
        ),
        parameterValueMapper.toDocument(
            parameters.qes(),
            value -> valueMapper.toDocument(value.value())
        ),
        parameterValueMapper.toDocument(
            parameters.qms(),
            value -> valueMapper.toDocument(value.value())
        ),
        parameterValueMapper.toDocument(
            parameters.qts(),
            value -> valueMapper.toDocument(value.value())
        ),
        parameterValueMapper.toDocument(
            parameters.vas(),
            value -> valueMapper.toDocument(value.cubicMetres())
        ),
        parameterValueMapper.toDocument(
            parameters.re(),
            value -> valueMapper.toDocument(value.ohms())
        ),
        parameterValueMapper.toDocument(
            parameters.le(),
            value -> valueMapper.toDocument(value.henries())
        ),
        parameterValueMapper.toDocument(
            parameters.sd(),
            value -> valueMapper.toDocument(value.squareMetres())
        ),
        parameterValueMapper.toDocument(
            parameters.mms(),
            value -> valueMapper.toDocument(value.kilograms())
        ),
        parameterValueMapper.toDocument(
            parameters.cms(),
            value -> valueMapper.toDocument(value.metresPerNewton())
        ),
        parameterValueMapper.toDocument(
            parameters.bl(),
            value -> valueMapper.toDocument(value.teslaMetres())
        ),
        parameterValueMapper.toDocument(
            parameters.rms(),
            value -> valueMapper.toDocument(value.newtonSecondsPerMetre())
        )
    );
  }

  public ThieleSmallParameters toDomain(
      ThieleSmallParametersDocument document
  ) {
    return new ThieleSmallParameters(
        parameterValueMapper.toDomain(
            document.fs(),
            value -> new Frequency(valueMapper.toDomain(value))
        ),
        parameterValueMapper.toDomain(
            document.qes(),
            value -> new QFactor(valueMapper.toDomain(value))
        ),
        parameterValueMapper.toDomain(
            document.qms(),
            value -> new QFactor(valueMapper.toDomain(value))
        ),
        parameterValueMapper.toDomain(
            document.qts(),
            value -> new QFactor(valueMapper.toDomain(value))
        ),
        parameterValueMapper.toDomain(
            document.vas(),
            value -> new Volume(valueMapper.toDomain(value))
        ),
        parameterValueMapper.toDomain(
            document.re(),
            value -> new Resistance(valueMapper.toDomain(value))
        ),
        parameterValueMapper.toDomain(
            document.le(),
            value -> new Inductance(valueMapper.toDomain(value))
        ),
        parameterValueMapper.toDomain(
            document.sd(),
            value -> new Area(valueMapper.toDomain(value))
        ),
        parameterValueMapper.toDomain(
            document.mms(),
            value -> new Mass(valueMapper.toDomain(value))
        ),
        parameterValueMapper.toDomain(
            document.cms(),
            value -> new Compliance(valueMapper.toDomain(value))
        ),
        parameterValueMapper.toDomain(
            document.bl(),
            value -> new ForceFactor(valueMapper.toDomain(value))
        ),
        parameterValueMapper.toDomain(
            document.rms(),
            value -> new MechanicalResistance(valueMapper.toDomain(value))
        )
    );
  }
}
