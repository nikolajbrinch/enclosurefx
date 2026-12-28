package org.enclosurefx.driver.generator.masterdata;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.enclosurefx.driver.catalog.domain.CatalogDriverType;
import org.enclosurefx.driver.catalog.domain.CatalogParameter;
import org.enclosurefx.driver.catalog.domain.CatalogUnit;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.CoilWiring;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.DatasetKind;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.OriginFormat;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.ProductCodeType;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.VerificationSource;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.VerificationStatus;
import org.enclosurefx.driver.io.bundle.DriverBundleCodec;
import org.enclosurefx.math.DecimalMath;
import org.enclosurefx.math.function.BigDecimalEvaluator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

final class MasterCatalogReaderTest {
  @TempDir Path temp;

  private static final String RULES = """
      {"format":"enclosurefx-catalog-rules","version":1,"include":{"status":["verified"]}}
      """;

  private static final String DRIVER = """
      {
        "format":"enclosurefx-driver","version":1,
        "type":"driver","manufacturer":"Test Manufacturer","model":"Reference 10",
        "aliases":["Reference-10"],
        "nominalImpedance":{"value":"8","unit":"ohm"},
        "status":"verified","verifiedBy":["manufacturer"],
        "productCodes":[{"type":"ean","value":"0123456789012","url":"https://example.test/driver","retrieved":"2026-12-23"}],
        "default":"published",
        "datasets":[
          {"id":"published","kind":"datasheet",
           "origin":{"format":"datasheet-pdf","url":"https://example.test/driver.pdf","version":null,
                     "record":{"page":2}},
           "voiceCoils":{"count":2,"wiring":"series"},
           "parameters":{"fs":{"value":"45","unit":"Hz"},"re":{"value":"5.1","unit":"ohm"},
                         "le":{"value":"2.2","unit":"mH"},"vas":{"value":"30","unit":"l"},
                         "sd":{"value":"300","unit":"cm2"},"mms":{"value":"44","unit":"g"},
                         "cms":{"value":"0.1","unit":"mm/N"},"rms":{"value":"1.0","unit":"kg/s"},
                         "qes":{"value":"0.4"}},
           "calculatedInSource":["qts"], "extra":{"size":"10"},
           "note":"Selected dataset"},
          {"id":"measured","kind":"measurement",
           "origin":{"format":"web-page","url":"https://example.test/measurement","version":null},
           "parameters":{"qts":{"value":"0.5"},"fs":{"value":"42","unit":"Hz"}}}
        ],
        "rejected":[{"reason":"Different variant","url":"https://example.test/incorrect.pdf"}],
        "note":"Two sources, never mix them", "futureField":{"a":[1,2]}
      }
      """;

  private void writeDriver(String name, String content) throws IOException {
    Path file = temp.resolve("drivers/test-manufacturer").resolve(name + ".json");
    Files.createDirectories(file.getParent());
    Files.writeString(file, content);
  }

  @Test
  void selectsExactlyOneDatasetAndPreservesAllCatalogDataThroughBundle() throws Exception {
    Files.writeString(temp.resolve("catalog-rules.json"), RULES);
    writeDriver("reference-10", DRIVER);
    writeDriver("excluded", DRIVER.replace("\"status\":\"verified\"", "\"status\":\"unreviewed\"")
        .replace("\"verifiedBy\":[\"manufacturer\"]", "\"verifiedBy\":[]"));
    writeDriver("no-default", DRIVER.replace("\"default\":\"published\"", "\"default\":null")
        .replace("\"status\":\"verified\"", "\"status\":\"conflict\"")
        .replace("\"verifiedBy\":[\"manufacturer\"]", "\"verifiedBy\":[]"));

    var selection = new MasterCatalogReader().read(temp);
    assertEquals(Map.of(VerificationStatus.VERIFIED, 1, VerificationStatus.UNREVIEWED, 1, VerificationStatus.CONFLICT, 1),
        selection.total());
    assertEquals(Map.of(VerificationStatus.VERIFIED, 1), selection.included());
    assertEquals(1, selection.drivers().size());
    var entry = new MasterDriverMapper().toEntry(selection.drivers().getFirst());
    var data = entry.catalogData();
    assertEquals(CatalogDriverType.DRIVER, data.type());
    assertEquals(List.of(VerificationSource.MANUFACTURER), data.verifiedBy());
    assertEquals(ProductCodeType.EAN, data.productCodes().getFirst().type());
    assertEquals(DatasetKind.DATASHEET, data.datasets().getFirst().kind());
    assertEquals(OriginFormat.DATASHEET_PDF, data.datasets().getFirst().origin().format());
    assertEquals(CoilWiring.SERIES, data.datasets().getFirst().voiceCoils().wiring());
    assertEquals(CatalogUnit.MILLIHENRY, data.datasets().getFirst().parameters().get(CatalogParameter.LE).unit());
    assertEquals("published", data.defaultDatasetId());
    assertEquals(2, data.datasets().size());
    assertEquals("0123456789012", data.productCodes().getFirst().value());
    assertEquals("Reference-10", data.aliases().getFirst());
    assertEquals(List.of(CatalogParameter.QTS), data.datasets().getFirst().calculatedInSource());
    assertEquals(Map.of("a", List.of(1, 2)), data.attributes().get("futureField"));
    assertTrue(data.datasets().getFirst().origin().attributes().containsKey("version"));
    assertEquals("Different variant", data.rejected().getFirst().get("reason"));
    var params = entry.driver().parameters();
    var evaluator = new BigDecimalEvaluator(DecimalMath.MC);
    assertEquals(0, new BigDecimal("45").compareTo(evaluator.apply(params.fs().optional().orElseThrow().hertz())));
    assertEquals(0, new BigDecimal("0.0022").compareTo(evaluator.apply(params.le().optional().orElseThrow().henries())));
    assertEquals(0, new BigDecimal("0.03").compareTo(evaluator.apply(params.vas().optional().orElseThrow().cubicMetres())));
    assertEquals(0, new BigDecimal("0.03").compareTo(evaluator.apply(params.sd().optional().orElseThrow().squareMetres())));
    assertEquals(0, new BigDecimal("0.044").compareTo(evaluator.apply(params.mms().optional().orElseThrow().kilograms())));
    assertEquals(0, new BigDecimal("0.0001").compareTo(evaluator.apply(params.cms().optional().orElseThrow().metresPerNewton())));
    assertTrue(params.qts().optional().isEmpty(), "Never fill values from another dataset");
    assertTrue(params.rms().optional().isPresent());
    assertEquals("1.0", data.datasets().getFirst().parameters().get(CatalogParameter.RMS).value());

    var codec = new DriverBundleCodec();
    var json = new ByteArrayOutputStream();
    codec.write(json, List.of(entry));
    String wire = json.toString(StandardCharsets.UTF_8);
    assertTrue(wire.contains("\"verified\""));
    assertTrue(wire.contains("\"datasheet-pdf\""));
    assertTrue(wire.contains("\"mH\""));
    assertTrue(wire.contains("\"ean\""));
    assertFalse(wire.contains("\"VERIFIED\""));
    var bundle = new ByteArrayOutputStream();
    codec.writeCompressed(bundle, List.of(entry));
    assertEquals(List.of(entry), codec.readCompressed(new ByteArrayInputStream(bundle.toByteArray())));
    assertEquals(entry.id(), new MasterDriverMapper().toEntry(selection.drivers().getFirst()).id());
  }

  @Test
  void rejectsDanglingDefaultInsteadOfChoosingAnotherDataset() throws Exception {
    Files.writeString(temp.resolve("catalog-rules.json"), RULES);
    writeDriver("broken", DRIVER.replace("\"default\":\"published\"", "\"default\":\"unknown\""));
    var error = assertThrows(IOException.class, () -> new MasterCatalogReader().read(temp));
    assertTrue(error.getMessage().contains("broken.json"));
    assertTrue(error.getMessage().contains("Unknown default"));
  }

  @Test
  void rejectsUnknownUnitsInNonDefaultDatasetEvenForExcludedDriver() throws Exception {
    invalid(DRIVER.replace("\"unit\":\"Hz\"}}}", "\"unit\":\"hz\"}}}")
        .replace("\"status\":\"verified\"", "\"status\":\"unverified\"")
        .replace("\"verifiedBy\":[\"manufacturer\"]", "\"verifiedBy\":[]"),
        "measured", "fs.unit", "hz");
  }

  @Test
  void rejectsUnknownParameterNamesInNonDefaultDataset() throws Exception {
    invalid(DRIVER.replace("\"qts\":{\"value\":\"0.5\"}", "\"qst\":{\"value\":\"0.5\"}"),
        "measured", "parameter name", "qst");
    invalid(DRIVER.replace("\"calculatedInSource\":[\"qts\"]", "\"calculatedInSource\":[\"qst\"]"),
        "published", "calculatedInSource", "qst");
  }

  @Test
  void rejectsWrongDimensionAndNonpositiveValues() throws Exception {
    invalid(DRIVER.replace("\"unit\":\"l\"", "\"unit\":\"cm2\""), "published", "vas", "cm2");
    invalid(DRIVER.replace("\"value\":\"1.0\",\"unit\":\"kg/s\"", "\"value\":\"0\",\"unit\":\"kg/s\""),
        "published", "rms", "positive");
    invalid(DRIVER.replace("\"value\":\"45\"", "\"value\":\"nonnumeric\""), "published", "fs");
    invalid(DRIVER.replace("\"value\":\"8\",\"unit\":\"ohm\"", "\"value\":\"-1\",\"unit\":\"ohm\""),
        "nominalImpedance", "positive");
  }

  @Test
  void rejectsUnknownVocabularyAndCrossFieldViolations() throws Exception {
    invalid(DRIVER.replace("\"type\":\"driver\"", "\"type\":\"DRIVER\""), "type", "DRIVER");
    invalid(DRIVER.replace("\"status\":\"verified\"", "\"status\":\"unknown\""), "status", "unknown");
    invalid(DRIVER.replace("\"verifiedBy\":[\"manufacturer\"]", "\"verifiedBy\":[\"datasheet\"]"), "verifiedBy", "datasheet");
    invalid(DRIVER.replace("\"verifiedBy\":[\"manufacturer\"]", "\"verifiedBy\":[]"), "verifiedBy");
    invalid(DRIVER.replace("\"verifiedBy\":[\"manufacturer\"]", "\"verifiedBy\":[\"database\"]"), "verifiedBy", "database");
    invalid(DRIVER.replace("\"kind\":\"measurement\"", "\"kind\":\"database\""), "measured", "database");
    invalid(DRIVER.replace("\"kind\":\"measurement\"", "\"kind\":\"MEASUREMENT\""), "measured", "kind");
    invalid(DRIVER.replace("\"format\":\"datasheet-pdf\"", "\"format\":\"pdf\""), "published", "origin.format", "pdf");
    invalid(DRIVER.replace("\"format\":\"web-page\"", "\"format\":\"web-page\",\"variant\":\"coaxial\""),
        "measured", "origin.variant", "coaxial");
    invalid(DRIVER.replace("\"format\":\"web-page\"", "\"format\":\"comparison-table\""),
        "measured", "origin.variant");
    invalid(DRIVER.replace("\"wiring\":\"series\"", "\"wiring\":\"unknown\""), "published", "voiceCoils.wiring");
    invalid(DRIVER.replace("\"type\":\"ean\"", "\"type\":\"EAN\""), "productCodes.type", "EAN");
    invalid(DRIVER.replace("0123456789012", "0123456789013"), "EAN");
    invalid(DRIVER.replace("\"default\":\"published\"", "\"default\":null"), "default");
  }

  @Test
  void rejectsRetiredOriginVocabularyEvenForExcludedDrivers() throws Exception {
    var excluded = DRIVER.replace("\"status\":\"verified\"", "\"status\":\"unverified\"")
        .replace("\"verifiedBy\":[\"manufacturer\"]", "\"verifiedBy\":[]");
    for (String format : List.of("wdr", "vituixcad-drivers")) {
      invalid(excluded.replace("\"format\":\"web-page\"", "\"format\":\"" + format + "\""),
          "measured", "origin.format", format);
    }
    for (String variant : List.of("plain", "parstate", "legacy-main", "columns-29")) {
      invalid(excluded.replace("\"format\":\"web-page\"",
          "\"format\":\"comparison-table\",\"variant\":\"" + variant + "\""),
          "measured", "origin.variant", variant);
    }
    for (String encoding : List.of("ascii", "utf-8", "cp1252")) {
      invalid(excluded.replace("\"format\":\"web-page\"",
          "\"format\":\"web-page\",\"encoding\":\"" + encoding + "\""),
          "measured", "origin.encoding", encoding);
    }
    invalid(excluded.replace("\"format\":\"web-page\"", "\"format\":\"web-page\",\"encoding\":null"),
        "measured", "origin.encoding");
  }

  @Test
  void acceptsCurrentOriginFormatsAndComparisonVariants() throws Exception {
    Files.writeString(temp.resolve("catalog-rules.json"), RULES);
    for (String format : List.of("datasheet-pdf", "web-page", "datasheet-database")) {
      writeDriver("reference", DRIVER.replace("\"format\":\"web-page\"", "\"format\":\"" + format + "\""));
      var origin = new MasterCatalogReader().read(temp).drivers().getFirst().catalogData()
          .datasets().getLast().origin();
      assertEquals(format, origin.format().token());
      assertNull(origin.variant());
      assertFalse(origin.fields().containsKey("encoding"));
    }
    for (String variant : List.of("low-frequency", "coaxial")) {
      writeDriver("reference", DRIVER.replace("\"format\":\"web-page\"",
          "\"format\":\"comparison-table\",\"variant\":\"" + variant + "\""));
      var origin = new MasterCatalogReader().read(temp).drivers().getFirst().catalogData()
          .datasets().getLast().origin();
      assertEquals(OriginFormat.COMPARISON_TABLE, origin.format());
      assertEquals(variant, origin.variant().token());
      assertEquals(variant, origin.fields().get("variant"));
      assertFalse(origin.fields().containsKey("encoding"));
    }
  }

  @Test
  void reportsAllInvalidFilesBeforeProducingASelection() throws Exception {
    Files.writeString(temp.resolve("catalog-rules.json"), RULES);
    writeDriver("bad-unit", DRIVER.replace("\"unit\":\"mH\"", "\"unit\":\"mh\""));
    writeDriver("bad-type", DRIVER.replace("\"type\":\"driver\"", "\"type\":\"other\""));
    var failure = assertThrows(IOException.class, () -> new MasterCatalogReader().read(temp));
    assertTrue(failure.getMessage().contains("bad-unit.json"));
    assertTrue(failure.getMessage().contains("bad-type.json"));
    assertEquals(2, failure.getSuppressed().length);
  }

  @Test
  void keepsUnknownWiringAndImpedanceAndAcceptsFractionalImpedance() throws Exception {
    Files.writeString(temp.resolve("catalog-rules.json"), RULES);
    var unknown = DRIVER.replace("\"nominalImpedance\":{\"value\":\"8\",\"unit\":\"ohm\"}", "\"nominalImpedance\":null")
        .replace("\"wiring\":\"series\"", "\"wiring\":null");
    writeDriver("unknown", unknown);
    writeDriver("fractional", DRIVER.replace("\"value\":\"8\",\"unit\":\"ohm\"", "\"value\":\"7.2\",\"unit\":\"ohm\""));
    var selection = new MasterCatalogReader().read(temp);
    var data = selection.drivers().getLast().catalogData();
    assertNull(data.nominalImpedance());
    assertNull(data.datasets().getFirst().voiceCoils().wiring());
    assertEquals("7.2", selection.drivers().getFirst().catalogData().nominalImpedance().value());
  }

  private static final String RADIATOR = """
      {"format":"enclosurefx-driver","version":1,"type":"passive-radiator",
       "manufacturer":"Test Manufacturer","model":"PR", "status":"verified",
       "verifiedBy":["manufacturer"],"nominalImpedance":null,"default":"sheet",
       "datasets":[{"id":"sheet","kind":"datasheet","origin":{"format":"web-page"},
                    "parameters":{"fs":{"value":"20","unit":"Hz"},"mms":{"value":"90","unit":"g"}}}]}
      """;

  @Test
  void validatesPassiveRadiatorWithoutInventingAnActiveDriver() throws Exception {
    Files.writeString(temp.resolve("catalog-rules.json"), RULES);
    writeDriver("radiator", RADIATOR);
    var selection = new MasterCatalogReader().read(temp);
    assertEquals(CatalogDriverType.PASSIVE_RADIATOR, selection.drivers().getFirst().catalogData().type());
    assertThrows(IllegalArgumentException.class, () -> new MasterDriverMapper().toEntry(selection.drivers().getFirst()));
    invalid(RADIATOR.replace("\"mms\":{\"value\":\"90\",\"unit\":\"g\"}", "\"re\":{\"value\":\"8\",\"unit\":\"ohm\"}"),
        "sheet", "passive radiator", "re");
  }

  private void invalid(String input, String... fragments) throws Exception {
    Files.writeString(temp.resolve("catalog-rules.json"), RULES);
    writeDriver("broken", input);
    var error = assertThrows(IOException.class, () -> new MasterCatalogReader().read(temp));
    assertTrue(error.getMessage().contains("broken.json"), error.getMessage());
    for (String fragment : fragments) {
      assertTrue(error.getMessage().contains(fragment), error.getMessage());
    }
  }
}
