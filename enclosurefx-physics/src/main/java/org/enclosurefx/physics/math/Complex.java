package org.enclosurefx.physics.math;

public record Complex<T>(T real, T imaginary) {

  public static <T> Complex<T> complex(T real, T imaginary) {
    return new Complex<>(real, imaginary);
  }

}
