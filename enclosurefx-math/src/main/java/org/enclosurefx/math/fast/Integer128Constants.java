package org.enclosurefx.math.fast;

final class Integer128Constants {

  static final int MAX_POWER_OF_TEN = 34;

  private static final Integer128[] POWERS_OF_TEN = new Integer128[MAX_POWER_OF_TEN + 1];

  static {
    POWERS_OF_TEN[0] = Integer128.ONE;

    for (int i = 1; i <= MAX_POWER_OF_TEN; i++) {
      POWERS_OF_TEN[i] = POWERS_OF_TEN[i - 1].multiply(Integer128.TEN);
    }
  }

  private Integer128Constants() {
  }

  static Integer128 powerOfTen(int exponent) {
    if (exponent < 0 || exponent > MAX_POWER_OF_TEN) {
      throw new IllegalArgumentException(
          "Exponent must be between 0 and " + MAX_POWER_OF_TEN
      );
    }

    return POWERS_OF_TEN[exponent];
  }
}
