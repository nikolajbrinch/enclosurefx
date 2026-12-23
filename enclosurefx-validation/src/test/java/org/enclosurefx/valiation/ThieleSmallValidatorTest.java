package org.enclosurefx.valiation;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.enclosurefx.domain.driver.ThieleSmallParameters;
import org.enclosurefx.domain.parameter.MissingValue;
import org.enclosurefx.domain.parameter.SuppliedValue;
import org.enclosurefx.domain.quantity.Area;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Resistance;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.test.math.TestMath;
import org.enclosurefx.validation.ThieleSmallValidator;
import org.enclosurefx.validation.ValidationSeverity;
import org.junit.jupiter.api.Test;

class ThieleSmallValidatorTest {

  private final ThieleSmallValidator validator =
      new ThieleSmallValidator(TestMath.EVALUATOR);

  @Test
  void flagsClearlyInconsistentSuppliedQts() {
    var parameters = new ThieleSmallParameters(
        new SuppliedValue<>(Frequency.hertz("50")),
        new SuppliedValue<>(QFactor.of("0.30")),
        new SuppliedValue<>(QFactor.of("5.0")),
        new SuppliedValue<>(QFactor.of("0.40")),
        new SuppliedValue<>(Volume.litres("30")),
        new SuppliedValue<>(Resistance.ohms("5.5")),
        new MissingValue<>(), // Le
        new SuppliedValue<>(Area.squareCentimetres("340")),
        new MissingValue<>(), // Mms
        new MissingValue<>(), // Cms
        new MissingValue<>(), // Bl
        new MissingValue<>()  // Rms
    );

    var result = validator.apply(parameters);

    assertTrue(
        result.issues().stream()
            .anyMatch(issue ->
                issue.parameter().equals("Qts")
                    && issue.severity() == ValidationSeverity.WARNING
            )
    );
  }

  @Test
  void rejectsNonPhysicalQtsQesWhenQmsMustBeDerived() {
    var source = new ThieleSmallParameters(
        new SuppliedValue<>(Frequency.hertz("50")),
        new SuppliedValue<>(QFactor.of("0.4")),
        new MissingValue<>(),
        new SuppliedValue<>(QFactor.of("0.4")),
        new SuppliedValue<>(Volume.litres("30")),
        new SuppliedValue<>(Resistance.ohms("5.5")),
        new MissingValue<>(),
        new SuppliedValue<>(Area.squareCentimetres("340")),
        new MissingValue<>(),
        new MissingValue<>(),
        new MissingValue<>(),
        new MissingValue<>());

    for (var qts : java.util.List.of("0.4", "0.5")) {
      var result = validator.apply(source.withQts(new SuppliedValue<>(QFactor.of(qts))));
      assertTrue(result.issues().stream().anyMatch(issue ->
          issue.parameter().equals("Qms")
              && issue.severity() == ValidationSeverity.ERROR));
    }
  }

  @Test
  void rejectsNonPhysicalQtsQmsWhenQesMustBeDerived() {
    var source = new ThieleSmallParameters(
        new SuppliedValue<>(Frequency.hertz("50")),
        new MissingValue<>(),
        new SuppliedValue<>(QFactor.of("5.0")),
        new SuppliedValue<>(QFactor.of("5.0")),
        new SuppliedValue<>(Volume.litres("30")),
        new SuppliedValue<>(Resistance.ohms("5.5")),
        new MissingValue<>(),
        new SuppliedValue<>(Area.squareCentimetres("340")),
        new MissingValue<>(),
        new MissingValue<>(),
        new MissingValue<>(),
        new MissingValue<>());

    for (var qts : java.util.List.of("5.0", "6.0")) {
      var parameters = source.withQts(new SuppliedValue<>(QFactor.of(qts)));
      var result = validator.apply(parameters);
      assertTrue(result.issues().stream().anyMatch(issue ->
          issue.parameter().equals("Qes")
              && issue.severity() == ValidationSeverity.ERROR));
    }
  }

  @Test
  void acceptsConsistentParameters() {
    var parameters = new ThieleSmallParameters(
        new SuppliedValue<>(Frequency.hertz("50")),
        new SuppliedValue<>(QFactor.of("0.30")),
        new SuppliedValue<>(QFactor.of("5.0")),
        new SuppliedValue<>(QFactor.of("0.283")),
        new SuppliedValue<>(Volume.litres("30")),
        new SuppliedValue<>(Resistance.ohms("5.5")),
        new MissingValue<>(), // Le
        new SuppliedValue<>(Area.squareCentimetres("340")),
        new MissingValue<>(), // Mms
        new MissingValue<>(), // Cms
        new MissingValue<>(), // Bl
        new MissingValue<>()  // Rms
    );

    var result = validator.apply(parameters);

    assertFalse(
        result.issues().stream()
            .anyMatch(issue ->
                issue.severity() == ValidationSeverity.ERROR
            )
    );
  }
}
