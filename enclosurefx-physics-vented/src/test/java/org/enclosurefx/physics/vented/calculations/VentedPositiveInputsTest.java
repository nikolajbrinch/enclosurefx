package org.enclosurefx.physics.vented.calculations;

import static org.enclosurefx.domain.parameter.Parameters.supplied;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.math.MathContext;
import java.util.List;
import java.util.concurrent.Executors;
import org.enclosurefx.domain.driver.LoudspeakerDriver;
import org.enclosurefx.domain.enclosure.EnclosureLosses;
import org.enclosurefx.domain.enclosure.VentedEnclosure;
import org.enclosurefx.domain.loudspeaker.DriverConfigurations;
import org.enclosurefx.domain.loudspeaker.DriverId;
import org.enclosurefx.domain.loudspeaker.DriverSelection;
import org.enclosurefx.domain.loudspeaker.Loudspeaker;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesign;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.quantity.Area;
import org.enclosurefx.domain.quantity.Compliance;
import org.enclosurefx.domain.quantity.ForceFactor;
import org.enclosurefx.domain.quantity.Mass;
import org.enclosurefx.domain.quantity.MechanicalResistance;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Resistance;
import org.enclosurefx.domain.quantity.Voltage;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.domain.signal.Signal;
import org.enclosurefx.domain.port.CircularPortGeometry;
import org.enclosurefx.domain.port.FreeTermination;
import org.enclosurefx.domain.port.FlushTermination;
import org.enclosurefx.domain.port.Port;
import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.kernel.DefaultKernel;
import org.enclosurefx.math.function.BigDecimalEvaluator;
import org.enclosurefx.math.function.DoubleEvaluator;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.test.domain.TestDrivers;
import org.junit.jupiter.api.Test;

/** Regression: invalid specified driver or enclosure-loss values never generate response curves. */
final class VentedPositiveInputsTest {

  @Test
  void rejectsNonPositiveDriverParametersInBothBackends() {
    verifyDriverInputs(new DoubleEvaluator());
    verifyDriverInputs(new BigDecimalEvaluator(MathContext.DECIMAL128));
  }

  private static <T> void verifyDriverInputs(ValueEvaluator<T> evaluator) {
    try (var kernel = new DefaultKernel(Executors.newVirtualThreadPerTaskExecutor())) {
      var orchestrator = VentedParallelCalculationsOrchestratorFactory.create(kernel, evaluator);
      var source = TestDrivers.eighteenSound10NW650Supplied();
      assertNotNull(orchestrator.calculate(design(source, defaultEnclosure())).frequencyResponse());
      for (var value : List.of("0", "-5")) {
        var parameters = source.parameters();
        var invalid = List.of(
            parameters.withFs(supplied(Frequency.hertz(value))),
            parameters.withQes(supplied(QFactor.of(value))),
            parameters.withQms(supplied(QFactor.of(value))),
            parameters.withQts(supplied(QFactor.of(value))),
            parameters.withVas(supplied(Volume.litres(value))),
            parameters.withRe(supplied(Resistance.ohms(value))),
            parameters.withSd(supplied(Area.squareCentimetres(value))),
            parameters.withMms(supplied(Mass.grams(value))),
            parameters.withCms(supplied(Compliance.metresPerNewton(value))),
            parameters.withBl(supplied(ForceFactor.teslaMetres(value))),
            parameters.withRms(supplied(MechanicalResistance.newtonSecondsPerMetre(value))));
        for (var p : invalid) {
          var driver = new LoudspeakerDriver(source.manufacturer(), source.model(), source.active(),
              source.nominalDiameter(), source.nominalImpedance(),
              p, source.limits(), source.characteristics());
          assertNull(orchestrator.calculate(design(driver, defaultEnclosure())).frequencyResponse(),
              "Invalid driver value must not produce response curves: " + value);
        }
      }
    }
  }

  @Test
  void rejectsNonPositiveApplicableLossesInBothBackends() {
    verifyLossInputs(new DoubleEvaluator());
    verifyLossInputs(new BigDecimalEvaluator(MathContext.DECIMAL128));
  }

  private static <T> void verifyLossInputs(ValueEvaluator<T> evaluator) {
    try (var kernel = new DefaultKernel(Executors.newVirtualThreadPerTaskExecutor())) {
      var orchestrator = VentedParallelCalculationsOrchestratorFactory.create(kernel, evaluator);
      var source = TestDrivers.eighteenSound10NW650Supplied();
      assertNotNull(orchestrator.calculate(design(source, defaultEnclosure())).frequencyResponse());
      for (var value : List.of("0", "-5")) {
        var invalidQa = defaultEnclosure().withLosses(defaultEnclosure().losses()
            .withQa(supplied(QFactor.of(value))));
        var invalidQl = defaultEnclosure().withLosses(defaultEnclosure().losses()
            .withQl(supplied(QFactor.of(value))));
        assertNull(orchestrator.calculate(design(source, invalidQa)).frequencyResponse());
        assertNull(orchestrator.calculate(design(source, invalidQl)).frequencyResponse());
        var invalidQp = defaultEnclosure().withQp(supplied(QFactor.of(value)));
        assertNull(orchestrator.calculate(design(source, invalidQp)).frequencyResponse());
      }
    }
  }

  private static VentedEnclosure defaultEnclosure() {
    var losses = new EnclosureLosses(supplied(QFactor.of("70")), supplied(QFactor.of("7")));
    var port = new Port(new CircularPortGeometry(supplied(Length.millimetres("100"))),
        supplied(Length.millimetres("150")), new FreeTermination(), new FlushTermination());
    return new VentedEnclosure(supplied(Volume.litres("30")), losses,
        supplied(Frequency.hertz("60")), port, supplied(QFactor.of("60")));
  }

  private static LoudspeakerDesign design(org.enclosurefx.domain.driver.Driver driver,
      VentedEnclosure enclosure) {
    return new LoudspeakerDesign(LoudspeakerDesignId.create(),
        new Loudspeaker("Positive-input test", enclosure,
            new DriverSelection(DriverId.create(), driver), DriverConfigurations.single()),
        supplied(new Signal(supplied(Voltage.volts("2.83")))), List.of());
  }
}
