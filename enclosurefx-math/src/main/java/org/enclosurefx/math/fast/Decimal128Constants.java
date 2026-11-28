package org.enclosurefx.math.fast;

class Decimal128Constants {

  public static final int MAX_SCALE = 34;

  private static final String LN10_STRING = "2.30258509299404568401799145468436420760110148862877";
  private static final String PI_STRING = "3.14159265358979323846264338327950288419716939937510";
  private static final String E_STRING = "2.71828182845904523536028747135266249775724709369995";
  private static final String LN2_STRING = "0.69314718055994530941723212145817656807550013436026";

  private static final Decimal128[] LN10 = new Decimal128[MAX_SCALE + 1];
  private static final Decimal128[] EPSILON = new Decimal128[MAX_SCALE + 1];
  private static final Decimal128[] PI = new Decimal128[MAX_SCALE + 1];
  private static final Decimal128[] E = new Decimal128[MAX_SCALE + 1];
  private static final Decimal128[] LN2 = new Decimal128[MAX_SCALE + 1];

  static {
    for (int scale = 0; scale <= MAX_SCALE; scale++) {
      EPSILON[scale] = new Decimal128(Integer128.ONE, scale);
      PI[scale] = Decimal128.create(PI_STRING, scale);
      E[scale] = Decimal128.create(E_STRING, scale);
      LN10[scale] = Decimal128.create(LN10_STRING, scale);
      LN2[scale] = Decimal128.create(LN2_STRING, scale);
    }
  }

  private Decimal128Constants() {
  }

  static Decimal128 epsilon(int scale) {
    checkScale(scale);
    return EPSILON[scale];
  }

  static Decimal128 ln10(int scale) {
    checkScale(scale);
    return LN10[scale];
  }

  static Decimal128 pi(int scale) {
    checkScale(scale);
    return PI[scale];
  }

  static Decimal128 e(int scale) {
    checkScale(scale);
    return E[scale];
  }

  static Decimal128 ln2(int scale) {
    checkScale(scale);
    return LN2[scale];
  }

  private static void checkScale(int scale) {
    if (scale < 0 || scale > MAX_SCALE) {
      throw new IllegalArgumentException(
          "Scale must be between 0 and " + MAX_SCALE
      );
    }
  }
}
