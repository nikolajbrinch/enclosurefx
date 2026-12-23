package org.enclosurefx.physics.calculations;

import static org.enclosurefx.domain.parameter.Parameters.missing;
import static org.enclosurefx.domain.parameter.Parameters.supplied;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.enclosurefx.domain.enclosure.EnclosureLossMode;
import org.enclosurefx.domain.quantity.Compliance;
import org.enclosurefx.domain.quantity.ForceFactor;
import org.enclosurefx.domain.quantity.Mass;
import org.enclosurefx.domain.quantity.MechanicalResistance;
import org.enclosurefx.domain.enclosure.EnclosureLosses;
import org.enclosurefx.domain.enclosure.SealedEnclosure;
import org.enclosurefx.domain.enclosure.VentedEnclosure;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.port.Port;
import org.enclosurefx.test.domain.TestDrivers;
import org.junit.jupiter.api.Test;

final class PhysicalInputValidationTest {

  @Test
  void noValueIsNotAnInvalidValue() {
    var p = TestDrivers.eighteenSound10NW650Supplied().parameters();
    assertFalse(PhysicalInputValidation.invalidDriver(p));
    assertFalse(PhysicalInputValidation.invalidDriver(p.withQms(missing())));
    assertFalse(PhysicalInputValidation.nonPositive(org.enclosurefx.domain.parameter.Parameters.<QFactor>missing(), QFactor::value));
  }

  @Test
  void inactiveDetailedLossesDoNotInvalidateCombinedModel() {
    var losses = new EnclosureLosses(
        supplied(QFactor.of("-5")), supplied(QFactor.of("0")),
        supplied(QFactor.of("7")), EnclosureLossMode.COMBINED);
    var enclosure = new SealedEnclosure(supplied(Volume.litres("30")), losses);
    assertFalse(PhysicalInputValidation.invalidLosses(enclosure));
    assertTrue(PhysicalInputValidation.invalidLosses(
        enclosure.withLosses(losses.withMode(EnclosureLossMode.DETAILED))));
  }

  @Test
  void missingLossMechanismRepresentsIdealZeroConductance() {
    var losses = new EnclosureLosses(missing(), missing());
    assertFalse(PhysicalInputValidation.invalidLosses(
        new SealedEnclosure(supplied(Volume.litres("30")), losses)));
  }

  @Test
  void explicitNonPositiveMechanicalParametersAreInvalid() {
    var parameters = TestDrivers.eighteenSound10NW650Supplied().parameters();
    for (var value : java.util.List.of("0", "-5")) {
      assertTrue(PhysicalInputValidation.invalidDriver(
          parameters.withMms(supplied(Mass.grams(value)))));
      assertTrue(PhysicalInputValidation.invalidDriver(
          parameters.withCms(supplied(Compliance.metresPerNewton(value)))));
      assertTrue(PhysicalInputValidation.invalidDriver(
          parameters.withBl(supplied(ForceFactor.teslaMetres(value)))));
      assertTrue(PhysicalInputValidation.invalidDriver(
          parameters.withRms(supplied(MechanicalResistance.newtonSecondsPerMetre(value)))));
    }
    assertFalse(PhysicalInputValidation.invalidDriver(parameters.withMms(missing())));
  }

  @Test
  void combinedQbMustBePositiveButInactiveDetailedLossesAreIgnored() {
    // Qb itself is validated by the domain record before the physics layer runs.
    for (var value : java.util.List.of("0", "-5")) {
      assertThrows(IllegalArgumentException.class, () -> new EnclosureLosses(
          supplied(QFactor.of("-5")), supplied(QFactor.of("0")),
          supplied(QFactor.of(value)), EnclosureLossMode.COMBINED));
    }

    var losses = new EnclosureLosses(
        supplied(QFactor.of("-5")), supplied(QFactor.of("0")),
        supplied(QFactor.of("7")), EnclosureLossMode.COMBINED);
    var enclosure = new SealedEnclosure(supplied(Volume.litres("30")), losses);
    assertFalse(PhysicalInputValidation.invalidLosses(enclosure));
    assertTrue(PhysicalInputValidation.invalidLosses(
        enclosure.withLosses(losses.withMode(EnclosureLossMode.DETAILED))));
  }

  @Test
  void negativePortLossIsRejectedOnlyInDetailedMode() {
    var losses = new EnclosureLosses(missing(), missing());
    var enclosure = new VentedEnclosure(
        supplied(Volume.litres("30")), losses,
        supplied(Frequency.hertz("40")), Port.emptyCircular(),
        supplied(QFactor.of("-5")));
    assertTrue(PhysicalInputValidation.invalidLosses(enclosure));
    assertFalse(PhysicalInputValidation.invalidLosses(
        enclosure.withLosses(losses.withQb(supplied(QFactor.of("7")))
            .withMode(EnclosureLossMode.COMBINED))));
  }
}
