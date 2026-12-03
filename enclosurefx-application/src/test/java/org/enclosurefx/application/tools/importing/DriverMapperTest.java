package org.enclosurefx.application.tools.importing;

import org.enclosurefx.persistence.identity.ManufacturerNormalizer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import org.enclosurefx.domain.driver.Driver;
import org.enclosurefx.domain.driver.LoudspeakerDriver;
import org.enclosurefx.test.math.TestMath;
import org.junit.jupiter.api.Test;

class DriverMapperTest {

  private final DriverMapper mapper =
      new DriverMapper(
          new ManufacturerNormalizer(),
          new NominalDiameterResolver(),
          new NominalImpedanceResolver(),
          new DriverLimitsResolver()
      );

  @Test
  void maps10NW650ToLoudspeakerDriver() {
    var row =
        new DriverRow(
            "Eighteen Sound",
            null,
            "10NW650",
            "W",
            "Active",

            null,
            "0.254",
            null,
            null,
            null,

            "5",
            "51",
            "8",
            "0.29",
            "0.28",
            "1.375",
            "0.034",
            "0.0002838",
            "0.048",
            "0.0346",
            "13.706",
            "300",
            "0.007",
            "0.0007"
        );

    Driver driver =
        mapper.toDomain(row);

    assertInstanceOf(
        LoudspeakerDriver.class,
        driver
    );

    assertEquals(
        "Eighteen Sound",
        driver.manufacturer()
    );

    assertEquals(
        "10NW650",
        driver.model()
    );

    assertEquals(
        true,
        driver.active()
    );

    TestMath.assertBigDecimalCloseTo(
        "0.254",
        TestMath.evaluate(
            driver.nominalDiameter()
                .optional()
                .orElseThrow()
                .metres()
        ),
        "0.0000001"
    );

    TestMath.assertBigDecimalCloseTo(
        "8",
        TestMath.evaluate(
            driver.nominalImpedance()
                .optional()
                .orElseThrow()
                .ohms()
        ),
        "0.0000001"
    );

    var parameters =
        driver.parameters();

    TestMath.assertBigDecimalCloseTo(
        "51",
        TestMath.evaluate(
            parameters.fs()
                .optional()
                .orElseThrow()
                .hertz()
        ),
        "0.0000001"
    );

    TestMath.assertBigDecimalCloseTo(
        "0.29",
        TestMath.evaluate(
            parameters.qes()
                .optional()
                .orElseThrow()
                .value()
        ),
        "0.0000001"
    );

    TestMath.assertBigDecimalCloseTo(
        "0.28",
        TestMath.evaluate(
            parameters.qts()
                .optional()
                .orElseThrow()
                .value()
        ),
        "0.0000001"
    );

    TestMath.assertBigDecimalCloseTo(
        "48",
        TestMath.evaluate(
            parameters.vas()
                .optional()
                .orElseThrow()
                .litres()
        ),
        "0.0000001"
    );

    TestMath.assertBigDecimalCloseTo(
        "5",
        TestMath.evaluate(
            parameters.re()
                .optional()
                .orElseThrow()
                .ohms()
        ),
        "0.0000001"
    );

    TestMath.assertBigDecimalCloseTo(
        "0.0007",
        TestMath.evaluate(
            parameters.le()
                .optional()
                .orElseThrow()
                .henries()
        ),
        "0.0000001"
    );

    TestMath.assertBigDecimalCloseTo(
        "0.034",
        TestMath.evaluate(
            parameters.mms()
                .optional()
                .orElseThrow()
                .kilograms()
        ),
        "0.0000001"
    );

    TestMath.assertBigDecimalCloseTo(
        "0.0002838",
        TestMath.evaluate(
            parameters.cms()
                .optional()
                .orElseThrow()
                .metresPerNewton()
        ),
        "0.0000001"
    );

    TestMath.assertBigDecimalCloseTo(
        "13.706",
        TestMath.evaluate(
            parameters.bl()
                .optional()
                .orElseThrow()
                .teslaMetres()
        ),
        "0.0000001"
    );

    TestMath.assertBigDecimalCloseTo(
        "1.375",
        TestMath.evaluate(
            parameters.rms()
                .optional()
                .orElseThrow()
                .newtonSecondsPerMetre()
        ),
        "0.0000001"
    );

    TestMath.assertBigDecimalCloseTo(
        "7",
        TestMath.evaluate(
            driver.limits()
                .xmax()
                .optional()
                .orElseThrow()
                .millimetres()
        ),
        "0.0000001"
    );

    TestMath.assertBigDecimalCloseTo(
        "300",
        TestMath.evaluate(
            driver.limits()
                .aesPower()
                .optional()
                .orElseThrow()
                .watts()
        ),
        "0.0000001"
    );
  }
}
