package org.enclosurefx.math;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import org.junit.jupiter.api.Test;

class ValueTest {

  @Test
  void addBuildsAdditionExpression() {
    Value left = Rational.of(1);
    Value right = Rational.of(2);

    var expression = left.add(right);

    var addition =
        assertInstanceOf(Addition.class, expression);

    assertEquals(left, addition.left());
    assertEquals(right, addition.right());
  }

  @Test
  void subtractBuildsSubtractionExpression() {
    Value left = Rational.of(3);
    Value right = Rational.of(2);

    var expression = left.subtract(right);

    var subtraction =
        assertInstanceOf(Subtraction.class, expression);

    assertEquals(left, subtraction.left());
    assertEquals(right, subtraction.right());
  }

  @Test
  void multiplyBuildsMultiplicationExpression() {
    Value expression =
        Rational.of(2)
            .multiply(Pi.INSTANCE);

    var multiplication =
        assertInstanceOf(
            Multiplication.class,
            expression
        );

    assertEquals(
        Rational.of(2),
        multiplication.left()
    );

    assertEquals(
        Pi.INSTANCE,
        multiplication.right()
    );
  }

  @Test
  void divideBuildsDivisionExpression() {
    Value numerator = Rational.of(4);
    Value denominator = Rational.of(2);

    var expression =
        numerator.divide(denominator);

    var division =
        assertInstanceOf(
            Division.class,
            expression
        );

    assertEquals(
        numerator,
        division.left()
    );

    assertEquals(
        denominator,
        division.right()
    );
  }

  @Test
  void multiplyByLongBuildsRationalOperand() {
    var expression =
        Pi.INSTANCE.multiply(2);

    var multiplication =
        assertInstanceOf(
            Multiplication.class,
            expression
        );

    assertEquals(
        Pi.INSTANCE,
        multiplication.left()
    );

    assertEquals(
        Rational.of(2),
        multiplication.right()
    );
  }

  @Test
  void divideByLongBuildsRationalDenominator() {
    var expression =
        Pi.INSTANCE.divide(2);

    var division =
        assertInstanceOf(
            Division.class,
            expression
        );

    assertEquals(
        Pi.INSTANCE,
        division.left()
    );

    assertEquals(
        Rational.of(2),
        division.right()
    );
  }

  @Test
  void reciprocalBuildsDivisionWithOneAsNumerator() {
    Value source = Rational.of(7);

    var expression =
        source.reciprocal();

    var division =
        assertInstanceOf(
            Division.class,
            expression
        );

    assertEquals(
        Rational.ONE,
        division.left()
    );

    assertEquals(
        source,
        division.right()
    );
  }

  @Test
  void absBuildsAbsoluteExpression() {
    Value source = Rational.of(-7);

    var expression =
        source.abs();

    var absolute =
        assertInstanceOf(
            Absolute.class,
            expression
        );

    assertEquals(
        source,
        absolute.argument()
    );
  }

  @Test
  void sqrtBuildsSquareRootExpression() {
    Value source = Rational.of(2);

    var expression =
        source.sqrt();

    var squareRoot =
        assertInstanceOf(
            SquareRoot.class,
            expression
        );

    assertEquals(
        source,
        squareRoot.argument()
    );
  }

  @Test
  void powBuildsPowerExpression() {
    Value base = Rational.of(3);
    Value exponent = Rational.of(4);

    var expression =
        base.pow(exponent);

    var power =
        assertInstanceOf(
            Power.class,
            expression
        );

    assertEquals(base, power.base());
    assertEquals(exponent, power.exponent());
  }

  @Test
  void powLongBuildsRationalExponent() {
    Value source = Rational.of(3);

    var expression =
        source.pow(2);

    var power =
        assertInstanceOf(
            Power.class,
            expression
        );

    assertEquals(
        source,
        power.base()
    );

    assertEquals(
        Rational.of(2),
        power.exponent()
    );
  }

  @Test
  void logBuildsLogExpression() {
    Value argument = Rational.of(100);
    Value base = Rational.of(10);

    var expression =
        argument.log(base);

    var log =
        assertInstanceOf(
            Log.class,
            expression
        );

    assertEquals(argument, log.argument());
    assertEquals(base, log.base());
  }

  @Test
  void lnUsesEAsBase() {
    Value argument = Rational.of(5);

    var expression =
        argument.ln();

    var log =
        assertInstanceOf(
            Log.class,
            expression
        );

    assertEquals(argument, log.argument());
    assertEquals(E.INSTANCE, log.base());
  }

  @Test
  void log10UsesTenAsBase() {
    Value argument = Rational.of(100);

    var expression =
        argument.log10();

    var log =
        assertInstanceOf(
            Log.class,
            expression
        );

    assertEquals(argument, log.argument());
    assertEquals(Rational.of(10), log.base());
  }
}
