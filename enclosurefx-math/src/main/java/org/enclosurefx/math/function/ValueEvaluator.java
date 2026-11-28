package org.enclosurefx.math.function;

import java.util.function.Function;
import org.enclosurefx.math.Value;

public interface ValueEvaluator<T> extends Function<Value, T> {

  T add(T left, T right);

  T subtract(T left, T right);

  T negate(T value);

  T square(T value);

  T multiply(T left, T right);

  /**
   * Fused implementations may retain extra intermediate precision before
   * rounding. The default preserves existing arithmetic for other backends.
   */
  default T productSum(T a, T b, T c, T d) {
    return add(multiply(a, b), multiply(c, d));
  }

  default T productDifference(T a, T b, T c, T d) {
    return subtract(multiply(a, b), multiply(c, d));
  }

  T divide(T left, T right);

  /**
   * Whether squared complex denominator terms can be formed without fixed
   * range overflow. Fixed-width decimal and binary floating point should
   * retain scaled division; arbitrary-range decimal can use direct division,
   * which avoids rounding the Smith ratio before forming the denominator.
   */
  default boolean supportsUnscaledComplexDivision() {
    return false;
  }

  T hypot(T x, T y);

  T one();

  T two();

  T ten();

  Value toValue(T value);

  T pow(T a, T b);

  T fromInt(int i);

  int compare(T left, T right);

  T log10(T value);

  T sin(T value);

  T cos(T value);

  T atan2(T y, T x);

  T pi();

  T sqrt(T value);

  double toDouble(Value value);

  double toDouble(T value);
}
