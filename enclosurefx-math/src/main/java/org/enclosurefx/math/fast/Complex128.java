package org.enclosurefx.math.fast;

public record Complex128(Decimal128 real, Decimal128 imaginary) implements FastComplex<Decimal128, Complex128> {


  @Override
  public Complex128 add(Complex128 other) {
    return new Complex128(real.add(other.real()), imaginary.add(other.imaginary()));
  }

  @Override
  public Complex128 subtract(Complex128 other) {
    return new Complex128(real.subtract(other.real()), imaginary.subtract(other.imaginary()));
  }

  @Override
  public Complex128 multiply(Complex128 other) {
    Decimal128 ac = real.multiply(other.real());
    Decimal128 bd = imaginary.multiply(other.imaginary());
    Decimal128 ad = real.multiply(other.imaginary());
    Decimal128 bc = imaginary.multiply(other.real());

    return new Complex128(ac.subtract(bd), ad.add(bc)
    );
  }

  @Override
  public Complex128 divide(Complex128 other) {
    Decimal128 c2 = other.real().multiply(other.real());
    Decimal128 d2 = other.imaginary().multiply(other.imaginary());

    Decimal128 denominator = c2.add(d2);

    if (denominator.isZero()) {
      throw new ArithmeticException("/ by zero");
    }

    Decimal128 realPart =
        real.multiply(other.real())
            .add(imaginary.multiply(other.imaginary()))
            .divide(denominator);

    Decimal128 imaginaryPart =
        imaginary.multiply(other.real())
            .subtract(real.multiply(other.imaginary()))
            .divide(denominator);

    return new Complex128(realPart, imaginaryPart);
  }

  @Override
  public Complex128 negate() {
    return new Complex128(real.negate(), imaginary.negate());
  }

  @Override
  public Complex128 conjugate() {
    return new Complex128(real, imaginary.negate());
  }

  @Override
  public Decimal128 abs() {
    return real.multiply(real).add(imaginary.multiply(imaginary)).sqrt();
  }

  @Override
  public boolean isZero() {
    return real.isZero() && imaginary.isZero();
  }
}
