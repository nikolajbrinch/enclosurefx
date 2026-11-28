package org.enclosurefx.math;

public sealed interface Value
    permits Absolute, Addition, ComplexValue, DecimalLiteral, Division, E, Log, Multiplication, Pi, Power, Rational, SquareRoot,
    Subtraction {

  default Value add(Value other) {
    return new Addition(this, other);
  }

  default Value add(long value) {
    return add(Rational.of(value));
  }

  default Value subtract(Value other) {
    return new Subtraction(this, other);
  }

  default Value subtract(long value) {
    return subtract(Rational.of(value));
  }

  default Value negate() {
    return Rational.ZERO.subtract(this);
  }

  default Value multiply(Value other) {
    return new Multiplication(this, other);
  }

  default Value multiply(long value) {
    return multiply(Rational.of(value));
  }

  default Value divide(Value other) {
    return new Division(this, other);
  }

  default Value divide(long value) {
    return divide(Rational.of(value));
  }

  default Value pow(Value exponent) {
    return new Power(this, exponent);
  }

  default Value pow(long exponent) {
    return new Power(this, Rational.of(exponent));
  }

  default Value sqrt() {
    return new SquareRoot(this);
  }

  default Value log(Value base) {
    return new Log(this, base);
  }

  default Value ln() {
    return new Log(this, E.INSTANCE);
  }

  default Value log10() {
    return new Log(this, Rational.of(10));
  }

  default Value reciprocal() {
    return Rational.ONE.divide(this);
  }

  default Value abs() {
    return new Absolute(this);
  }

}
