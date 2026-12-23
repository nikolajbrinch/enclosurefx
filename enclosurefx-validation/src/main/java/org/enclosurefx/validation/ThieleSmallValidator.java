package org.enclosurefx.validation;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

import org.enclosurefx.domain.driver.ThieleSmallParameters;
import org.enclosurefx.domain.parameter.SuppliedValue;
import org.enclosurefx.domain.quantity.Area;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Resistance;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.math.Value;
import org.enclosurefx.math.Values;
import org.enclosurefx.physics.formulas.ThieleSmallFormulas;
import org.enclosurefx.physics.calculations.ThieleSmallQValidation;

public final class ThieleSmallValidator
    implements Function<ThieleSmallParameters, ValidationResult> {

  private static final Value QTS_WARNING_RELATIVE_DIFFERENCE =
      Values.fraction(3, 100);

  private static final Value ONE_HUNDRED =
      Values.of(100);

  private final Function<Value, BigDecimal> evaluator;

  public ThieleSmallValidator(
      Function<Value, BigDecimal> evaluator
  ) {
    this.evaluator = Objects.requireNonNull(evaluator);
  }

  @Override
  public ValidationResult apply(
      ThieleSmallParameters parameters
  ) {
    var issues = new ArrayList<ValidationIssue>();

    validatePositive(
        issues,
        "Fs",
        parameters.fs().optional()
            .map(Frequency::hertz)
    );

    validatePositive(
        issues,
        "Qes",
        parameters.qes().optional()
            .map(QFactor::value)
    );

    validatePositive(
        issues,
        "Qms",
        parameters.qms().optional()
            .map(QFactor::value)
    );

    validatePositive(
        issues,
        "Qts",
        parameters.qts().optional()
            .map(QFactor::value)
    );

    validatePositive(
        issues,
        "Vas",
        parameters.vas().optional()
            .map(Volume::cubicMetres)
    );

    validatePositive(
        issues,
        "Re",
        parameters.re().optional()
            .map(Resistance::ohms)
    );

    validatePositive(
        issues,
        "Sd",
        parameters.sd().optional()
            .map(Area::squareMetres)
    );

    if (ThieleSmallQValidation.cannotDeriveQes(parameters)) {
      issues.add(new ValidationIssue(
          ValidationSeverity.ERROR,
          "Qes",
          "Qes cannot be derived: Qts must be strictly less than Qms"
      ));
    }
    if (ThieleSmallQValidation.cannotDeriveQms(parameters)) {
      issues.add(new ValidationIssue(
          ValidationSeverity.ERROR,
          "Qms",
          "Qms cannot be derived: Qts must be strictly less than Qes"
      ));
    }

    validateQtsConsistency(
        issues,
        parameters
    );

    return new ValidationResult(issues);
  }

  private void validatePositive(
      List<ValidationIssue> issues,
      String parameter,
      Optional<Value> value
  ) {
    if (value.isEmpty()) {
      return;
    }

    if (evaluate(value.orElseThrow()).signum() <= 0) {
      issues.add(
          new ValidationIssue(
              ValidationSeverity.ERROR,
              parameter,
              parameter + " must be greater than zero"
          )
      );
    }
  }

  private void validateQtsConsistency(
      List<ValidationIssue> issues,
      ThieleSmallParameters parameters
  ) {
    if (!(parameters.qts() instanceof SuppliedValue<?>)) {
      return;
    }

    var qes = parameters.qes().optional();
    var qms = parameters.qms().optional();
    var qts = parameters.qts().optional();

    if (qes.isEmpty()
        || qms.isEmpty()
        || qts.isEmpty()) {
      return;
    }

    var supplied = qts.orElseThrow();

    var calculated = ThieleSmallFormulas.qts(
        qes.orElseThrow(),
        qms.orElseThrow()
    );

    var relativeDifference =
        supplied.value()
            .subtract(calculated.value())
            .abs()
            .divide(calculated.value());

    if (evaluate(relativeDifference)
        .compareTo(
            evaluate(QTS_WARNING_RELATIVE_DIFFERENCE)
        ) <= 0) {
      return;
    }

    var percentage =
        relativeDifference.multiply(ONE_HUNDRED);

    issues.add(
        new ValidationIssue(
            ValidationSeverity.WARNING,
            "Qts",
            "Supplied Qts %s differs from calculated Qts %s by %s%%"
                .formatted(
                    format(supplied.value()),
                    format(calculated.value()),
                    format(percentage)
                )
        )
    );
  }

  private BigDecimal evaluate(
      Value value
  ) {
    return evaluator.apply(value);
  }

  private String format(
      Value value
  ) {
    return evaluate(value)
        .stripTrailingZeros()
        .toPlainString();
  }
}
