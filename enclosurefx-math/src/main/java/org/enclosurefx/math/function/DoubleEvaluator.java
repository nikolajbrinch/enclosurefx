package org.enclosurefx.math.function;

import java.util.function.ToDoubleFunction;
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
import org.enclosurefx.math.Values;

public final class DoubleEvaluator implements ValueEvaluator<Double>, ToDoubleFunction<Value> {

  @Override
  public Double apply(Value value) {
    return applyAsDouble(value);
  }

  @Override
  public double applyAsDouble(Value value) {
    return switch (value) {
      case Rational rational -> rational.numerator().doubleValue() / rational.denominator().doubleValue();
      case DecimalLiteral decimal -> decimal.value().doubleValue();
      case Pi ignored -> Math.PI;
      case E ignored -> Math.E;
      case Addition addition -> applyAsDouble(addition.left()) + applyAsDouble(addition.right());
      case Subtraction subtraction -> applyAsDouble(subtraction.left()) - applyAsDouble(subtraction.right());
      case Multiplication multiplication -> applyAsDouble(multiplication.left()) * applyAsDouble(multiplication.right());
      case Division division -> applyAsDouble(division.left()) / applyAsDouble(division.right());
      case Power power -> Math.pow(applyAsDouble(power.base()), applyAsDouble(power.exponent()));
      case SquareRoot squareRoot -> Math.sqrt(applyAsDouble(squareRoot.argument()));
      case Log log -> Math.log(applyAsDouble(log.argument())) / Math.log(applyAsDouble(log.base()));
      case Absolute absolute -> Math.abs(applyAsDouble(absolute.argument()));
      case ComplexValue complex -> throw new IllegalArgumentException("Cannot evaluate complex value as a real scalar: " + complex);
    };
  }

  @Override
  public Double add(Double left, Double right) {
    return left + right;
  }

  @Override
  public Double subtract(Double left, Double right) {
    return left - right;
  }

  @Override
  public Double multiply(Double left, Double right) {
    return left * right;
  }

  @Override
  public Double divide(Double left, Double right) {
    return left / right;
  }

  @Override
  public Double pow(Double a, Double b) {
    return Math.pow(a, b);
  }

  @Override
  public Double hypot(Double x, Double y) {
    return Math.hypot(x, y);
  }

  @Override
  public Double one() {
    return 1.0;
  }

  @Override
  public Double two() {
    return 2.0;
  }

  @Override
  public Double ten() {
    return 10.0;
  }

  @Override
  public Value toValue(Double value) {
    return Values.decimal(Double.toString(value));
  }

  @Override
  public Double fromInt(int i) {
    return (double) i;
  }

  @Override
  public Double negate(Double value) {
    return value * -1.0;
  }

  @Override
  public Double square(Double value) {
    return value * value;
  }

  @Override
  public int compare(Double left, Double right) {
    return Double.compare(left, right);
  }

  @Override
  public Double log10(Double value) {
    return Math.log10(value);
  }

  @Override
  public Double sin(Double value) {
    return Math.sin(value);
  }

  @Override
  public Double cos(Double value) {
    return Math.cos(value);
  }

  @Override
  public Double atan2(Double y, Double x) {
    return Math.atan2(y, x);
  }

  @Override
  public Double pi() {
    return Math.PI;
  }

  @Override
  public Double sqrt(Double value) {
    return Math.sqrt(value);
  }

  @Override
  public double toDouble(Value value) {
    return applyAsDouble(value);
  }

  @Override
  public double toDouble(Double value) {
    return value;
  }
}
