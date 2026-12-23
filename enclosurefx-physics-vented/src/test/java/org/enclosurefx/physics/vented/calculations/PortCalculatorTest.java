package org.enclosurefx.physics.vented.calculations;

import static org.enclosurefx.domain.parameter.Parameters.supplied;
import static org.enclosurefx.test.math.TestMath.EVALUATOR;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.enclosurefx.domain.port.FlushTermination;
import org.enclosurefx.domain.port.EndCorrectionCoefficient;
import org.enclosurefx.domain.port.UserDefinedTermination;
import org.enclosurefx.domain.port.CircularPortGeometry;
import org.enclosurefx.domain.port.FreeTermination;
import org.enclosurefx.domain.port.Port;
import org.enclosurefx.domain.port.RectangularPortGeometry;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.domain.quantity.Velocity;
import org.enclosurefx.domain.quantity.Volume;
import org.junit.jupiter.api.Test;

class PortCalculatorTest {

  private final PortCalculator calculator =
      new PortCalculator();

  @Test
  void negativeRequiredLengthIsPreservedForDiagnosticsAndCanBecomePositive() {
    var port = new Port(
        new CircularPortGeometry(supplied(Length.millimetres("100"))),
        supplied(Length.millimetres("150")),
        new FreeTermination(), new FlushTermination());
    var volume = Volume.litres("60");
    var speed = Velocity.metresPerSecond("343");

    var impossible = calculator.requiredPhysicalLength(
        port, volume, Frequency.hertz("180"), speed).orElseThrow();
    assertTrue(EVALUATOR.apply(impossible.metres()).signum() < 0,
        "An impossible port is a negative calculated length, not a missing value");

    var possible = calculator.requiredPhysicalLength(
        port, volume, Frequency.hertz("35"), speed).orElseThrow();
    assertTrue(EVALUATOR.apply(possible.metres()).signum() > 0);
  }

  @Test
  void userDefinedTotalCoefficientGivesSameLengthRegardlessOfDistribution() {
    var diameter = new CircularPortGeometry(supplied(Length.millimetres("93.73021315815206")));
    var left = new Port(diameter, supplied(Length.millimetres("148")),
        new UserDefinedTermination(EndCorrectionCoefficient.of("0.84882")),
        new UserDefinedTermination(EndCorrectionCoefficient.of("0")));
    var split = new Port(diameter, supplied(Length.millimetres("148")),
        new UserDefinedTermination(EndCorrectionCoefficient.of("0.42441")),
        new UserDefinedTermination(EndCorrectionCoefficient.of("0.42441")));

    var tuningLeft = calculator.tuningFrequency(left, Volume.litres("26"),
        Velocity.metresPerSecond("343")).orElseThrow();
    var tuningSplit = calculator.tuningFrequency(split, Volume.litres("26"),
        Velocity.metresPerSecond("343")).orElseThrow();

    org.junit.jupiter.api.Assertions.assertEquals(
        0, EVALUATOR.apply(tuningLeft.hertz())
            .compareTo(EVALUATOR.apply(tuningSplit.hertz())));
  }

  @Test
  void freeAndFlushTerminationsHaveDifferentPhysicalPortLengths() {
    var geometry = new CircularPortGeometry(supplied(Length.millimetres("93.73")));
    var free = new Port(geometry, supplied(Length.millimetres("148")),
        new FreeTermination(), new FreeTermination());
    var mixed = new Port(geometry, supplied(Length.millimetres("148")),
        new FreeTermination(), new FlushTermination());
    var flush = new Port(geometry, supplied(Length.millimetres("148")),
        new FlushTermination(), new FlushTermination());

    var volume = Volume.litres("26");
    var target = Frequency.hertz("59");
    var sound = Velocity.metresPerSecond("343");
    var freeLength = EVALUATOR.apply(calculator.requiredPhysicalLength(
        free, volume, target, sound).orElseThrow().metres());
    var mixedLength = EVALUATOR.apply(calculator.requiredPhysicalLength(
        mixed, volume, target, sound).orElseThrow().metres());
    var flushLength = EVALUATOR.apply(calculator.requiredPhysicalLength(
        flush, volume, target, sound).orElseThrow().metres());

    assertTrue(freeLength.compareTo(mixedLength) > 0);
    assertTrue(mixedLength.compareTo(flushLength) > 0);
  }

  @Test
  void calculatesTuningFromPort() {
    var port = new Port(
        new RectangularPortGeometry(
            supplied(Length.millimetres("286")),
            supplied(Length.millimetres("40"))
        ),
        supplied(Length.millimetres("228")),
        new FreeTermination(),
        new FlushTermination()
    );

    var tuning = calculator.tuningFrequency(
        port,
        Volume.litres("28.47"),
        Velocity.metresPerSecond("343")
    );

    assertTrue(
        EVALUATOR.apply(tuning.map(Frequency::hertz).orElseThrow())
            .signum() > 0
    );
  }

  @Test
  void calculatesRequiredPhysicalLengthForTargetTuning() {
    var port = new Port(
        new RectangularPortGeometry(
            supplied(Length.millimetres("286")),
            supplied(Length.millimetres("40"))
        ),
        supplied(Length.millimetres("228")),
        new FreeTermination(),
        new FlushTermination()
    );

    var length = calculator.requiredPhysicalLength(
        port,
        Volume.litres("28.47"),
        Frequency.hertz("62.536869383905807889"),
        Velocity.metresPerSecond("343")
    );

    assertTrue(
        EVALUATOR.apply(length.map(Length::metres).orElseThrow())
            .signum() > 0
    );
  }
}
