package org.enclosurefx.physics.calculations;

import static org.enclosurefx.domain.parameter.Parameters.missing;
import static org.enclosurefx.domain.parameter.Parameters.supplied;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.test.domain.TestDrivers;
import org.junit.jupiter.api.Test;

final class ThieleSmallResolverInvalidQTest {

  private final ThieleSmallResolver resolver = new ThieleSmallResolver();

  @Test
  void invalidQtsMustNotProduceMechanicalQ() {
    var source = TestDrivers.eighteenSound10NW650Supplied().parameters()
        .withQms(missing())
        .withQes(supplied(QFactor.of("0.4")));

    for (var qts : java.util.List.of("0.4", "0.5")) {
      var parameters = source.withQts(supplied(QFactor.of(qts)));
      assertTrue(ThieleSmallQValidation.cannotDeriveQms(parameters));
      assertFalse(resolver.apply(parameters).qms().optional().isPresent());
    }
  }

  @Test
  void invalidQtsMustNotProduceAnElectricalQ() {
    var source = TestDrivers.eighteenSound10NW650Supplied().parameters()
        .withQes(missing());

    for (var qts : java.util.List.of("8", "9")) {
      var parameters = source.withQts(supplied(QFactor.of(qts)));
      assertTrue(ThieleSmallQValidation.cannotDeriveQes(parameters));
      assertFalse(resolver.apply(parameters).qes().optional().isPresent());
    }
  }

  @Test
  void physicalQtsBelowQmsStillDerivesAnElectricalQ() {
    var parameters = TestDrivers.eighteenSound10NW650Supplied().parameters()
        .withQes(missing())
        .withQts(supplied(QFactor.of("0.28")));

    assertFalse(ThieleSmallQValidation.cannotDeriveQes(parameters));
    assertTrue(resolver.apply(parameters).qes().optional().isPresent());
  }
}
