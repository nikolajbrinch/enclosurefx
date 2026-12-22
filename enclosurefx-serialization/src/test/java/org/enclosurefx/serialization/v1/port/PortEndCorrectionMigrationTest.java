package org.enclosurefx.serialization.v1.port;

import static org.enclosurefx.domain.parameter.Parameters.supplied;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.MathContext;
import org.enclosurefx.domain.port.CircularPortGeometry;
import org.enclosurefx.domain.port.EndCorrectionCoefficient;
import org.enclosurefx.domain.port.FlaredTermination;
import org.enclosurefx.domain.port.FlushTermination;
import org.enclosurefx.domain.port.FreeTermination;
import org.enclosurefx.domain.port.Port;
import org.enclosurefx.domain.port.PortInletTermination;
import org.enclosurefx.domain.port.PortOutletTermination;
import org.enclosurefx.domain.port.UserDefinedTermination;
import org.enclosurefx.domain.port.WallAdjacentTermination;
import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.math.function.BigDecimalEvaluator;
import org.enclosurefx.serialization.v1.math.ValueDocumentMapper;
import org.enclosurefx.serialization.v1.parameters.ParameterValueDocumentMapper;
import org.enclosurefx.serialization.v1.quantity.LengthMapper;
import org.junit.jupiter.api.Test;

/** Old workspace files use k*sqrt(area); new files use k*diameter. */
final class PortEndCorrectionMigrationTest {
  private static final BigDecimalEvaluator EVALUATOR =
      new BigDecimalEvaluator(new MathContext(40));

  private static PortDocumentMapper mapper() {
    var values = new ValueDocumentMapper();
    var parameters = new ParameterValueDocumentMapper();
    LengthMapper lengths = new LengthMapper() {};
    return new PortDocumentMapper(values, parameters, lengths,
        new PortGeometryDocumentMapper(lengths, values, parameters),
        new PortTerminationDocumentMapper(lengths, values, parameters,
            new EndCorrectionCoefficientMapper() {}));
  }

  private static Port port(String inlet, String outlet) {
    return port(
        new UserDefinedTermination(EndCorrectionCoefficient.of(inlet)),
        new UserDefinedTermination(EndCorrectionCoefficient.of(outlet)));
  }

  private static Port port(PortInletTermination inlet, PortOutletTermination outlet) {
    return new Port(
        new CircularPortGeometry(supplied(Length.millimetres("93.73"))),
        supplied(Length.millimetres("148")), inlet, outlet);
  }

  /** Reads the port as stored by v1 files predating the basis field. */
  private static Port migrateLegacy(Port port) {
    var mapper = mapper();
    var stored = mapper.toDocument(port);
    return mapper.toDomain(new PortDocument(stored.geometry(), stored.length(),
        stored.inlet(), stored.outlet()));
  }

  private static double number(EndCorrectionCoefficient coefficient) {
    return EVALUATOR.apply(coefficient.value()).doubleValue();
  }

  @Test
  void legacyCustomCoefficientsAreMigratedWithoutChangingPhysicalCorrection() {
    var mapper = mapper();
    // A persisted v1 document predating the basis field.
    var stored = mapper.toDocument(port("0.48", "0.48"));
    var legacy = new PortDocument(stored.geometry(), stored.length(),
        stored.inlet(), stored.outlet());
    var migrated = mapper.toDomain(legacy);

    double original = 0.96 * Math.sqrt(Math.PI * Math.pow(0.09373, 2) / 4);
    var diameter = EVALUATOR.apply(
        ((CircularPortGeometry) migrated.geometry()).diameter()
            .value().metres()).doubleValue();
    double corrected = (EVALUATOR.apply(migrated.inlet().endCorrectionCoefficient().value())
        .add(EVALUATOR.apply(migrated.outlet().endCorrectionCoefficient().value())))
        .doubleValue() * diameter;
    assertEquals(original, corrected, 1.0e-12);
    assertEquals("DIAMETER", mapper.toDocument(migrated).endCorrectionBasis());
  }

  @Test
  void legacyFlaredTerminationsMigrateCoefficientAndKeepRadius() {
    var inletRadius = supplied(Length.millimetres("12"));
    var outletRadius = supplied(Length.millimetres("20"));

    var migrated = migrateLegacy(port(
        new FlaredTermination(inletRadius, EndCorrectionCoefficient.of("0.4")),
        new FlaredTermination(outletRadius, EndCorrectionCoefficient.of("0.5"))));

    var inlet = assertInstanceOf(FlaredTermination.class, migrated.inlet());
    var outlet = assertInstanceOf(FlaredTermination.class, migrated.outlet());
    assertEquals(inletRadius, inlet.flareRadius());
    assertEquals(outletRadius, outlet.flareRadius());
    assertEquals(0.4 * Math.sqrt(Math.PI) / 2, number(inlet.endCorrectionCoefficient()), 1.0e-12);
    assertEquals(0.5 * Math.sqrt(Math.PI) / 2, number(outlet.endCorrectionCoefficient()), 1.0e-12);
  }

  @Test
  void legacyWallAdjacentInletMigratesCoefficientAndKeepsWallCount() {
    var migrated = migrateLegacy(port(
        new WallAdjacentTermination(2, EndCorrectionCoefficient.of("0.8")),
        new FlushTermination()));

    var inlet = assertInstanceOf(WallAdjacentTermination.class, migrated.inlet());
    assertEquals(2, inlet.wallCount());
    assertEquals(0.8 * Math.sqrt(Math.PI) / 2, number(inlet.endCorrectionCoefficient()), 1.0e-12);
  }

  @Test
  void legacyFreeAndFlushTerminationsKeepTheirPredefinedCoefficients() {
    var freeToFlush = port(new FreeTermination(), new FlushTermination());
    var flushToFree = port(new FlushTermination(), new FreeTermination());

    assertEquals(freeToFlush, migrateLegacy(freeToFlush));
    assertEquals(flushToFree, migrateLegacy(flushToFree));
  }

  @Test
  void newDocumentsRetainDiameterCoefficientsWithoutDoubleMigration() {
    var mapper = mapper();
    var source = port("0.42441", "0.42441");
    var document = mapper.toDocument(source);
    assertEquals("DIAMETER", document.endCorrectionBasis());
    assertEquals(source, mapper.toDomain(document));
  }

  @Test
  void unknownCoefficientBasisIsRejected() {
    var mapper = mapper();
    var document = mapper.toDocument(port("0.4", "0.4"));
    assertThrows(IllegalArgumentException.class, () ->
        mapper.toDomain(new PortDocument(document.geometry(), document.length(),
            document.inlet(), document.outlet(), "UNKNOWN")));
  }
}
