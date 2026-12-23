package org.enclosurefx.driver.io.bundle.v1.driver;

import static org.enclosurefx.domain.parameter.Parameters.missing;

import org.enclosurefx.domain.driver.DriverCharacteristics;
import org.enclosurefx.domain.quantity.Decibel;
import org.enclosurefx.domain.quantity.Efficiency;
import org.enclosurefx.driver.io.bundle.v1.math.ValueDocumentMapper;
import org.enclosurefx.driver.io.bundle.v1.parameters.ParameterValueDocumentMapper;

public class DriverCharacteristicsDocumentMapper {

  private final ValueDocumentMapper valueMapper;
  private final ParameterValueDocumentMapper parameterValueMapper;

  public DriverCharacteristicsDocumentMapper(ValueDocumentMapper valueMapper, ParameterValueDocumentMapper parameterValueMapper) {
    this.valueMapper = valueMapper;
    this.parameterValueMapper = parameterValueMapper;
  }


  public DriverCharacteristicsDocument toDocument(DriverCharacteristics characteristics) {
    return new DriverCharacteristicsDocument(
        parameterValueMapper.toDocument(characteristics.referenceEfficiency(), efficiency -> valueMapper.toDocument(efficiency.ratio())),
        parameterValueMapper.toDocument(characteristics.sensitivity(), sensivity -> valueMapper.toDocument(sensivity.decibels())),
        parameterValueMapper.toDocument(characteristics.voltageSensitivity(),
            voltageSensitivity -> valueMapper.toDocument(voltageSensitivity.decibels())));
  }

  public DriverCharacteristics toDomain(DriverCharacteristicsDocument document) {
    if (document == null) {
      return new DriverCharacteristics(missing(), missing(), missing());
    }

    return new DriverCharacteristics(
        parameterValueMapper.toDomain(document.referenceEfficiency(), value -> new Efficiency(valueMapper.toDomain(value))),
        parameterValueMapper.toDomain(document.sensitivity(), value -> new Decibel(valueMapper.toDomain(value))),
        parameterValueMapper.toDomain(document.voltageSensitivity(), value -> new Decibel(valueMapper.toDomain(value))));
  }
}
