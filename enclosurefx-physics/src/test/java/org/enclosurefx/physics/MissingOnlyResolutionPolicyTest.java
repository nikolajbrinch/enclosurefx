package org.enclosurefx.physics;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.enclosurefx.domain.parameter.CalculatedValue;
import org.enclosurefx.domain.parameter.MissingValue;
import org.enclosurefx.domain.parameter.SuppliedValue;
import org.enclosurefx.domain.quantity.QFactor;
import org.junit.jupiter.api.Test;

class MissingOnlyResolutionPolicyTest {

  private final ResolutionPolicy policy = new MissingOnlyResolutionPolicy();

  @Test
  void allowsResolvingMissingValue() {
    var value = new MissingValue<QFactor>();

    assertTrue(policy.mayResolve(value));
  }

  @Test
  void doesNotAllowResolvingSuppliedValue() {
    var value = new SuppliedValue<>(QFactor.of("0.28"));

    assertFalse(policy.mayResolve(value));
  }

  @Test
  void doesNotAllowResolvingCalculatedValue() {
    var value = new CalculatedValue<>(QFactor.of("0.28"));

    assertFalse(policy.mayResolve(value));
  }
}
