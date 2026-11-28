package org.enclosurefx.domain.enclosure;

import java.util.Objects;
import java.util.Optional;
import java.math.MathContext;
import org.enclosurefx.math.function.BigDecimalEvaluator;
import org.enclosurefx.math.Rational;
import org.enclosurefx.math.Value;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.parameter.Parameters;
import org.enclosurefx.domain.quantity.QFactor;

/**
 * Preserves both sets of inputs so switching between modes is reversible.
 * Only the selected mode affects the effective enclosure physics.
 */
public record EnclosureLosses(ParameterValue<QFactor> qa, ParameterValue<QFactor> ql,
                             ParameterValue<QFactor> qb, EnclosureLossMode mode) {

  private static final BigDecimalEvaluator Q_VALIDATOR =
      new BigDecimalEvaluator(MathContext.DECIMAL128);

  /** Legacy workspaces and constructors select the detailed loss network. */
  public EnclosureLosses(ParameterValue<QFactor> qa, ParameterValue<QFactor> ql) {
    this(qa, ql, Parameters.missing(), EnclosureLossMode.DETAILED);
  }

  public EnclosureLosses {
    Objects.requireNonNull(qa);
    Objects.requireNonNull(ql);
    Objects.requireNonNull(qb);
    Objects.requireNonNull(mode);
    qb.optional().ifPresent(q -> {
      // BigDecimal is used only to validate the input, never for the
      // selected simulation backend's physical calculations.
      if (Q_VALIDATOR.apply(q.value()).signum() <= 0) {
        throw new IllegalArgumentException("Qb must be strictly positive");
      }
    });
  }

  public EnclosureLosses withQa(ParameterValue<QFactor> qa) {
    return new EnclosureLosses(qa, ql, qb, mode);
  }

  public EnclosureLosses withQl(ParameterValue<QFactor> ql) {
    return new EnclosureLosses(qa, ql, qb, mode);
  }

  public EnclosureLosses withQb(ParameterValue<QFactor> qb) {
    return new EnclosureLosses(qa, ql, qb, mode);
  }

  public EnclosureLosses withMode(EnclosureLossMode mode) {
    return new EnclosureLosses(qa, ql, qb, mode);
  }

  /**
   * Equivalent Q derived from stored detailed mechanisms:
   * 1/Qeq = 1/Qa + 1/Ql + 1/Qp.
   * Missing Q means an ideal, lossless mechanism (1/Q = 0).
   * For sealed, pass Parameters.missing() for the absent port.
   * Not used to infer the detailed loss distribution from a supplied Qb.
   */
  public Optional<QFactor> detailedEquivalentQb(ParameterValue<QFactor> qp) {
    Objects.requireNonNull(qp);
    Value inverseQ = Rational.ZERO;
    boolean hasLoss = false;
    for (var parameter : java.util.List.of(qa, ql, qp)) {
      if (parameter.optional().isPresent()) {
        inverseQ = inverseQ.add(parameter.optional().orElseThrow().value().reciprocal());
        hasLoss = true;
      }
    }
    return hasLoss ? Optional.of(new QFactor(inverseQ.reciprocal())) : Optional.empty();
  }

  /**
   * The combined vented approximation is Ql=Qb with ideal Qa and Qp.
   * Sealed uses the same equivalent conductance, at its own reference Fc.
   */
  public ParameterValue<QFactor> effectiveQa() {
    return mode == EnclosureLossMode.COMBINED ? Parameters.missing() : qa;
  }

  public ParameterValue<QFactor> effectiveQl() {
    if (mode == EnclosureLossMode.COMBINED && qb.optional().isEmpty()) {
      throw new IllegalStateException("Qb must be supplied in combined loss mode");
    }
    return mode == EnclosureLossMode.COMBINED ? qb : ql;
  }
}
