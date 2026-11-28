package org.enclosurefx.math.function;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.enclosurefx.math.Absolute;
import org.enclosurefx.math.Pi;
import org.enclosurefx.math.Rational;
import org.junit.jupiter.api.Test;

class ValueSimplifierTest {

  private final ValueSimplifier simplifier =
      new ValueSimplifier();

  @Test
  void simplifiesRationalAddition() {
    var expression =
        Rational.of(1, 2)
            .add(
                Rational.of(1, 4)
            );

    var result =
        simplifier.apply(expression);

    assertEquals(
        Rational.of(3, 4),
        result
    );
  }

  @Test
  void simplifiesRationalMultiplication() {
    var expression =
        Rational.of(2, 3)
            .multiply(
                Rational.of(3, 4)
            );

    var result =
        simplifier.apply(expression);

    assertEquals(
        Rational.of(1, 2),
        result
    );
  }

  @Test
  void simplifiesRationalDivision() {
    var expression =
        Rational.of(2, 3)
            .divide(
                Rational.of(4, 5)
            );

    var result =
        simplifier.apply(expression);

    assertEquals(
        Rational.of(5, 6),
        result
    );
  }

  @Test
  void simplifiesAdditionWithZeroOnLeft() {
    var expression =
        Rational.ZERO
            .add(
                Rational.of(7)
            );

    var result =
        simplifier.apply(expression);

    assertEquals(
        Rational.of(7),
        result
    );
  }

  @Test
  void simplifiesAdditionWithZeroOnRight() {
    var expression =
        Rational.of(7)
            .add(
                Rational.ZERO
            );

    var result =
        simplifier.apply(expression);

    assertEquals(
        Rational.of(7),
        result
    );
  }

  @Test
  void simplifiesMultiplicationByOneOnLeft() {
    var expression =
        Rational.ONE
            .multiply(
                Rational.of(7)
            );

    var result =
        simplifier.apply(expression);

    assertEquals(
        Rational.of(7),
        result
    );
  }

  @Test
  void simplifiesMultiplicationByOneOnRight() {
    var expression =
        Rational.of(7)
            .multiply(
                Rational.ONE
            );

    var result =
        simplifier.apply(expression);

    assertEquals(
        Rational.of(7),
        result
    );
  }

  @Test
  void simplifiesMultiplicationByZero() {
    var expression =
        Rational.of(999)
            .multiply(
                Rational.ZERO
            );

    var result =
        simplifier.apply(expression);

    assertEquals(
        Rational.ZERO,
        result
    );
  }

  @Test
  void simplifiesDivisionByOne() {
    var expression =
        Rational.of(7)
            .divide(
                Rational.ONE
            );

    var result =
        simplifier.apply(expression);

    assertEquals(
        Rational.of(7),
        result
    );
  }

  @Test
  void simplifiesZeroDividedByValue() {
    var expression =
        Rational.ZERO
            .divide(
                Rational.of(7)
            );

    var result =
        simplifier.apply(expression);

    assertEquals(
        Rational.ZERO,
        result
    );
  }

  @Test
  void simplifiesAbsoluteRational() {
    var expression =
        new Absolute(
            Rational.of(-7, 3)
        );

    var result =
        simplifier.apply(expression);

    assertEquals(
        Rational.of(7, 3),
        result
    );
  }

  @Test
  void recursivelySimplifiesExpression() {
    var expression =
        Rational.of(2, 4)
            .multiply(
                Rational.ZERO
                    .add(
                        Rational.of(6, 3)
                    )
            );

    var result =
        simplifier.apply(expression);

    assertEquals(
        Rational.ONE,
        result
    );
  }

  @Test
  void rationalArithmeticRemainsExact() {
    var expression =
        Rational.of(1, 3)
            .multiply(3);

    var result =
        simplifier.apply(expression);

    assertEquals(
        Rational.ONE,
        result
    );
  }

  @Test
  void doesNotEvaluatePi() {
    var expression =
        Rational.of(2)
            .multiply(Pi.INSTANCE);

    var result =
        simplifier.apply(expression);

    assertEquals(
        expression,
        result
    );
  }

  @Test
  void leavesAbsoluteOfNonRationalAsExpression() {
    var expression =
        Pi.INSTANCE.abs();

    var result =
        simplifier.apply(expression);

    assertEquals(
        expression,
        result
    );
  }
}
