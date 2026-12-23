package org.enclosurefx.application.transition;

import static org.enclosurefx.domain.parameter.Parameters.calculated;
import static org.enclosurefx.domain.parameter.Parameters.missing;
import static org.enclosurefx.domain.parameter.Parameters.supplied;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.enclosurefx.application.command.*;
import org.enclosurefx.application.design.DesignDefaults;
import org.enclosurefx.application.design.LoudspeakerDesignFactory;
import org.enclosurefx.domain.enclosure.VentedEnclosure;
import org.enclosurefx.domain.parameter.CalculatedValue;
import org.enclosurefx.domain.parameter.MissingValue;
import org.enclosurefx.domain.parameter.SuppliedValue;
import org.enclosurefx.domain.port.CircularPortGeometry;
import org.enclosurefx.domain.port.Port;
import org.enclosurefx.domain.port.FlushTermination;
import org.enclosurefx.domain.port.FreeTermination;
import org.enclosurefx.domain.port.EndCorrectionCoefficient;
import org.enclosurefx.domain.port.UserDefinedTermination;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.domain.quantity.Volume;
import org.junit.jupiter.api.Test;

class ModelTransformerTest {
  private final ModelTransformer transformer = ModelTransformer.standard();

  private org.enclosurefx.domain.loudspeaker.LoudspeakerDesign design() {
    var design = LoudspeakerDesignFactory.create("Speaker");
    var vented = new VentedEnclosure(
        supplied(Volume.litres("30")),
        DesignDefaults.enclosureLosses(),
        missing(),
        Port.emptyCircular().withGeometry(
            new CircularPortGeometry(supplied(Length.millimetres("90")))),
        DesignDefaults.qp());
    return design.withLoudspeaker(design.loudspeaker().withEnclosure(vented));
  }

  private VentedEnclosure vented(org.enclosurefx.domain.loudspeaker.LoudspeakerDesign design) {
    return (VentedEnclosure) design.loudspeaker().enclosure();
  }

  @Test
  void impossibleTargetKeepsCalculatedNegativeLengthUntilRetuned() {
    var d = design();
    d = transformer.transform(new UpdateEnclosureVolumeCommand(
        d.id(), supplied(Volume.litres("60"))), d);
    d = transformer.transform(new UpdatePortDiameterCommand(
        d.id(), supplied(Length.millimetres("100"))), d);

    d = transformer.transform(new UpdateTuningCommand(
        d.id(), supplied(Frequency.hertz("180"))), d);
    assertInstanceOf(CalculatedValue.class, vented(d).port().length());
    assertTrue(org.enclosurefx.test.math.TestMath.EVALUATOR.apply(
        vented(d).port().length().value().metres()).signum() < 0);

    d = transformer.transform(new UpdateTuningCommand(
        d.id(), supplied(Frequency.hertz("35"))), d);
    assertInstanceOf(CalculatedValue.class, vented(d).port().length());
    assertTrue(org.enclosurefx.test.math.TestMath.EVALUATOR.apply(
        vented(d).port().length().value().metres()).signum() > 0);
  }

  @Test
  void explicitPortLengthReplacesPreviouslySuppliedTuning() {
    var d = design();
    d = transformer.transform(new UpdateTuningCommand(d.id(), supplied(Frequency.hertz("60"))), d);
    assertInstanceOf(SuppliedValue.class, vented(d).tuning());
    d = transformer.transform(new UpdatePortLengthCommand(d.id(), supplied(Length.millimetres("200"))), d);
    assertInstanceOf(SuppliedValue.class, vented(d).port().length());
    assertInstanceOf(CalculatedValue.class, vented(d).tuning());
  }

  @Test
  void indirectChangesPreserveSuppliedTuning() {
    var d = design();
    d = transformer.transform(new UpdateTuningCommand(d.id(), supplied(Frequency.hertz("60"))), d);
    var lengthBefore = vented(d).port().length();
    d = transformer.transform(new UpdateEnclosureVolumeCommand(d.id(), supplied(Volume.litres("40"))), d);
    assertEquals(supplied(Frequency.hertz("60")), vented(d).tuning());
    assertInstanceOf(CalculatedValue.class, vented(d).port().length());
    assertNotEquals(lengthBefore, vented(d).port().length());
    var lengthAfterVolume = vented(d).port().length();
    d = transformer.transform(new UpdatePortDiameterCommand(d.id(), supplied(Length.millimetres("100"))), d);
    assertEquals(supplied(Frequency.hertz("60")), vented(d).tuning());
    assertNotEquals(lengthAfterVolume, vented(d).port().length());
  }

  @Test
  void indirectChangesPreserveSuppliedLength() {
    var d = design();
    d = transformer.transform(new UpdatePortLengthCommand(d.id(), supplied(Length.millimetres("200"))), d);
    var initialTuning = vented(d).tuning();
    d = transformer.transform(new UpdateEnclosureVolumeCommand(d.id(), supplied(Volume.litres("40"))), d);
    assertEquals(supplied(Length.millimetres("200")), vented(d).port().length());
    assertInstanceOf(CalculatedValue.class, vented(d).tuning());
    assertNotEquals(initialTuning, vented(d).tuning());
  }

  @Test
  void missingGeometryInvalidatesDerivedTuning() {
    var d = design();
    d = transformer.transform(new UpdatePortLengthCommand(d.id(), supplied(Length.millimetres("200"))), d);
    d = transformer.transform(new UpdatePortGeometryCommand(d.id(),
        UpdatePortGeometryCommand.Type.RECTANGULAR), d);
    assertEquals(supplied(Length.millimetres("200")), vented(d).port().length());
    assertInstanceOf(MissingValue.class, vented(d).tuning());
  }

  @Test
  void unchangedCommandsReturnSameDesignInstance() {
    var d = design();
    assertSame(d, transformer.transform(
        new UpdateEnclosureVolumeCommand(d.id(), vented(d).netVolume()), d));
    assertSame(d, transformer.transform(
        new UpdatePortDiameterCommand(d.id(),
            ((CircularPortGeometry) vented(d).port().geometry()).diameter()), d));
  }

  @Test
  void strategyRegistrationRejectsDuplicates() {
    ModelTransformationStrategy<UpdateTuningCommand> strategy = new ModelTransformationStrategy<>() {
      public Class<UpdateTuningCommand> commandType() { return UpdateTuningCommand.class; }
      public org.enclosurefx.domain.loudspeaker.LoudspeakerDesign transform(
          UpdateTuningCommand command,
          org.enclosurefx.domain.loudspeaker.LoudspeakerDesign design) { return design; }
    };
    assertThrows(IllegalArgumentException.class,
        () -> new ModelTransformer(List.of(strategy, strategy)));
  }

  @Test
  void supportsAlternativeStrategyForSameCommandThroughConfiguration() {
    ModelTransformationStrategy<UpdateTuningCommand> custom = new ModelTransformationStrategy<>() {
      public Class<UpdateTuningCommand> commandType() { return UpdateTuningCommand.class; }
      public org.enclosurefx.domain.loudspeaker.LoudspeakerDesign transform(
          UpdateTuningCommand command,
          org.enclosurefx.domain.loudspeaker.LoudspeakerDesign design) { return design; }
    };
    var d = design();
    assertSame(d, new ModelTransformer(List.of(custom)).transform(
        new UpdateTuningCommand(d.id(), supplied(Frequency.hertz("60"))), d));
  }
  @Test
  void inletAndOutletDropdownPreserveDerivedFbAndRecalculateLength() {
    var d = design();
    var original = vented(d);
    // Legacy/imported state with both values calculated.
    // Start with non-default terminations so both dropdown commands
    // change the acoustic end correction (defaults are Free/Flush).
    var calculatedState = original
        .withTuning(calculated(Frequency.hertz("59")))
        .withPort(original.port()
            .withInletTermination(new FlushTermination())
            .withOutletTermination(new FreeTermination())
            .withLength(calculated(Length.millimetres("150"))));
    d = d.withLoudspeaker(d.loudspeaker().withEnclosure(calculatedState));

    d = transformer.transform(new UpdatePortInletTerminationCommand(d.id(), new FreeTermination()), d);
    assertInstanceOf(CalculatedValue.class, vented(d).tuning());
    assertEquals(Frequency.hertz("59"), vented(d).tuning().value());
    assertInstanceOf(CalculatedValue.class, vented(d).port().length());

    var afterInlet = vented(d).port().length();
    d = transformer.transform(new UpdatePortOutletTerminationCommand(d.id(), new FlushTermination()), d);
    assertEquals(Frequency.hertz("59"), vented(d).tuning().value());
    assertInstanceOf(CalculatedValue.class, vented(d).port().length());
    assertNotEquals(afterInlet, vented(d).port().length());
  }

  @Test
  void userDefinedEndCorrectionChangePreservesDerivedTuning() {
    var d = design();
    var original = vented(d);
    var port = original.port()
        .withInletTermination(new UserDefinedTermination(EndCorrectionCoefficient.of("0.4")));
    var state = original.withTuning(calculated(Frequency.hertz("59")))
        .withPort(port.withLength(calculated(Length.millimetres("150"))));
    d = d.withLoudspeaker(d.loudspeaker().withEnclosure(state));
    d = transformer.transform(new UpdatePortInletEndCorrectionCommand(
        d.id(), EndCorrectionCoefficient.of("0.5")), d);
    assertEquals(Frequency.hertz("59"), vented(d).tuning().value());
    assertInstanceOf(CalculatedValue.class, vented(d).port().length());
  }

  @Test
  void indirectEditWithNoAuthoritativeParameterClearsStaleCalculatedValues() {
    var d = design();
    var original = vented(d);
    var inconsistent = original
        .withTuning(calculated(Frequency.hertz("60")))
        .withPort(original.port().withLength(calculated(Length.millimetres("200"))));
    d = d.withLoudspeaker(d.loudspeaker().withEnclosure(inconsistent));
    d = transformer.transform(
        new UpdateEnclosureVolumeCommand(d.id(), supplied(Volume.litres("40"))), d);
    assertInstanceOf(MissingValue.class, vented(d).tuning());
    assertInstanceOf(MissingValue.class, vented(d).port().length());
  }

  @Test
  void indirectEditPrefersSuppliedTuningWhenBothParametersWereSupplied() {
    var d = design();
    var original = vented(d);
    var legacy = original
        .withTuning(supplied(Frequency.hertz("60")))
        .withPort(original.port().withLength(supplied(Length.millimetres("200"))));
    d = d.withLoudspeaker(d.loudspeaker().withEnclosure(legacy));
    d = transformer.transform(
        new UpdateEnclosureVolumeCommand(d.id(), supplied(Volume.litres("40"))), d);
    assertEquals(supplied(Frequency.hertz("60")), vented(d).tuning());
    assertInstanceOf(CalculatedValue.class, vented(d).port().length());
  }

}
