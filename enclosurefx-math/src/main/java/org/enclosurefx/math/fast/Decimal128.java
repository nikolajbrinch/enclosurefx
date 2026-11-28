package org.enclosurefx.math.fast;

import java.math.RoundingMode;
import java.util.Objects;

public record Decimal128(Integer128 unscaled, int scale) implements FastDecimal<Decimal128> {

  public static final int DEFAULT_SCALE = 20;
  public static final int PRECISION = 34;
  public static final int MAX_SCALE = Decimal128Constants.MAX_SCALE;

  public static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_EVEN;

  public static final Decimal128 ZERO = new Decimal128(Integer128.ZERO, 0);
  public static final Decimal128 ONE = new Decimal128(Integer128.ONE, 0);
  public static final Decimal128 TWO = new Decimal128(Integer128.TWO, 0);
  public static final Decimal128 TEN = new Decimal128(new Integer128(0L, 10L), 0);

  public Decimal128 {
    Objects.requireNonNull(unscaled);
    if (scale < 0 || scale > MAX_SCALE) {
      throw new IllegalArgumentException("Decimal128 scale must be between 0 and " + MAX_SCALE);
    }
  }

  public static Decimal128 create(String value) {
    return create(value, DEFAULT_SCALE);
  }

  public static Decimal128 create(String value, int scale) {
    return parse(value, scale);
  }

  public static Decimal128 create(long value, int scale) {
    return create(Long.toString(value), scale);
  }

  @Override
  public Decimal128 add(Decimal128 other) {
    Objects.requireNonNull(other);

    if (scale == other.scale) {
      return new Decimal128(checkedAdd(unscaled, other.unscaled), scale);
    }

    if (scale > other.scale) {
      int difference = scale - other.scale;

      return new Decimal128(checkedAdd(unscaled, scaleUp(other.unscaled, difference)), scale);
    }

    int difference = other.scale - scale;

    return new Decimal128(checkedAdd(scaleUp(unscaled, difference), other.unscaled), other.scale);
  }

  @Override
  public Decimal128 subtract(Decimal128 other) {
    Objects.requireNonNull(other);

    if (scale == other.scale) {
      return new Decimal128(checkedSubtract(unscaled, other.unscaled), scale);
    }

    if (scale > other.scale) {
      int difference = scale - other.scale;

      return new Decimal128(checkedSubtract(unscaled, scaleUp(other.unscaled, difference)), scale);
    }

    int difference = other.scale - scale;

    return new Decimal128(checkedSubtract(scaleUp(unscaled, difference), other.unscaled), other.scale);
  }

  @Override
  public Decimal128 multiply(Decimal128 other) {
    Objects.requireNonNull(other);

    boolean negative = isNegative() != other.isNegative();

    Integer128 left = magnitude(unscaled);
    Integer128 right = magnitude(other.unscaled);
    Integer256 product = Integer256.multiplyUnsigned(left, right);
    Integer128 divisor = Integer128Constants.powerOfTen(other.scale);
    Integer256.DivRem divRem = product.divideAndRemainder(divisor);
    Integer256 quotient = divRem.quotient();
    Integer128 remainder = divRem.remainder();
    Integer128 complement = divisor.subtract(remainder);

    int halfComparison = Integer128.compareUnsigned(remainder, complement);
    boolean roundUp = halfComparison > 0 || (halfComparison == 0 && quotient.isOdd());
    if (roundUp) {
      quotient = quotient.increment();
    }

    Integer128 result = quotient.toInteger128Magnitude();

    if (negative) {
      if (!result.isNegative()) {
        result = result.negate();
      }
    } else if (result.isNegative()) {
      throw new ArithmeticException("Decimal128 overflow");
    }

    return new Decimal128(result, scale);
  }

  /**
   * Computes a*b+c with a signed 256-bit intermediate and exactly one
   * HALF_EVEN rounding to the input scale. Intended for Horner evaluation.
   */
  public static Decimal128 fma(Decimal128 a, Decimal128 b, Decimal128 c) {
    Objects.requireNonNull(a);
    Objects.requireNonNull(b);
    Objects.requireNonNull(c);
    int workingScale = a.scale;
    if (b.scale != workingScale || c.scale != workingScale) {
      throw new IllegalArgumentException("Fused Decimal128 operations require matching scales");
    }

    Integer256 product = Integer256.multiply(a.unscaled, b.unscaled);
    Integer256 addend = Integer256.multiply(c.unscaled,
        Integer128Constants.powerOfTen(workingScale));
    return fromWideProduct(product.add(addend), workingScale);
  }

  /**
   * Computes a*b + c*d with one final HALF_EVEN rounding step.
   * All four inputs must use the same scale. Intermediate products and their
   * sum are retained as signed Integer256 values until the final conversion.
   */
  public static Decimal128 productSum(Decimal128 a, Decimal128 b,
      Decimal128 c, Decimal128 d) {
    return fusedProducts(a, b, c, d, false);
  }

  /**
   * Computes a*b - c*d with one final HALF_EVEN rounding step.
   */
  public static Decimal128 productDifference(Decimal128 a, Decimal128 b,
      Decimal128 c, Decimal128 d) {
    return fusedProducts(a, b, c, d, true);
  }

  private static Decimal128 fusedProducts(Decimal128 a, Decimal128 b,
      Decimal128 c, Decimal128 d, boolean subtract) {
    Objects.requireNonNull(a);
    Objects.requireNonNull(b);
    Objects.requireNonNull(c);
    Objects.requireNonNull(d);

    int workingScale = a.scale;
    if (b.scale != workingScale || c.scale != workingScale || d.scale != workingScale) {
      throw new IllegalArgumentException("Fused Decimal128 products require matching scales");
    }

    Integer256 first = Integer256.multiply(a.unscaled, b.unscaled);
    Integer256 second = Integer256.multiply(c.unscaled, d.unscaled);
    Integer256 exact = subtract ? first.subtract(second) : first.add(second);
    return fromWideProduct(exact, workingScale);
  }

  private static Decimal128 fromWideProduct(Integer256 exact, int workingScale) {
    boolean negative = exact.isNegative();
    Integer256 magnitude = negative ? exact.negate() : exact;

    Integer128 divisor = Integer128Constants.powerOfTen(workingScale);
    Integer256.DivRem division = magnitude.divideAndRemainder(divisor);
    Integer256 quotient = division.quotient();
    Integer128 remainder = division.remainder();
    Integer128 complement = divisor.subtract(remainder);

    int halfComparison = Integer128.compareUnsigned(remainder, complement);
    if (halfComparison > 0 || (halfComparison == 0 && quotient.isOdd())) {
      quotient = quotient.increment();
    }

    Integer256 signedResult = negative ? quotient.negate() : quotient;
    return new Decimal128(signedResult.toSignedInteger128(), workingScale);
  }

  @Override
  public Decimal128 divide(Decimal128 other) {
    Objects.requireNonNull(other);

    if (other.isZero()) {
      throw new ArithmeticException("/ by zero");
    }

    boolean negative = isNegative() != other.isNegative();
    Integer128 dividend = magnitude(unscaled);
    Integer128 divisor = magnitude(other.unscaled);
    Integer256 numerator = Integer256.multiplyUnsigned(dividend, Integer128Constants.powerOfTen(other.scale));
    Integer256.DivRem divRem = numerator.divideAndRemainder(divisor);
    Integer256 quotient = divRem.quotient();
    Integer128 remainder = divRem.remainder();
    Integer128 complement = divisor.subtract(remainder);
    int halfComparison = Integer128.compareUnsigned(remainder, complement);
    boolean roundUp = halfComparison > 0 || (halfComparison == 0 && quotient.isOdd());
    if (roundUp) {
      quotient = quotient.increment();
    }
    Integer128 result = quotient.toInteger128Magnitude();
    if (negative) {
      if (!result.isNegative()) {
        result = result.negate();
      }
    } else if (result.isNegative()) {
      throw new ArithmeticException("Decimal128 overflow");
    }

    return new Decimal128(result, scale);
  }

  @Override
  public Decimal128 negate() {
    if (unscaled.equals(Integer128.MIN_VALUE)) {
      throw new ArithmeticException("Decimal128 overflow");
    }
    return new Decimal128(unscaled.negate(), scale);
  }

  @Override
  public Decimal128 abs() {
    return isNegative() ? negate() : this;
  }

  @Override
  public Decimal128 pow(int exponent) {
    if (exponent < 0) {
      throw new ArithmeticException("Negative exponent");
    }

    if (exponent == 0) {
      return create(1, scale);
    }

    Decimal128 result = create(1, scale);

    Decimal128 base = this;
    int power = exponent;

    while (power > 0) {
      if ((power & 1) != 0) {
        result = result.multiply(base);
      }

      power >>>= 1;

      if (power != 0) {
        base = base.multiply(base);
      }
    }

    return result;
  }

  public static Decimal128 pi(int scale) {
    return Decimal128Constants.pi(scale);
  }

  public static Decimal128 e(int scale) {
    return Decimal128Constants.e(scale);
  }

  @Override
  public Decimal128 pow(Decimal128 exponent) {
    Objects.requireNonNull(exponent);

    Integer128 divisor = Integer128Constants.powerOfTen(exponent.scale);

    Integer128 integerPart = exponent.unscaled.divide(divisor);

    Integer128 remainder = exponent.unscaled.subtract(integerPart.multiply(divisor));

    if (!remainder.isZero()) {
      if (isZero() || isNegative()) {
        throw new ArithmeticException("Non-integer power requires positive base");
      }

      int resultScale = scale;
      int workingScale = Math.min(MAX_SCALE, resultScale + 10);

      Decimal128 base = withScale(workingScale);

      Decimal128 power = exponent.withScale(workingScale);

      return base.ln().multiply(power).exp().withScale(resultScale);
    }

    long value = integerPart.low();

    if (integerPart.high() != (value < 0 ? -1L : 0L) || value < Integer.MIN_VALUE || value > Integer.MAX_VALUE) {
      throw new ArithmeticException("Exponent out of int range");
    }

    return pow((int) value);
  }

  @Override
  public Decimal128 sqrt() {
    return root(2);
  }

  @Override
  public Decimal128 root(int degree) {
    if (degree == 0) {
      throw new ArithmeticException("Zeroth root is undefined");
    }

    if (isZero()) {
      if (degree < 0) {
        throw new ArithmeticException("Negative root of zero");
      }
      return new Decimal128(Integer128.ZERO, scale);
    }

    if (degree < 0) {
      return create(1, scale).divide(root(Math.negateExact(degree)));
    }

    boolean negative = isNegative();

    if (negative && (degree & 1) == 0) {
      throw new ArithmeticException("Even root of negative value");
    }

    Decimal128 value = negative ? negate() : this;

    Decimal128 n = create(degree, scale);
    Decimal128 nMinusOne = create(degree - 1L, scale);

    Decimal128 epsilon = Decimal128Constants.epsilon(scale);

    /*
     * Newton:
     *
     * x[k+1] =
     *
     * ((n - 1) * x[k] + a / x[k]^(n - 1)) / n
     */
    Decimal128 x = value.compareTo(create(1, scale)) > 0 ? value : create(1, scale);

    while (true) {
      Decimal128 next = nMinusOne.multiply(x).add(value.divide(x.pow(degree - 1))).divide(n);

      Decimal128 difference = next.subtract(x).abs();

      if (difference.isZero() || difference.compareTo(epsilon) <= 0) {
        return negative ? next.negate() : next;
      }

      x = next;
    }
  }

  @Override
  public Decimal128 ln() {
    int resultScale = scale;
    int workingScale = Math.min(MAX_SCALE, resultScale + 10);

    if (workingScale == resultScale) {
      return lnInternal();
    }

    return withScale(workingScale).lnInternal().withScale(resultScale);
  }

  private Decimal128 lnInternal() {
    if (isZero() || isNegative()) {
      throw new ArithmeticException("ln is only defined for positive values");
    }

    Decimal128 one = create("1", scale);

    if (compareTo(one) == 0) {
      return new Decimal128(Integer128.ZERO, scale);
    }

    // For 0 < x < 1, normalize upward instead of calculating 1/x.
    // The reciprocal can overflow fixed-range Decimal128 even when ln(x)
    // itself is representable: ln(x) = ln(2^n * x) - n * ln(2).
    if (compareTo(one) < 0) {
      Decimal128 normalized = this;
      Decimal128 two = create(2, scale);
      int shifts = 0;

      while (normalized.compareTo(one) < 0) {
        normalized = normalized.multiply(two);
        shifts++;
      }

      Decimal128 correction = Decimal128Constants.ln2(scale)
          .multiply(create(shifts, scale));
      return normalized.lnInternal().subtract(correction);
    }

    Decimal128 x = this;
    Decimal128 epsilon = Decimal128Constants.epsilon(scale);

    /*
     * Bring x tæt på 1.
     *
     * ln(x) = 2 * ln(sqrt(x))
     *
     * Jo tættere x er på 1, jo hurtigere konvergerer
     * atanh-serien nedenfor.
     */
    Decimal128 upper = create("1.1", scale);
    int reductions = 0;

    while (x.compareTo(upper) > 0) {
      x = x.sqrt();
      reductions++;
    }

    /*
     * ln(x) =
     *
     *        z^3   z^5   z^7
     * 2(z + --- + --- + --- + ...)
     *         3     5     7
     *
     * hvor
     *
     *     x - 1
     * z = -----
     *     x + 1
     */
    Decimal128 z = x.subtract(one).divide(x.add(one));

    Decimal128 zSquared = z.multiply(z);

    Decimal128 term = z;
    Decimal128 sum = z;

    long denominator = 3;

    while (true) {
      term = term.multiply(zSquared);

      Decimal128 addition = term.divide(create(denominator, scale));

      if (addition.isZero() || addition.abs().compareTo(epsilon) <= 0) {
        break;
      }

      sum = sum.add(addition);
      denominator += 2;
    }

    Decimal128 result = sum.multiply(create(2, scale));

    /*
     * Vi tog sqrt() reductions gange:
     * ln(original) = ln(reduced) * 2^reductions
     */
    for (int i = 0; i < reductions; i++) {
      result = result.multiply(create(2, scale));
    }

    return result;
  }

  @Override
  public Decimal128 log10() {
    if (isZero() || isNegative()) {
      throw new ArithmeticException("log10 is only defined for positive values");
    }

    return ln().divide(Decimal128Constants.ln10(scale));
  }

  @Override
  public Decimal128 log(Decimal128 base) {
    Objects.requireNonNull(base);

    Decimal128 zero = new Decimal128(Integer128.ZERO, scale);

    Decimal128 one = create(1, scale);

    if (isZero() || isNegative()) {
      throw new ArithmeticException("Logarithm is only defined for positive values");
    }

    if (base.compareTo(zero) <= 0) {
      throw new ArithmeticException("Logarithm base must be positive");
    }

    if (base.compareTo(one) == 0) {
      throw new ArithmeticException("Logarithm base cannot be 1");
    }

    return ln().divide(base.ln());
  }

  @Override
  public Decimal128 exp() {
    int resultScale = scale;
    int workingScale = Math.min(MAX_SCALE, resultScale + 10);

    if (workingScale == resultScale) {
      return expInternal();
    }

    return withScale(workingScale).expInternal().withScale(resultScale);
  }

  private Decimal128 expInternal() {
    if (isZero()) {
      return create(1, scale);
    }

    Decimal128 one = create(1, scale);
    Decimal128 epsilon = Decimal128Constants.epsilon(scale);

    Decimal128 term = one;
    Decimal128 sum = one;

    int n = 1;

    while (true) {
      term = term.multiply(this).divide(create(n, scale));

      if (term.isZero() || term.abs().compareTo(epsilon) <= 0) {
        break;
      }

      sum = sum.add(term);
      n++;
    }

    return sum;
  }

  @Override
  public Decimal128 atan() {
    int resultScale = scale;
    int workingScale = Math.min(MAX_SCALE, resultScale + 10);

    if (workingScale == resultScale) {
      return atanInternal();
    }

    return withScale(workingScale).atanInternal().withScale(resultScale);
  }

  @Override
  public Decimal128 atan2(Decimal128 y) {
    int resultScale = scale;
    int workingScale = Math.min(MAX_SCALE, resultScale + 10);

    if (workingScale == resultScale) {
      return atan2Internal(y);
    }

    return withScale(workingScale).atan2Internal(y.withScale(workingScale)).withScale(resultScale);
  }

  private Decimal128 atan2Internal(Decimal128 y) {
    var zero = Decimal128.create(0, scale);
    var two = Decimal128.create(2, scale);
    var pi = Decimal128.pi(scale);

    var xSign = compareTo(zero);
    var ySign = y.compareTo(zero);

    if (xSign != 0) {
      // Avoid y/x overflow when |y| > |x|: use the reciprocal ratio,
      // whose magnitude is at most one, and reconstruct the quadrant.
      // Compare unsigned magnitudes directly: abs(MIN_VALUE) is not
      // representable as a signed Integer128.
      if (Integer128.compareUnsigned(magnitude(y.unscaled), magnitude(unscaled)) > 0) {
        Decimal128 halfPi = pi.divide(two);
        Decimal128 angle = this.divide(y).atanInternal();
        return ySign > 0 ? halfPi.subtract(angle) : halfPi.negate().subtract(angle);
      }
      Decimal128 angle = y.divide(this).atanInternal();
      if (xSign > 0) {
        return angle;
      }
      return ySign >= 0 ? angle.add(pi) : angle.subtract(pi);
    }

    if (ySign > 0) {
      return pi.divide(two);
    }

    if (ySign < 0) {
      return pi.divide(two).negate();
    }

    return zero;
  }

  public Decimal128 hypot(Decimal128 y) {
    return multiply(this).add(y.multiply(y)).sqrt();
  }

  private Decimal128 atanInternal() {
    if (isZero()) {
      return new Decimal128(Integer128.ZERO, scale);
    }

    if (isNegative()) {
      return negate().atanInternal().negate();
    }

    Decimal128 one = create(1, scale);
    Decimal128 pi = Decimal128Constants.pi(scale);

    if (compareTo(one) > 0) {
      return pi.divide(create(2, scale)).subtract(one.divide(this).atanInternal());
    }

    if (compareTo(one) == 0) {
      return pi.divide(create(4, scale));
    }

    // Above tan(pi/8), transform around pi/4.  This bounds the
    // alternating-series argument by tan(pi/8), avoiding near-unity stalls.
    Decimal128 threshold = create("0.4142135623730950488016887242097", scale);
    if (compareTo(threshold) > 0) {
      Decimal128 reduced = subtract(one).divide(add(one));
      return pi.divide(create(4, scale)).add(reduced.atanSeries());
    }

    return atanSeries();
  }

  private Decimal128 atanSeries() {
    Decimal128 epsilon = Decimal128Constants.epsilon(scale);

    Decimal128 xSquared = multiply(this);

    Decimal128 term = this;
    Decimal128 sum = this;

    long denominator = 3;
    boolean subtract = true;

    while (true) {
      term = term.multiply(xSquared);

      Decimal128 addition = term.divide(create(denominator, scale));

      // atanInternal's pi/4 argument reduction can pass a negative
      // argument to this series. Convergence depends on magnitude,
      // not sign: a negative term must not terminate the series.
      if (addition.isZero() || addition.abs().compareTo(epsilon) <= 0) {
        break;
      }

      sum = subtract ? sum.subtract(addition) : sum.add(addition);

      subtract = !subtract;
      denominator += 2;
    }

    return sum;
  }

  @Override
  public boolean isZero() {
    return unscaled.isZero();
  }

  @Override
  public boolean isNegative() {
    return unscaled.isNegative();
  }

  private static Integer128 magnitude(Integer128 value) {
    return value.isNegative() ? value.negate() : value;
  }

  @Override
  public int compareTo(Decimal128 other) {
    Objects.requireNonNull(other);

    if (scale == other.scale) {
      return unscaled.compareTo(other.unscaled);
    }

    if (scale > other.scale) {
      return Integer256.create(unscaled).compareTo(
          Integer256.multiply(other.unscaled, Integer128Constants.powerOfTen(scale - other.scale)));
    }

    return Integer256.multiply(unscaled, Integer128Constants.powerOfTen(other.scale - scale))
        .compareTo(Integer256.create(other.unscaled));
  }

  @Override
  public String toPlainString() {
    String value = unscaled.toPlainString();

    if (scale == 0) {
      return value;
    }

    boolean negative = value.charAt(0) == '-';
    String digits = negative ? value.substring(1) : value;

    int point = digits.length() - scale;

    String result;

    if (point > 0) {
      result = digits.substring(0, point) + "." + digits.substring(point);
    } else {
      result = "0." + "0".repeat(-point) + digits;
    }

    return negative ? "-" + result : result;
  }

  public Decimal128 withScale(int newScale) {
    if (newScale == scale) {
      return this;
    }

    if (newScale > scale) {
      return new Decimal128(scaleUp(unscaled, newScale - scale), newScale);
    }

    return create(toPlainString(), newScale);
  }

  private static Integer128 checkedAdd(Integer128 left, Integer128 right) {
    Integer128 result = left.add(right);
    if (left.isNegative() == right.isNegative()
        && result.isNegative() != left.isNegative()) {
      throw new ArithmeticException("Decimal128 overflow");
    }
    return result;
  }

  private static Integer128 checkedSubtract(Integer128 left, Integer128 right) {
    Integer128 result = left.subtract(right);
    if (left.isNegative() != right.isNegative()
        && result.isNegative() != left.isNegative()) {
      throw new ArithmeticException("Decimal128 overflow");
    }
    return result;
  }

  private static Integer128 checkedIntegerMultiply(Integer128 left, Integer128 right) {
    Integer256 wide = Integer256.multiply(left, right);
    long sign = wide.lowHigh() < 0 ? -1L : 0L;
    if (wide.highHigh() != sign || wide.highLow() != sign) {
      throw new ArithmeticException("Decimal128 overflow");
    }
    return new Integer128(wide.lowHigh(), wide.lowLow());
  }

  private static Integer128 scaleUp(Integer128 value, int places) {
    return checkedIntegerMultiply(value, Integer128Constants.powerOfTen(places));
  }

  private static Decimal128 parse(String value, int scale) {
    if (value == null) {
      throw new NullPointerException("value");
    }

    String s = value.trim();

    if (s.isEmpty()) {
      throw new NumberFormatException("Empty value");
    }

    boolean negative = false;
    int index = 0;

    char first = s.charAt(0);

    if (first == '-') {
      negative = true;
      index++;
    } else if (first == '+') {
      index++;
    }

    StringBuilder digits = new StringBuilder();
    int inputScale = 0;
    boolean decimalPointSeen = false;

    for (; index < s.length(); index++) {
      char c = s.charAt(index);

      if (c == '.') {
        if (decimalPointSeen) {
          throw new NumberFormatException("Multiple decimal points: " + value);
        }

        decimalPointSeen = true;
        continue;
      }

      if (c < '0' || c > '9') {
        throw new NumberFormatException("Invalid decimal: " + value);
      }

      digits.append(c);

      if (decimalPointSeen) {
        inputScale++;
      }
    }

    if (digits.isEmpty()) {
      throw new NumberFormatException("No digits: " + value);
    }

    boolean roundUp = false;

    if (inputScale > scale) {
      int discardedDigits = inputScale - scale;
      int keepLength = digits.length() - discardedDigits;

      char firstDiscarded = digits.charAt(keepLength);

      if (firstDiscarded > '5') {
        roundUp = true;
      } else if (firstDiscarded == '5') {
        boolean nonZeroTail = false;

        for (int i = keepLength + 1; i < digits.length(); i++) {
          if (digits.charAt(i) != '0') {
            nonZeroTail = true;
            break;
          }
        }

        if (nonZeroTail) {
          roundUp = true;
        } else {
          int lastKeptDigit = keepLength == 0 ? 0 : digits.charAt(keepLength - 1) - '0';

          roundUp = (lastKeptDigit & 1) != 0;
        }
      }

      digits.setLength(keepLength);
      inputScale = scale;
    }

    // Accumulate negative values directly so MIN_VALUE remains representable.
    Integer128 unscaled = digits.isEmpty() ? Integer128.ZERO : parseInteger(digits, negative);

    if (roundUp) {
      unscaled = negative
          ? checkedSubtract(unscaled, Integer128.ONE)
          : checkedAdd(unscaled, Integer128.ONE);
    }

    if (inputScale < scale) {
      unscaled = scaleUp(unscaled, scale - inputScale);
    }

    return new Decimal128(unscaled, scale);
  }

  private static Integer128 parseInteger(CharSequence digits, boolean negative) {
    Integer128 result = Integer128.ZERO;
    for (int i = 0; i < digits.length(); i++) {
      int digit = digits.charAt(i) - '0';
      result = checkedIntegerMultiply(result, Integer128.TEN);
      result = negative
          ? checkedSubtract(result, Integer128.create(digit))
          : checkedAdd(result, Integer128.create(digit));
    }
    return result;
  }
}
