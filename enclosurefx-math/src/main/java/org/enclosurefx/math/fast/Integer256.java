package org.enclosurefx.math.fast;

public record Integer256(
    long highHigh,
    long highLow,
    long lowHigh,
    long lowLow) {

  public static final Integer256 ZERO =
      new Integer256(0L, 0L, 0L, 0L);

  public static final Integer256 ONE =
      new Integer256(0L, 0L, 0L, 1L);

  /**
   * Sign-extends a signed 128-bit integer to 256 bits.
   */
  public static Integer256 create(Integer128 value) {
    long sign = value.isNegative() ? -1L : 0L;

    return new Integer256(
        sign,
        sign,
        value.high(),
        value.low()
    );
  }

  /**
   * Returns the exact signed 256-bit product of two signed
   * 128-bit integers.
   */
  public static Integer256 multiply(
      Integer128 left,
      Integer128 right) {

    boolean negative =
        left.isNegative() ^ right.isNegative();

    Integer128 a =
        left.isNegative() ? left.negate() : left;

    Integer128 b =
        right.isNegative() ? right.negate() : right;

    Integer256 product =
        multiplyUnsigned(a, b);

    return negative ? product.negate() : product;
  }

  public DivRem divideAndRemainder(Integer128 divisor) {
    if (divisor.isZero()) {
      throw new ArithmeticException("/ by zero");
    }

    if (divisor.isNegative()) {
      throw new IllegalArgumentException(
          "Unsigned divisor must not be negative"
      );
    }

    Integer256 quotient = ZERO;
    Integer128 remainder = Integer128.ZERO;

    for (int bit = 255; bit >= 0; bit--) {
      /*
       * remainder < divisor before each iteration.
       *
       * After shifting in one bit it may require 129 bits, so handle
       * that carry separately rather than silently overflowing
       * Integer128.
       */
      boolean carry = remainder.high() < 0;

      remainder =
          new Integer128(
              (remainder.high() << 1) | (remainder.low() >>> 63),
              (remainder.low() << 1) | (testBit(bit) ? 1L : 0L)
          );

      if (carry || compareUnsigned(remainder, divisor) >= 0) {
        remainder = remainder.subtract(divisor);
        quotient = quotient.setBit(bit);
      }
    }

    return new DivRem(quotient, remainder);
  }

  private boolean testBit(int bit) {
    if (bit < 0 || bit >= 256) {
      throw new IndexOutOfBoundsException();
    }

    if (bit < 64) {
      return ((lowLow >>> bit) & 1L) != 0;
    }

    if (bit < 128) {
      return ((lowHigh >>> (bit - 64)) & 1L) != 0;
    }

    if (bit < 192) {
      return ((highLow >>> (bit - 128)) & 1L) != 0;
    }

    return ((highHigh >>> (bit - 192)) & 1L) != 0;
  }

  private Integer256 setBit(int bit) {
    if (bit < 0 || bit >= 256) {
      throw new IndexOutOfBoundsException();
    }

    if (bit < 64) {
      return new Integer256(
          highHigh,
          highLow,
          lowHigh,
          lowLow | (1L << bit)
      );
    }

    if (bit < 128) {
      return new Integer256(
          highHigh,
          highLow,
          lowHigh | (1L << (bit - 64)),
          lowLow
      );
    }

    if (bit < 192) {
      return new Integer256(
          highHigh,
          highLow | (1L << (bit - 128)),
          lowHigh,
          lowLow
      );
    }

    return new Integer256(
        highHigh | (1L << (bit - 192)),
        highLow,
        lowHigh,
        lowLow
    );
  }

  private static int compareUnsigned(
      Integer128 left,
      Integer128 right) {

    int high =
        Long.compareUnsigned(
            left.high(),
            right.high()
        );

    if (high != 0) {
      return high;
    }

    return Long.compareUnsigned(
        left.low(),
        right.low()
    );
  }

  static Integer256 multiplyUnsigned(
      Integer128 left,
      Integer128 right) {

    long a0 = left.low();
    long a1 = left.high();

    long b0 = right.low();
    long b1 = right.high();

    /*
     *                  a1 a0
     *                × b1 b0
     *                --------
     *
     * Four 64×64 -> 128 partial products:
     *
     * a0*b0
     * a0*b1 << 64
     * a1*b0 << 64
     * a1*b1 << 128
     */

    long p00Low = a0 * b0;
    long p00High = Math.unsignedMultiplyHigh(a0, b0);

    long p01Low = a0 * b1;
    long p01High = Math.unsignedMultiplyHigh(a0, b1);

    long p10Low = a1 * b0;
    long p10High = Math.unsignedMultiplyHigh(a1, b0);

    long p11Low = a1 * b1;
    long p11High = Math.unsignedMultiplyHigh(a1, b1);

    long w0 = p00Low;

    /*
     * word 1 =
     * p00High + p01Low + p10Low
     */
    long w1 = p00High;

    long previous = w1;
    w1 += p01Low;
    long carry1 =
        Long.compareUnsigned(w1, previous) < 0 ? 1L : 0L;

    previous = w1;
    w1 += p10Low;
    long carry2 =
        Long.compareUnsigned(w1, previous) < 0 ? 1L : 0L;

    /*
     * word 2 =
     * p01High + p10High + p11Low
     * + carries from word 1
     */
    long w2 = p01High;
    long carryToW3 = 0L;

    previous = w2;
    w2 += p10High;
    if (Long.compareUnsigned(w2, previous) < 0) {
      carryToW3++;
    }

    previous = w2;
    w2 += p11Low;
    if (Long.compareUnsigned(w2, previous) < 0) {
      carryToW3++;
    }

    previous = w2;
    w2 += carry1;
    if (Long.compareUnsigned(w2, previous) < 0) {
      carryToW3++;
    }

    previous = w2;
    w2 += carry2;
    if (Long.compareUnsigned(w2, previous) < 0) {
      carryToW3++;
    }

    long w3 =
        p11High + carryToW3;

    return new Integer256(
        w3,
        w2,
        w1,
        w0
    );
  }

  /** Adds signed 256-bit values, rejecting signed overflow. */
  public Integer256 add(Integer256 other) {
    long w0 = lowLow + other.lowLow;
    long carry = Long.compareUnsigned(w0, lowLow) < 0 ? 1L : 0L;

    long intermediate = lowHigh + other.lowHigh;
    long carryFromOperands = Long.compareUnsigned(intermediate, lowHigh) < 0 ? 1L : 0L;
    long w1 = intermediate + carry;
    carry = carryFromOperands + (Long.compareUnsigned(w1, intermediate) < 0 ? 1L : 0L);

    intermediate = highLow + other.highLow;
    carryFromOperands = Long.compareUnsigned(intermediate, highLow) < 0 ? 1L : 0L;
    long w2 = intermediate + carry;
    carry = carryFromOperands + (Long.compareUnsigned(w2, intermediate) < 0 ? 1L : 0L);

    long w3 = highHigh + other.highHigh + carry;
    var result = new Integer256(w3, w2, w1, w0);

    if (isNegative() == other.isNegative() && result.isNegative() != isNegative()) {
      throw new ArithmeticException("Integer256 overflow");
    }
    return result;
  }

  public Integer256 subtract(Integer256 other) {
    return add(other.negate());
  }

  public Integer256 negate() {
    long w0 = ~lowLow + 1L;
    long carry = w0 == 0L ? 1L : 0L;

    long w1 = ~lowHigh + carry;
    carry = carry != 0L && w1 == 0L ? 1L : 0L;

    long w2 = ~highLow + carry;
    carry = carry != 0L && w2 == 0L ? 1L : 0L;

    long w3 = ~highHigh + carry;

    return new Integer256(
        w3,
        w2,
        w1,
        w0
    );
  }

  public int compareTo(Integer256 other) {
    int comparison = Long.compare(highHigh, other.highHigh);
    if (comparison != 0) {
      return comparison;
    }
    comparison = Long.compareUnsigned(highLow, other.highLow);
    if (comparison != 0) {
      return comparison;
    }
    comparison = Long.compareUnsigned(lowHigh, other.lowHigh);
    return comparison != 0
        ? comparison
        : Long.compareUnsigned(lowLow, other.lowLow);
  }

  public boolean isZero() {
    return highHigh == 0L
        && highLow == 0L
        && lowHigh == 0L
        && lowLow == 0L;
  }

  public boolean isNegative() {
    return highHigh < 0L;
  }

  public boolean isOdd() {
    return (lowLow & 1L) != 0;
  }

  public Integer256 increment() {
    long newLowLow = lowLow + 1;

    long carry0 =
        Long.compareUnsigned(newLowLow, lowLow) < 0
            ? 1L
            : 0L;

    long newLowHigh = lowHigh + carry0;

    long carry1 =
        carry0 != 0
            && Long.compareUnsigned(newLowHigh, lowHigh) < 0
            ? 1L
            : 0L;

    long newHighLow = highLow + carry1;

    long carry2 =
        carry1 != 0
            && Long.compareUnsigned(newHighLow, highLow) < 0
            ? 1L
            : 0L;

    long newHighHigh = highHigh + carry2;

    return new Integer256(
        newHighHigh,
        newHighLow,
        newLowHigh,
        newLowLow
    );
  }

  public Integer128 toSignedInteger128() {
    long sign = lowHigh < 0 ? -1L : 0L;
    if (highHigh != sign || highLow != sign) {
      throw new ArithmeticException("Integer128 overflow");
    }
    return new Integer128(lowHigh, lowLow);
  }

  public Integer128 toInteger128Magnitude() {
    if (highHigh != 0L || highLow != 0L) {
      throw new ArithmeticException("Integer128 overflow");
    }

    return new Integer128(
        lowHigh,
        lowLow
    );
  }

  public record DivRem(Integer256 quotient, Integer128 remainder) { }
}
