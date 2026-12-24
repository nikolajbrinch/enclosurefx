package org.enclosurefx.driver.persistence.v1.mappers.math;

import java.math.BigInteger;
import org.enclosurefx.math.Absolute;
import org.enclosurefx.math.Addition;
import org.enclosurefx.math.ComplexValue;
import org.enclosurefx.math.DecimalLiteral;
import org.enclosurefx.math.Division;
import org.enclosurefx.math.E;
import org.enclosurefx.math.Log;
import org.enclosurefx.math.Multiplication;
import org.enclosurefx.math.Pi;
import org.enclosurefx.math.Power;
import org.enclosurefx.math.Rational;
import org.enclosurefx.math.SquareRoot;
import org.enclosurefx.math.Subtraction;
import org.enclosurefx.math.Value;
import org.enclosurefx.driver.persistence.v1.documents.math.AbsoluteDocument;
import org.enclosurefx.driver.persistence.v1.documents.math.AdditionDocument;
import org.enclosurefx.driver.persistence.v1.documents.math.ComplexValueDocument;
import org.enclosurefx.driver.persistence.v1.documents.math.DecimalLiteralDocument;
import org.enclosurefx.driver.persistence.v1.documents.math.DivisionDocument;
import org.enclosurefx.driver.persistence.v1.documents.math.EDocument;
import org.enclosurefx.driver.persistence.v1.documents.math.LogDocument;
import org.enclosurefx.driver.persistence.v1.documents.math.MultiplicationDocument;
import org.enclosurefx.driver.persistence.v1.documents.math.PiDocument;
import org.enclosurefx.driver.persistence.v1.documents.math.PowerDocument;
import org.enclosurefx.driver.persistence.v1.documents.math.RationalDocument;
import org.enclosurefx.driver.persistence.v1.documents.math.SquareRootDocument;
import org.enclosurefx.driver.persistence.v1.documents.math.SubtractionDocument;
import org.enclosurefx.driver.persistence.v1.documents.math.ValueDocument;

public final class ValueDocumentMapper {

  public ValueDocument toDocument(Value value) {
    return switch (value) {
      case Rational rational -> new RationalDocument(rational.numerator().toString(), rational.denominator().toString());
      case DecimalLiteral decimal -> new DecimalLiteralDocument(decimal.value().toPlainString());
      case Pi ignored -> new PiDocument();
      case E ignored -> new EDocument();
      case Addition addition -> new AdditionDocument(toDocument(addition.left()), toDocument(addition.right()));
      case Subtraction subtraction -> new SubtractionDocument(toDocument(subtraction.left()), toDocument(subtraction.right()));
      case Multiplication multiplication ->
          new MultiplicationDocument(toDocument(multiplication.left()), toDocument(multiplication.right()));
      case Division division -> new DivisionDocument(toDocument(division.left()), toDocument(division.right()));
      case Power power -> new PowerDocument(toDocument(power.base()), toDocument(power.exponent()));
      case SquareRoot squareRoot -> new SquareRootDocument(toDocument(squareRoot.argument()));
      case Log log -> new LogDocument(toDocument(log.argument()), toDocument(log.base()));
      case Absolute absolute -> new AbsoluteDocument(toDocument(absolute.argument()));
      case ComplexValue complexValue -> new ComplexValueDocument(toDocument(complexValue.real()), toDocument(complexValue.imaginary()));
    };
  }

  public Value toDomain(ValueDocument document) {
    return switch (document) {
      case RationalDocument rational -> new Rational(new BigInteger(rational.numerator()), new BigInteger(rational.denominator()));
      case DecimalLiteralDocument decimal -> DecimalLiteral.of(decimal.value());
      case PiDocument ignored -> Pi.INSTANCE;
      case EDocument ignored -> E.INSTANCE;
      case AdditionDocument addition -> new Addition(toDomain(addition.left()), toDomain(addition.right()));
      case SubtractionDocument subtraction -> new Subtraction(toDomain(subtraction.left()), toDomain(subtraction.right()));
      case MultiplicationDocument multiplication -> new Multiplication(toDomain(multiplication.left()), toDomain(multiplication.right()));
      case DivisionDocument division -> new Division(toDomain(division.numerator()), toDomain(division.denominator()));
      case PowerDocument power -> new Power(toDomain(power.base()), toDomain(power.exponent()));
      case SquareRootDocument squareRoot -> new SquareRoot(toDomain(squareRoot.argument()));
      case LogDocument log -> new Log(toDomain(log.argument()), toDomain(log.base()));
      case AbsoluteDocument absolute -> new Absolute(toDomain(absolute.argument()));
      case ComplexValueDocument complexValueDocument ->
          new ComplexValue(toDomain(complexValueDocument.real()), toDomain(complexValueDocument.imaginary()));
    };
  }
}
