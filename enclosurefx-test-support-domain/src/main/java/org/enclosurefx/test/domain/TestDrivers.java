package org.enclosurefx.test.domain;

import org.enclosurefx.domain.driver.Driver;
import org.enclosurefx.domain.driver.DriverCharacteristics;
import org.enclosurefx.domain.driver.DriverLimits;
import org.enclosurefx.domain.driver.LoudspeakerDriver;
import org.enclosurefx.domain.driver.ThieleSmallParameters;
import org.enclosurefx.domain.parameter.MissingValue;
import org.enclosurefx.domain.parameter.SuppliedValue;
import org.enclosurefx.domain.quantity.Area;
import org.enclosurefx.domain.quantity.Decibel;
import org.enclosurefx.domain.quantity.Efficiency;
import org.enclosurefx.domain.quantity.ForceFactor;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.Inductance;
import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.domain.quantity.Mass;
import org.enclosurefx.domain.quantity.NominalImpedance;
import org.enclosurefx.domain.quantity.Power;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Resistance;
import org.enclosurefx.domain.quantity.Volume;

public class TestDrivers {

  private TestDrivers() {
  }

  public static Driver eighteenSound10NW650Supplied() {
    return new LoudspeakerDriver(
        "Eighteen Sound",
        "10NW650",
        true,
        new SuppliedValue<>(Length.millimetres("254")),
        new SuppliedValue<>(NominalImpedance.ohms("8")),
        new ThieleSmallParameters(
            new SuppliedValue<>(Frequency.hertz("51")),
            new SuppliedValue<>(QFactor.of("0.29")),
            new SuppliedValue<>(QFactor.of("8.0")),
            new SuppliedValue<>(QFactor.of("0.28")),
            new SuppliedValue<>(Volume.litres("48.0")),
            new SuppliedValue<>(Resistance.ohms("5.0")),
            new SuppliedValue<>(Inductance.millihenries("0.7")),
            new SuppliedValue<>(Area.squareCentimetres("346.0")),
            new SuppliedValue<>(Mass.grams("34.0")),
            new MissingValue<>(), // Cms - ikke opgivet i databladet
            new SuppliedValue<>(ForceFactor.teslaMetres("14.0")),
            new MissingValue<>()  // Rms
        ),
        new DriverLimits(
            new SuppliedValue<>(Length.millimetres("7.0")),
            new SuppliedValue<>(Power.watts("300")),
            new SuppliedValue<>(Power.watts("600"))
        ),
        new DriverCharacteristics(
            new SuppliedValue<>(Efficiency.percent("2.129")),
            new SuppliedValue<>(Decibel.decibels("95.4")),
            new SuppliedValue<>(Decibel.decibels("97.5"))
        )
    );
  }

  public static Driver eighteenSound10NW650Minimal() {
    return new LoudspeakerDriver(
        "Eighteen Sound",
        "10NW650",
        true,
        new SuppliedValue<>(Length.millimetres("254")),
        new SuppliedValue<>(NominalImpedance.ohms("8")),
        new ThieleSmallParameters(
            new SuppliedValue<>(Frequency.hertz("51")),
            new SuppliedValue<>(QFactor.of("0.29")),
            new SuppliedValue<>(QFactor.of("8.0")),
            new MissingValue<>(), // Qts
            new SuppliedValue<>(Volume.litres("48.0")),
            new SuppliedValue<>(Resistance.ohms("5.0")),
            new SuppliedValue<>(Inductance.millihenries("0.7")),
            new SuppliedValue<>(Area.squareCentimetres("346.0")),
            new SuppliedValue<>(Mass.grams("34.0")),
            new MissingValue<>(), // Cms
            new MissingValue<>(), // Bl
            new MissingValue<>()  // Rms
        ),
        new DriverLimits(
            new SuppliedValue<>(Length.millimetres("7.0")),
            new SuppliedValue<>(Power.watts("300")),
            new SuppliedValue<>(Power.watts("600"))
        ),
        new DriverCharacteristics(
            new SuppliedValue<>(Efficiency.percent("2.129")),
            new SuppliedValue<>(Decibel.decibels("95.4")),
            new SuppliedValue<>(Decibel.decibels("97.5"))
        )
    );
  }

  public static Driver smallReferenceDriver() {
    return new LoudspeakerDriver(
        "Reference",
        "Small 1973 physical equivalence",
        true,
        new SuppliedValue<>(Length.millimetres("254")),
        new SuppliedValue<>(NominalImpedance.ohms("8")),
        new ThieleSmallParameters(
            new SuppliedValue<>(Frequency.hertz("51")),          // Fs
            new SuppliedValue<>(QFactor.of(
                "0.2580645161290322580645161290322581")),        // Qes = 8/31
            new SuppliedValue<>(QFactor.of("8")),                 // Qms
            new MissingValue<>(),                                // Qts -> resolves to 0.25
            new SuppliedValue<>(Volume.litres("48")),             // Vas
            new SuppliedValue<>(Resistance.ohms("5")),            // Re
            new SuppliedValue<>(Inductance.henries("0")),         // Le
            new SuppliedValue<>(Area.squareCentimetres("346")),   // Sd
            new SuppliedValue<>(Mass.grams("34")),                // Mms
            new MissingValue<>(),                                // Cms
            new MissingValue<>(),                                // Bl
            new MissingValue<>()                                 // Rms
        ),
        new DriverLimits(
            new SuppliedValue<>(Length.millimetres("7")),
            new SuppliedValue<>(Power.watts("300")),
            new SuppliedValue<>(Power.watts("600"))
        ),
        new DriverCharacteristics(
            new SuppliedValue<>(Efficiency.percent("2.129")),
            new SuppliedValue<>(Decibel.decibels("95.4")),
            new SuppliedValue<>(Decibel.decibels("97.5"))
        )
    );
  }

}
