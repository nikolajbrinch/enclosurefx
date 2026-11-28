package org.enclosurefx.math.function;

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
import org.enclosurefx.math.fast.Decimal128;
import org.enclosurefx.math.fast.Integer128;

public final class Decimal128Evaluator implements ValueEvaluator<Decimal128> {

  private static final int TRIGONOMETRIC_MAX_ITERATIONS = 128;

  // Coefficients are Taylor coefficients rounded once at 28 fractional digits.
  // Keeping the inner polynomial on 28 digits avoids loss of small terms
  // that would disappear at the public 20-digit Decimal128 scale.
  private static final int HORNER_SCALE = 28;
  private static final Decimal128[] SINE_COEFFICIENTS = coefficients(
      "1",
      "-0.1666666666666666666666666667",
      "0.0083333333333333333333333333",
      "-0.0001984126984126984126984127",
      "0.0000027557319223985890652557",
      "-0.0000000250521083854417187751",
      "0.0000000001605904383682161460",
      "-0.0000000000007647163731819816",
      "0.0000000000000028114572543455",
      "-0.0000000000000000082206352466",
      "0.0000000000000000000195729411",
      "-0.0000000000000000000000386817",
      "0.0000000000000000000000000645",
      "-0.0000000000000000000000000001");
  private static final Decimal128[] COSINE_COEFFICIENTS = coefficients(
      "1",
      "-0.5",
      "0.0416666666666666666666666667",
      "-0.0013888888888888888888888889",
      "0.0000248015873015873015873016",
      "-0.0000002755731922398589065256",
      "0.0000000020876756987868098979",
      "-0.0000000000114707455977297247",
      "0.0000000000000477947733238739",
      "-0.0000000000000001561920696859",
      "0.0000000000000000004110317623",
      "-0.0000000000000000000008896791",
      "0.0000000000000000000000016117",
      "-0.0000000000000000000000000025");

  private static Decimal128[] coefficients(String... decimalValues) {
    var result = new Decimal128[decimalValues.length];
    for (int i = 0; i < decimalValues.length; i++) {
      result[i] = Decimal128.create(decimalValues[i], HORNER_SCALE);
    }
    return result;
  }

  private static Decimal128 horner(Decimal128 argument, Decimal128[] coefficients) {
    Decimal128 squared = argument.multiply(argument);
    Decimal128 polynomial = coefficients[coefficients.length - 1];
    for (int index = coefficients.length - 2; index >= 0; index--) {
      polynomial = Decimal128.fma(polynomial, squared, coefficients[index]);
    }
    return polynomial;
  }

  private boolean useHorner(Decimal128 value) {
    // Argument reduction at 28 digits is safe only while its unscaled
    // representation fits into signed Integer128.
    return value.scale() <= HORNER_SCALE
        && value.abs().compareTo(Decimal128.create("1000000000", value.scale())) <= 0;
  }

  private final int scale;

  public Decimal128Evaluator(int scale) {
    this.scale = scale;
  }

  @Override
  public Decimal128 apply(Value value) {
    return switch (value) {
      case Rational rational ->
          Decimal128.create(rational.numerator().toString(), scale).divide(Decimal128.create(rational.denominator().toString(), scale));
      case DecimalLiteral decimal -> Decimal128.create(decimal.value().toPlainString(), scale);
      case Pi ignored -> Decimal128.pi(scale);
      case E ignored -> Decimal128.e(scale);
      case Addition addition -> apply(addition.left()).add(apply(addition.right()));
      case Subtraction subtraction -> apply(subtraction.left()).subtract(apply(subtraction.right()));
      case Multiplication multiplication -> apply(multiplication.left()).multiply(apply(multiplication.right()));
      case Division division -> apply(division.left()).divide(apply(division.right()));
      case Power power -> apply(power.base()).pow(apply(power.exponent()));
      case SquareRoot squareRoot -> apply(squareRoot.argument()).sqrt();
      case Log log -> apply(log.argument()).log(apply(log.base()));
      case Absolute absolute -> apply(absolute.argument()).abs();
      case ComplexValue complex -> throw new IllegalArgumentException("Cannot evaluate complex value as a real scalar: " + complex);
    };
  }

  @Override
  public Decimal128 add(Decimal128 left, Decimal128 right) {
    return left.add(right);
  }

  @Override
  public Decimal128 subtract(Decimal128 left, Decimal128 right) {
    return left.subtract(right);
  }

  @Override
  public Decimal128 multiply(Decimal128 left, Decimal128 right) {
    return left.multiply(right);
  }

  @Override
  public Decimal128 productSum(Decimal128 a, Decimal128 b, Decimal128 c, Decimal128 d) {
    return Decimal128.productSum(a, b, c, d);
  }

  @Override
  public Decimal128 productDifference(Decimal128 a, Decimal128 b, Decimal128 c, Decimal128 d) {
    return Decimal128.productDifference(a, b, c, d);
  }

  @Override
  public Decimal128 divide(Decimal128 left, Decimal128 right) {
    return left.divide(right);
  }

  @Override
  public Decimal128 pow(Decimal128 a, Decimal128 b) {
    return a.pow(b);
  }

  @Override
  public Decimal128 negate(Decimal128 value) {
    return value.negate();
  }

  @Override
  public Decimal128 square(Decimal128 value) {
    return value.multiply(value);
  }

  @Override
  public Decimal128 sqrt(Decimal128 value) {
    return value.sqrt();
  }

  @Override
  public Decimal128 log10(Decimal128 value) {
    return value.log10();
  }

  @Override
  public Decimal128 sin(Decimal128 value) {
    if (!useHorner(value)) {
      return sinTaylor(reduceAngle(value).angle());
    }

    var reduced = reduceAngle(value.withScale(HORNER_SCALE));
    var x = reduced.angle();
    return x.multiply(horner(x, SINE_COEFFICIENTS)).withScale(value.scale());
  }

  @Override
  public Decimal128 cos(Decimal128 value) {
    if (!useHorner(value)) {
      var reduced = reduceAngle(value);
      var cosine = cosTaylor(reduced.angle());
      return reduced.cosineSign() < 0 ? cosine.negate() : cosine;
    }

    var reduced = reduceAngle(value.withScale(HORNER_SCALE));
    var cosine = horner(reduced.angle(), COSINE_COEFFICIENTS)
        .withScale(value.scale());
    return reduced.cosineSign() < 0 ? cosine.negate() : cosine;
  }

  private record ReducedAngle(Decimal128 angle, int cosineSign) {}

  private ReducedAngle reduceAngle(Decimal128 angle) {
    int digits = angle.scale();
    var pi = Decimal128.pi(digits);
    var period = pi.multiply(Decimal128.create(2, digits));
    var halfPi = pi.divide(Decimal128.create(2, digits));

    // Reduce the signed integer representation directly, without floating point.
    Integer128 divisor = period.unscaled();
    Integer128 quotient = angle.unscaled().divide(divisor);
    Integer128 remainder = angle.unscaled().subtract(divisor.multiply(quotient));
    var x = new Decimal128(remainder, digits);
    if (x.compareTo(pi) > 0) {
      x = x.subtract(period);
    }
    if (x.compareTo(pi.negate()) < 0) {
      x = x.add(period);
    }

    int sign = 1;
    if (x.compareTo(halfPi) > 0) {
      x = pi.subtract(x);
      sign = -1;
    } else if (x.compareTo(halfPi.negate()) < 0) {
      x = pi.negate().subtract(x);
      sign = -1;
    }
    return new ReducedAngle(x, sign);
  }

  private Decimal128 sinTaylor(Decimal128 x) {
    int digits = x.scale();
    Decimal128 xSquared = x.multiply(x);
    Decimal128 term = x;
    Decimal128 sum = x;
    for (int n = 1; n <= TRIGONOMETRIC_MAX_ITERATIONS; n++) {
      long denominator = (2L * n) * (2L * n + 1);
      term = term.multiply(xSquared).divide(Decimal128.create(denominator, digits)).negate();
      Decimal128 next = sum.add(term);
      if (next.compareTo(sum) == 0) {
        return next;
      }
      sum = next;
    }
    throw new ArithmeticException("Decimal128 sine series did not converge");
  }

  private Decimal128 cosTaylor(Decimal128 x) {
    int digits = x.scale();
    Decimal128 xSquared = x.multiply(x);
    Decimal128 term = Decimal128.create(1, digits);
    Decimal128 sum = term;
    for (int n = 1; n <= TRIGONOMETRIC_MAX_ITERATIONS; n++) {
      long denominator = (2L * n - 1) * (2L * n);
      term = term.multiply(xSquared).divide(Decimal128.create(denominator, digits)).negate();
      Decimal128 next = sum.add(term);
      if (next.compareTo(sum) == 0) {
        return next;
      }
      sum = next;
    }
    throw new ArithmeticException("Decimal128 cosine series did not converge");
  }

  @Override
  public int compare(Decimal128 left, Decimal128 right) {
    return left.compareTo(right);
  }

  @Override
  public Decimal128 one() {
    return Decimal128.create(1, scale);
  }

  @Override
  public Decimal128 two() {
    return Decimal128.create(2, scale);
  }

  @Override
  public Decimal128 ten() {
    return Decimal128.create(10, scale);
  }

  @Override
  public Decimal128 fromInt(int i) {
    return Decimal128.create(i, scale);
  }

  @Override
  public Decimal128 pi() {
    return Decimal128.pi(scale);
  }

  @Override
  public Decimal128 atan2(Decimal128 y, Decimal128 x) {
    return x.atan2(y);
  }

  @Override
  public Decimal128 hypot(Decimal128 x, Decimal128 y) {
    return x.hypot(y);
  }

  @Override
  public Value toValue(Decimal128 value) {
    return Values.decimal(value.toPlainString());
  }

  @Override
  public double toDouble(Value value) {
    return apply(value).toDoubleValue();
  }

  @Override
  public double toDouble(Decimal128 value) {
    return value.toDoubleValue();
  }

}
