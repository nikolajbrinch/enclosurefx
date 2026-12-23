package org.enclosurefx.driver.io.bundle.v1.driver;

import org.enclosurefx.driver.io.bundle.v1.math.ValueDocumentMapper;
import org.enclosurefx.driver.io.bundle.v1.parameters.ParameterValueDocumentMapper;
import org.enclosurefx.driver.io.bundle.v1.quantity.LengthMapper;
import org.enclosurefx.driver.io.bundle.v1.quantity.NominalImpedanceMapper;

public final class DriverDocumentMapperFactory {

  private DriverDocumentMapperFactory() {
  }

  public static DriverDocumentMapper create() {

    /*
     * Math / parameter values
     */
    var valueDocumentMapper =
        new ValueDocumentMapper();

    var parameterValueDocumentMapper =
        new ParameterValueDocumentMapper();

    /*
     * Driver
     */
    var driverLimitsDocumentMapper =
        new DriverLimitsDocumentMapper(
            parameterValueDocumentMapper,
            valueDocumentMapper
        );

    var thieleSmallParametersDocumentMapper =
        new ThieleSmallParametersDocumentMapper(
            parameterValueDocumentMapper,
            valueDocumentMapper
        );

    var driverCharacteristicsDocumentMapper =
        new DriverCharacteristicsDocumentMapper(
            valueDocumentMapper,
            parameterValueDocumentMapper
        );

    var lengthMapper =
        new LengthMapper() {
        };

    var nominalImpedanceMapper =
        new NominalImpedanceMapper() {
        };

    return
        new DriverDocumentMapper(
            parameterValueDocumentMapper,
            valueDocumentMapper,
            lengthMapper,
            nominalImpedanceMapper,
            thieleSmallParametersDocumentMapper,
            driverLimitsDocumentMapper,
            driverCharacteristicsDocumentMapper
        );

  }
}
