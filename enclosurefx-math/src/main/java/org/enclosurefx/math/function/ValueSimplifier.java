package org.enclosurefx.math.function;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.function.UnaryOperator;
import org.enclosurefx.math.Absolute;
import org.enclosurefx.math.Addition;
import org.enclosurefx.math.ComplexValue;
import org.enclosurefx.math.DecimalLiteral;
import org.enclosurefx.math.Division;
import org.enclosurefx.math.E;
import org.enclosurefx.math.Log;
import org.enclosurefx.math.Multiplication;
import org.enclosurefx.math.Pi;
import org.enclosurefx.math.Power;
import org.enclosurefx.math.Rational;
import org.enclosurefx.math.SquareRoot;
import org.enclosurefx.math.Subtraction;
import org.enclosurefx.math.Value;

public final class ValueSimplifier
    implements UnaryOperator<Value> {

  @Override
  public Value apply(Value value) {
    return switch (value) {
      case Rational rational -> rational;
      case DecimalLiteral decimal -> decimal;
      case Pi pi -> pi;
      case E e -> e;

      case Addition addition -> simplifyAddition(addition);

      case Subtraction subtraction -> simplifySubtraction(subtraction);

      case Multiplication multiplication -> simplifyMultiplication(multiplication);

      case Division division -> simplifyDivision(division);

      case Power power -> simplifyPower(power);

      case SquareRoot squareRoot -> simplifySquareRoot(squareRoot);

      case Log log -> simplifyLog(log);

      case Absolute absolute -> simplifyAbsolute(absolute);
      case ComplexValue complexValue -> complexValue;
    };
  }

  private Value simplifyAddition(Addition value) {
    var left = apply(value.left());
    var right = apply(value.right());

    if (isZero(left)) {
      return right;
    }

    if (isZero(right)) {
      return left;
    }

    if (left instanceof Rational a
        && right instanceof Rational b) {
      return add(a, b);
    }

    if (left instanceof DecimalLiteral a
        && right instanceof DecimalLiteral b) {
      return decimal(
          a.value().add(b.value())
      );
    }

    if (left instanceof DecimalLiteral a
        && right instanceof Rational b) {
      return decimal(
          a.value().add(toBigDecimal(b))
      );
    }

    if (left instanceof Rational a
        && right instanceof DecimalLiteral b) {
      return decimal(
          toBigDecimal(a).add(b.value())
      );
    }

    return new Addition(left, right);
  }

  private Value simplifySubtraction(Subtraction value) {
    var left = apply(value.left());
    var right = apply(value.right());

    if (isZero(right)) {
      return left;
    }

    if (left.equals(right)) {
      return Rational.ZERO;
    }

    if (left instanceof Rational a
        && right instanceof Rational b) {
      return subtract(a, b);
    }

    if (left instanceof DecimalLiteral a
        && right instanceof DecimalLiteral b) {
      return decimal(
          a.value().subtract(b.value())
      );
    }

    if (left instanceof DecimalLiteral a
        && right instanceof Rational b) {
      return decimal(
          a.value().subtract(toBigDecimal(b))
      );
    }

    if (left instanceof Rational a
        && right instanceof DecimalLiteral b) {
      return decimal(
          toBigDecimal(a).subtract(b.value())
      );
    }

    return new Subtraction(left, right);
  }

  private Value simplifyMultiplication(
      Multiplication value
  ) {
    var left = apply(value.left());
    var right = apply(value.right());

    if (isZero(left) || isZero(right)) {
      return Rational.ZERO;
    }

    if (isOne(left)) {
      return right;
    }

    if (isOne(right)) {
      return left;
    }

    if (left instanceof Rational a
        && right instanceof Rational b) {
      return multiply(a, b);
    }

    if (left instanceof DecimalLiteral a
        && right instanceof DecimalLiteral b) {
      return decimal(
          a.value().multiply(b.value())
      );
    }

    if (left instanceof DecimalLiteral a
        && right instanceof Rational b) {
      return decimal(
          a.value().multiply(toBigDecimal(b))
      );
    }

    if (left instanceof Rational a
        && right instanceof DecimalLiteral b) {
      return decimal(
          toBigDecimal(a).multiply(b.value())
      );
    }

    return new Multiplication(left, right);
  }

  private Value simplifyDivision(Division value) {
    var numerator = apply(value.left());
    var denominator = apply(value.right());

    if (isZero(numerator)) {
      return Rational.ZERO;
    }

    if (isOne(denominator)) {
      return numerator;
    }

    if (numerator.equals(denominator)) {
      return Rational.ONE;
    }

    if (numerator instanceof Rational a
        && denominator instanceof Rational b) {
      return divide(a, b);
    }

    if (numerator instanceof DecimalLiteral a
        && denominator instanceof DecimalLiteral b) {
      return divideExactlyOrKeep(
          a.value(),
          b.value(),
          numerator,
          denominator
      );
    }

    if (numerator instanceof DecimalLiteral a
        && denominator instanceof Rational b) {
      return divideExactlyOrKeep(
          a.value(),
          toBigDecimal(b),
          numerator,
          denominator
      );
    }

    if (numerator instanceof Rational a
        && denominator instanceof DecimalLiteral b) {
      return divideExactlyOrKeep(
          toBigDecimal(a),
          b.value(),
          numerator,
          denominator
      );
    }

    return new Division(
        numerator,
        denominator
    );
  }

  private Value simplifyPower(Power value) {
    var base = apply(value.base());
    var exponent = apply(value.exponent());

    if (isZero(exponent)) {
      return Rational.ONE;
    }

    if (isOne(exponent)) {
      return base;
    }

    if (isOne(base)) {
      return Rational.ONE;
    }

    if (base instanceof Rational rational
        && exponent instanceof Rational exp
        && exp.denominator().equals(BigInteger.ONE)) {
      return pow(
          rational,
          exp.numerator()
      );
    }

    if (base instanceof DecimalLiteral decimal
        && exponent instanceof Rational exp
        && exp.denominator().equals(BigInteger.ONE)
        && exp.numerator().bitLength() < 31) {

      var n = exp.numerator().intValue();

      if (n >= 0) {
        return decimal(
            decimal.value().pow(n)
        );
      }
    }

    return new Power(
        base,
        exponent
    );
  }

  private Value simplifySquareRoot(
      SquareRoot value
  ) {
    var argument = apply(value.argument());

    if (isZero(argument)) {
      return Rational.ZERO;
    }

    if (isOne(argument)) {
      return Rational.ONE;
    }

    if (argument instanceof Rational rational) {
      var numeratorRoot =
          exactSquareRoot(rational.numerator());

      var denominatorRoot =
          exactSquareRoot(rational.denominator());

      if (numeratorRoot != null
          && denominatorRoot != null) {
        return new Rational(
            numeratorRoot,
            denominatorRoot
        );
      }
    }

    return new SquareRoot(argument);
  }

  private Value simplifyLog(Log value) {
    var argument = apply(value.argument());
    var base = apply(value.base());

    if (isOne(argument)) {
      return Rational.ZERO;
    }

    if (argument.equals(base)) {
      return Rational.ONE;
    }

    return new Log(
        argument,
        base
    );
  }

  private Value simplifyAbsolute(Absolute value) {
    var argument = apply(value.argument());

    if (argument instanceof Rational rational) {
      return new Rational(
          rational.numerator().abs(),
          rational.denominator()
      );
    }

    if (argument instanceof DecimalLiteral decimal) {
      return decimal(
          decimal.value().abs()
      );
    }

    return new Absolute(argument);
  }

  private Rational add(Rational a, Rational b) {
    return new Rational(
        a.numerator()
            .multiply(b.denominator())
            .add(
                b.numerator()
                    .multiply(a.denominator())
            ),
        a.denominator()
            .multiply(b.denominator())
    );
  }

  private Rational subtract(
      Rational a,
      Rational b
  ) {
    return new Rational(
        a.numerator()
            .multiply(b.denominator())
            .subtract(
                b.numerator()
                    .multiply(a.denominator())
            ),
        a.denominator()
            .multiply(b.denominator())
    );
  }

  private Rational multiply(
      Rational a,
      Rational b
  ) {
    return new Rational(
        a.numerator()
            .multiply(b.numerator()),
        a.denominator()
            .multiply(b.denominator())
    );
  }

  private Rational divide(
      Rational a,
      Rational b
  ) {
    if (b.numerator().signum() == 0) {
      throw new ArithmeticException(
          "Division by zero"
      );
    }

    return new Rational(
        a.numerator()
            .multiply(b.denominator()),
        a.denominator()
            .multiply(b.numerator())
    );
  }

  private Rational pow(
      Rational value,
      BigInteger exponent
  ) {
    if (exponent.signum() == 0) {
      return Rational.ONE;
    }

    if (exponent.bitLength() >= 31) {
      return value;
    }

    var n = exponent.abs().intValue();

    var result = new Rational(
        value.numerator().pow(n),
        value.denominator().pow(n)
    );

    if (exponent.signum() > 0) {
      return result;
    }

    return new Rational(
        result.denominator(),
        result.numerator()
    );
  }

  private Value divideExactlyOrKeep(
      BigDecimal numerator,
      BigDecimal denominator,
      Value originalNumerator,
      Value originalDenominator
  ) {
    if (denominator.signum() == 0) {
      throw new ArithmeticException(
          "Division by zero"
      );
    }

    try {
      return decimal(
          numerator.divide(denominator)
      );
    } catch (ArithmeticException ignored) {
      return new Division(
          originalNumerator,
          originalDenominator
      );
    }
  }

  private BigDecimal toBigDecimal(
      Rational value
  ) {
    try {
      return new BigDecimal(value.numerator())
          .divide(
              new BigDecimal(
                  value.denominator()
              )
          );
    } catch (ArithmeticException e) {
      /*
       * Rational cannot be represented as a
       * finite decimal.
       *
       * Callers involving DecimalLiteral must
       * therefore not approximate it.
       */
      throw new NonTerminatingDecimalException();
    }
  }

  private DecimalLiteral decimal(
      BigDecimal value
  ) {
    return new DecimalLiteral(
        value.stripTrailingZeros()
    );
  }

  private BigInteger exactSquareRoot(
      BigInteger value
  ) {
    if (value.signum() < 0) {
      return null;
    }

    var root = value.sqrt();

    return root.multiply(root).equals(value)
        ? root
        : null;
  }

  private boolean isZero(Value value) {
    if (value instanceof Rational r) {
      return r.numerator().signum() == 0;
    }

    if (value instanceof DecimalLiteral d) {
      return d.value().signum() == 0;
    }

    return false;
  }

  private boolean isOne(Value value) {
    if (value instanceof Rational r) {
      return r.numerator()
          .equals(BigInteger.ONE)
          && r.denominator()
          .equals(BigInteger.ONE);
    }

    if (value instanceof DecimalLiteral d) {
      return d.value()
          .compareTo(BigDecimal.ONE) == 0;
    }

    return false;
  }

  private static final class
  NonTerminatingDecimalException
      extends RuntimeException {

  }
}
