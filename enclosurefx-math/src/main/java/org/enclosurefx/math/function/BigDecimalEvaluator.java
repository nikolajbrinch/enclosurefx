package org.enclosurefx.math.function;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Objects;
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

public final class BigDecimalEvaluator implements ValueEvaluator<BigDecimal> {

  private static final BigDecimal PI = new BigDecimal("3.14159265358979323846264338327950288419716939937510");
  private static final BigDecimal E = new BigDecimal("2.71828182845904523536028747135266249775724709369995");
  private static final BigDecimal LN10 = new BigDecimal("2.302585092994045684017991454684364207601101488628772976033327900967572609677");

  private final MathContext mathContext;

  public BigDecimalEvaluator(MathContext mathContext) {
    this.mathContext = Objects.requireNonNull(mathContext);
  }

  @Override
  public boolean supportsUnscaledComplexDivision() {
    return true;
  }

  @Override
  public BigDecimal apply(Value value) {
    return switch (value) {
      case Rational rational -> evaluate(rational);
      case DecimalLiteral decimal -> decimal.value();
      case Pi ignored -> pi();
      case E ignored -> e();
      case Addition addition -> apply(addition.left()).add(apply(addition.right()), mathContext);
      case Subtraction subtraction -> apply(subtraction.left()).subtract(apply(subtraction.right()), mathContext);
      case Multiplication multiplication -> apply(multiplication.left()).multiply(apply(multiplication.right()), mathContext);
      case Division division -> apply(division.left()).divide(apply(division.right()), mathContext);
      case Power power -> pow(apply(power.base()), apply(power.exponent()));
      case SquareRoot squareRoot -> apply(squareRoot.argument()).sqrt(mathContext);
      case Log log -> evaluate(log);
      case Absolute absolute -> apply(absolute.argument()).abs();
      case ComplexValue complex -> throw new IllegalArgumentException("Cannot evaluate complex value as a real scalar: " + complex);
    };
  }

  private BigDecimal evaluate(Rational value) {
    return new BigDecimal(value.numerator()).divide(new BigDecimal(value.denominator()), mathContext);
  }

  private BigDecimal evaluate(Log value) {
    var context = extendedContext();
    var argument = apply(value.argument());
    var base = apply(value.base());

    return lnInternal(argument, context).divide(lnInternal(base, context), context).round(mathContext);
  }

  public BigDecimal log10(BigDecimal value) {
    return ln(value).divide(LN10, mathContext);
  }

  @Override
  public BigDecimal sin(BigDecimal value) {
    var context = extendedContext();
    return sinTaylor(reduceAngle(value, context).angle(), context).round(mathContext);
  }

  @Override
  public BigDecimal cos(BigDecimal value) {
    var context = extendedContext();
    var reduced = reduceAngle(value, context);
    var cosine = cosTaylor(reduced.angle(), context);
    return (reduced.cosineSign() < 0 ? cosine.negate() : cosine).round(mathContext);
  }

  private record ReducedAngle(BigDecimal angle, int cosineSign) {}

  private ReducedAngle reduceAngle(BigDecimal value, MathContext context) {
    var pi = PI.round(context);
    var twoPi = pi.multiply(BigDecimal.TWO, context);
    var halfPi = pi.divide(BigDecimal.TWO, context);

    var x = value.remainder(twoPi);
    if (x.compareTo(pi) > 0) {
      x = x.subtract(twoPi, context);
    } else if (x.compareTo(pi.negate()) < 0) {
      x = x.add(twoPi, context);
    }

    int cosineSign = 1;
    if (x.compareTo(halfPi) > 0) {
      x = pi.subtract(x, context);
      cosineSign = -1;
    } else if (x.compareTo(halfPi.negate()) < 0) {
      x = pi.negate().subtract(x, context);
      cosineSign = -1;
    }
    return new ReducedAngle(x, cosineSign);
  }

  private BigDecimal sinTaylor(BigDecimal x, MathContext context) {
    var xSquared = x.multiply(x, context);
    var term = x;
    var sum = x;

    for (long n = 1; ; n++) {
      var denominator = BigDecimal.valueOf(2 * n)
          .multiply(BigDecimal.valueOf(2 * n + 1));

      term = term.multiply(xSquared, context)
          .divide(denominator, context)
          .negate();

      var next = sum.add(term, context);

      if (next.compareTo(sum) == 0) {
        return next;
      }

      sum = next;
    }
  }

  private BigDecimal cosTaylor(BigDecimal x, MathContext context) {
    var xSquared = x.multiply(x, context);
    var term = BigDecimal.ONE;
    var sum = BigDecimal.ONE;

    for (long n = 1; ; n++) {
      var denominator = BigDecimal.valueOf(2 * n - 1)
          .multiply(BigDecimal.valueOf(2 * n));

      term = term.multiply(xSquared, context)
          .divide(denominator, context)
          .negate();

      var next = sum.add(term, context);

      if (next.compareTo(sum) == 0) {
        return next;
      }

      sum = next;
    }
  }

  private BigDecimal atan(BigDecimal value, MathContext context) {

    if (value.signum() == 0) {
      return BigDecimal.ZERO;
    }

    if (value.signum() < 0) {
      return atan(value.negate(), context).negate();
    }

    var one = BigDecimal.ONE;

    if (value.compareTo(one) > 0) {
      return PI.divide(BigDecimal.TWO, context).subtract(atan(one.divide(value, context), context), context);
    }

    if (value.compareTo(one) == 0) {
      return PI.divide(BigDecimal.valueOf(4), context);
    }

    // atan(x) = pi/4 + atan((x-1)/(x+1)).
    // For x > tan(pi/8), reduce to a rapidly converging alternating series.
    var threshold = new BigDecimal("0.41421356237309504880168872420969807856967187537694");
    if (value.compareTo(threshold) > 0) {
      var reduced = value.subtract(one, context).divide(value.add(one, context), context);
      return PI.divide(BigDecimal.valueOf(4), context).add(atan(reduced, context), context);
    }

    var xSquared = value.multiply(value, context);

    var term = value;
    var sum = value;

    for (long denominator = 3, n = 1; ; denominator += 2, n++) {
      term = term.multiply(xSquared, context);

      var addition = term.divide(BigDecimal.valueOf(denominator), context);

      var next = (n & 1) == 1 ? sum.subtract(addition, context) : sum.add(addition, context);

      if (next.compareTo(sum) == 0) {
        return next;
      }

      sum = next;
    }
  }

  @Override
  public BigDecimal atan2(BigDecimal y, BigDecimal x) {

    var context = extendedContext();

    var xSign = x.signum();
    var ySign = y.signum();

    BigDecimal result;

    if (xSign > 0) {
      result = atan(y.divide(x, context), context);
    } else if (xSign < 0 && ySign >= 0) {
      result = atan(y.divide(x, context), context).add(PI, context);
    } else if (xSign < 0) {
      result = atan(y.divide(x, context), context).subtract(PI, context);
    } else if (ySign > 0) {
      result = PI.divide(BigDecimal.TWO, context);
    } else if (ySign < 0) {
      result = PI.divide(BigDecimal.TWO, context).negate();
    } else {
      result = BigDecimal.ZERO;
    }

    return result.round(mathContext);
  }

  private BigDecimal ln(BigDecimal value) {
    var workingContext = new MathContext(mathContext.getPrecision() + 10, mathContext.getRoundingMode());

    return lnInternal(value, workingContext).round(mathContext);
  }

  private BigDecimal lnInternal(BigDecimal value, MathContext context) {

    if (value.signum() <= 0) {
      throw new ArithmeticException("ln is undefined for values <= 0");
    }

    if (value.compareTo(BigDecimal.ONE) == 0) {
      return BigDecimal.ZERO;
    }

    var exponent = value.precision() - value.scale() - 1;
    var mantissa = value.movePointLeft(exponent);
    var lnMantissa = lnNearOne(mantissa, context);
    var exponentPart = LN10.multiply(BigDecimal.valueOf(exponent), context);

    return lnMantissa.add(exponentPart, context);
  }

  private BigDecimal lnNearOne(BigDecimal value, MathContext mc) {
    var one = BigDecimal.ONE;

    var z = value.subtract(one, mc).divide(value.add(one, mc), mc);

    var zSquared = z.multiply(z, mc);

    var term = z;
    var sum = term;

    var n = 3;

    var epsilon = BigDecimal.ONE.scaleByPowerOfTen(-(mc.getPrecision() + 2));

    while (term.abs().compareTo(epsilon) > 0) {
      term = term.multiply(zSquared, mc);

      sum = sum.add(term.divide(BigDecimal.valueOf(n), mc), mc);

      n += 2;
    }

    return sum.multiply(BigDecimal.valueOf(2), mc);
  }

  private BigDecimal exp(BigDecimal value) {
    var workingContext = new MathContext(mathContext.getPrecision() + 10, mathContext.getRoundingMode());

    return expInternal(value, workingContext).round(mathContext);
  }

  private BigDecimal expInternal(BigDecimal value, MathContext context) {

    if (value.signum() == 0) {
      return BigDecimal.ONE;
    }

    if (value.signum() < 0) {
      return BigDecimal.ONE.divide(expInternal(value.negate(), context), context);
    }

    var reduced = value;
    var squarings = 0;

    while (reduced.abs().compareTo(BigDecimal.ONE) > 0) {
      reduced = reduced.divide(BigDecimal.TWO, context);
      squarings++;
    }

    var result = expTaylor(reduced, context);

    for (var i = 0; i < squarings; i++) {
      result = result.multiply(result, context);
    }

    return result;
  }

  private BigDecimal expTaylor(BigDecimal x, MathContext context) {

    var sum = BigDecimal.ONE;
    var term = BigDecimal.ONE;

    for (int n = 1; ; n++) {
      term = term.multiply(x, context).divide(BigDecimal.valueOf(n), context);

      var next = sum.add(term, context);

      if (next.compareTo(sum) == 0) {
        return next;
      }

      sum = next;
    }
  }

  private MathContext extendedContext() {
    return new MathContext(mathContext.getPrecision() + 10, mathContext.getRoundingMode());
  }

  @Override
  public BigDecimal pi() {
    return PI.round(mathContext);
  }

  @Override
  public BigDecimal sqrt(BigDecimal value) {
    return value.sqrt(mathContext);
  }

  @Override
  public double toDouble(Value value) {
    return Objects.requireNonNull(apply(value)).doubleValue();
  }

  @Override
  public double toDouble(BigDecimal value) {
    return value.doubleValue();
  }

  private BigDecimal e() {
    return E.round(mathContext);
  }

  @Override
  public BigDecimal add(BigDecimal left, BigDecimal right) {
    return left.add(right, mathContext);
  }

  @Override
  public BigDecimal subtract(BigDecimal left, BigDecimal right) {
    return left.subtract(right, mathContext);
  }

  @Override
  public BigDecimal negate(BigDecimal value) {
    return value.negate(mathContext);
  }

  @Override
  public BigDecimal square(BigDecimal value) {
    return value.multiply(value, mathContext);
  }

  @Override
  public BigDecimal multiply(BigDecimal left, BigDecimal right) {
    return left.multiply(right, mathContext);
  }

  @Override
  public BigDecimal divide(BigDecimal left, BigDecimal right) {
    return left.divide(right, mathContext);
  }

  @Override
  public BigDecimal hypot(BigDecimal x, BigDecimal y) {
    return x.multiply(x, mathContext).add(y.multiply(y, mathContext), mathContext).sqrt(mathContext);
  }

  @Override
  public BigDecimal one() {
    return BigDecimal.ONE;
  }

  @Override
  public BigDecimal two() {
    return BigDecimal.TWO;
  }

  @Override
  public BigDecimal ten() {
    return BigDecimal.TEN;
  }

  @Override
  public Value toValue(BigDecimal value) {
    return Values.decimal(value);
  }

  @Override
  public BigDecimal pow(BigDecimal a, BigDecimal b) {
    try {
      return a.pow(b.intValueExact(), mathContext);
    } catch (ArithmeticException ignored) {
      return exp(b.multiply(ln(a), mathContext));
    }
  }

  @Override
  public BigDecimal fromInt(int value) {
    return BigDecimal.valueOf(value);
  }

  @Override
  public int compare(BigDecimal left, BigDecimal right) {
    return left.compareTo(right);
  }
}
