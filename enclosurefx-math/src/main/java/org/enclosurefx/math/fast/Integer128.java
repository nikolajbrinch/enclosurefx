package org.enclosurefx.math.fast;

public record Integer128(long high, long low) implements FastInteger<Integer128> {

  public static final Integer128 ZERO = new Integer128(0L, 0L);
  public static final Integer128 ONE = new Integer128(0L, 1L);
  public static final Integer128 TWO = new Integer128(0L, 2L);
  public static final Integer128 TEN = new Integer128(0L, 10L);
  public static final Integer128 MINUS_ONE = new Integer128(-1L, -1L);
  public static final Integer128 MIN_VALUE = new Integer128(Long.MIN_VALUE, 0L);
  public static final Integer128 MAX_VALUE = new Integer128(Long.MAX_VALUE, -1L);

  public static Integer128 create(long value) {
    return new Integer128(value < 0 ? -1L : 0L, value);
  }

  public static Integer128 create(String value) {
    return parse(value);
  }

  private static Integer128 unsignedDivide(Integer128 dividend, Integer128 divisor) {
    if (divisor.isZero()) {
      throw new ArithmeticException("/ by zero");
    }

    if (compareUnsigned(dividend, divisor) < 0) {
      return ZERO;
    }

    Integer128 quotient = ZERO;
    Integer128 remainder = ZERO;

    for (int bit = 127; bit >= 0; bit--) {
      remainder = remainder.shiftLeftOne();

      if (dividend.testBit(bit)) {
        remainder = new Integer128(
            remainder.high(),
            remainder.low() | 1L
        );
      }

      if (compareUnsigned(remainder, divisor) >= 0) {
        remainder = remainder.subtract(divisor);
        quotient = quotient.setBit(bit);
      }
    }

    return quotient;
  }

  private static DivRem unsignedDivideAndRemainder(Integer128 dividend, Integer128 divisor) {

    if (divisor.isZero()) {
      throw new ArithmeticException("/ by zero");
    }

    Integer128 quotient = ZERO;
    Integer128 remainder = ZERO;

    for (int bit = 127; bit >= 0; bit--) {
      remainder = remainder.shiftLeftOne();

      if (dividend.testBit(bit)) {
        remainder = new Integer128(
            remainder.high(),
            remainder.low() | 1L
        );
      }

      if (compareUnsigned(remainder, divisor) >= 0) {
        remainder = remainder.subtract(divisor);
        quotient = quotient.setBit(bit);
      }
    }
    return new DivRem(quotient, remainder);
  }

  static int compareUnsigned(Integer128 a, Integer128 b) {
    int highCompare = Long.compareUnsigned(a.high(), b.high());

    if (highCompare != 0) {
      return highCompare;
    }

    return Long.compareUnsigned(a.low(), b.low());
  }

  private static Integer128 parse(String value) {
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

    if (index == s.length()) {
      throw new NumberFormatException("No digits: " + value);
    }

    Integer128 result = ZERO;

    for (; index < s.length(); index++) {
      char c = s.charAt(index);

      if (c < '0' || c > '9') {
        throw new NumberFormatException("Invalid integer: " + value);
      }

      int digit = c - '0';

      result = result
          .multiply(TEN)
          .add(create(digit));
    }

    return negative ? result.negate() : result;
  }

  @Override
  public Integer128 add(Integer128 other) {
    long resultLow = low + other.low();
    long carry = Long.compareUnsigned(resultLow, low) < 0 ? 1L : 0L;
    long resultHigh = high + other.high() + carry;

    return new Integer128(resultHigh, resultLow);
  }

  @Override
  public Integer128 subtract(Integer128 other) {
    long borrow = Long.compareUnsigned(low, other.low()) < 0 ? 1L : 0L;
    long resultLow = low - other.low();
    long resultHigh = high - other.high() - borrow;

    return new Integer128(resultHigh, resultLow);
  }

  @Override
  public Integer128 multiply(Integer128 other) {
    long resultLow = low * other.low();
    long resultHigh =
        Math.unsignedMultiplyHigh(low, other.low())
            + high * other.low()
            + low * other.high();

    return new Integer128(resultHigh, resultLow);
  }

  @Override
  public Integer128 divide(Integer128 divisor) {
    if (divisor.isZero()) {
      throw new ArithmeticException("/ by zero");
    }

    boolean resultNegative =
        isNegative() ^ divisor.isNegative();

    Integer128 a = isNegative()
        ? negate()
        : this;

    Integer128 b = divisor.isNegative()
        ? divisor.negate()
        : divisor;

    Integer128 q = unsignedDivide(a, b);

    return resultNegative ? q.negate() : q;
  }

  @Override
  public Integer128 abs() {
    return isNegative() ? negate() : this;
  }

  @Override
  public Integer128 negate() {
    long newLow = ~low + 1;
    long carry = newLow == 0 ? 1L : 0L;
    long newHigh = ~high + carry;

    return new Integer128(newHigh, newLow);
  }

  @Override
  public Integer128 pow(int exponent) {
    if (exponent < 0) {
      throw new ArithmeticException("Negative exponent");
    }

    Integer128 result = ONE;
    Integer128 base = this;
    int exp = exponent;

    while (exp != 0) {
      if ((exp & 1) != 0) {
        result = result.multiply(base);
      }

      exp >>>= 1;

      if (exp != 0) {
        base = base.multiply(base);
      }
    }

    return result;
  }

  @Override
  public Integer128 pow(Integer128 exponent) {
    if (exponent.isNegative()) {
      throw new ArithmeticException("Negative exponent");
    }

    Integer128 result = ONE;
    Integer128 base = this;
    Integer128 exp = exponent;

    while (!exp.isZero()) {
      if (exp.testBit(0)) {
        result = result.multiply(base);
      }

      exp = exp.shiftRightOne();

      if (!exp.isZero()) {
        base = base.multiply(base);
      }
    }

    return result;
  }

  @Override
  public int compareTo(Integer128 other) {
    int highComparison =
        Long.compare(high, other.high());

    if (highComparison != 0) {
      return highComparison;
    }

    return Long.compareUnsigned(low, other.low());
  }

  private Integer128 shiftLeftOne() {
    long newHigh = (high << 1) | (low >>> 63);
    long newLow = low << 1;

    return new Integer128(newHigh, newLow);
  }

  private Integer128 shiftRightOne() {
    long newLow = (low >>> 1) | (high << 63);
    long newHigh = high >>> 1;

    return new Integer128(newHigh, newLow);
  }

  private Integer128 setBit(int bit) {
    if (bit < 0 || bit >= 128) {
      throw new IndexOutOfBoundsException();
    }

    if (bit < 64) {
      return new Integer128(high, low | (1L << bit));
    }

    return new Integer128(high | (1L << (bit - 64)), low);
  }

  private boolean testBit(int bit) {
    if (bit < 0 || bit >= 128) {
      throw new IndexOutOfBoundsException();
    }

    if (bit < 64) {
      return ((low >>> bit) & 1L) != 0;
    }

    return ((high >>> (bit - 64)) & 1L) != 0;
  }

  @Override
  public boolean isZero() {
    return high == 0L && low == 0L;
  }

  @Override
  public boolean isNegative() {
    return high < 0L;
  }

  public String toPlainString() {
    if (isZero()) {
      return "0";
    }

    boolean negative = isNegative();
    Integer128 value = negative ? negate() : this;

    StringBuilder result = new StringBuilder();

    while (!value.isZero()) {
      DivRem divRem =
          unsignedDivideAndRemainder(
              value,
              TEN
          );

      result.append(
          (char) ('0' + (int) divRem.remainder().low())
      );

      value = divRem.quotient();
    }

    if (negative) {
      result.append('-');
    }

    return result.reverse().toString();
  }

  private record DivRem(Integer128 quotient, Integer128 remainder) { }
}
