package org.enclosurefx.driver.generator.masterdata;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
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
        "manufacturer":"Test Manufacturer","model":"Reference 10",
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
                         "cms":{"value":"0.1","unit":"mm/N"},"rms":{"value":"0","unit":"kg/s"},
                         "qes":{"value":"0.4"}},
           "calculatedInSource":["qts"], "extra":{"size":"10"},
           "note":"Selected dataset"},
          {"id":"measured","kind":"measurement",
           "origin":{"format":"wdr","file":"sources/matt/reference.wdr","duplicates":["copy.wdr"]},
           "parameters":{"qts":{"value":"0.5"},"fs":{"value":"42","unit":"Hz"}}}
        ],
        "rejected":[{"reason":"Different variant","file":"sources/winisd/incorrect.wdr"}],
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
    writeDriver("excluded", DRIVER.replace("\"status\":\"verified\"", "\"status\":\"unreviewed\""));
    writeDriver("no-default", DRIVER.replace("\"default\":\"published\"", "\"default\":null"));

    var selection = new MasterCatalogReader().read(temp);
    assertEquals(Map.of(VerificationStatus.VERIFIED, 2, VerificationStatus.UNREVIEWED, 1),
        selection.total());
    assertEquals(Map.of(VerificationStatus.VERIFIED, 1), selection.included());
    assertEquals(1, selection.drivers().size());
    var entry = new MasterDriverMapper().toEntry(selection.drivers().getFirst());
    var data = entry.catalogData();
    assertEquals("published", data.defaultDatasetId());
    assertEquals(2, data.datasets().size());
    assertEquals("0123456789012", data.productCodes().getFirst().value());
    assertEquals("Reference-10", data.aliases().getFirst());
    assertEquals(List.of("qts"), data.datasets().getFirst().calculatedInSource());
    assertEquals(Map.of("a", List.of(1, 2)), data.attributes().get("futureField"));
    assertTrue(data.datasets().getFirst().origin().containsKey("version"));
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
    assertTrue(params.rms().optional().isEmpty(), "Zero is not a physical measurement");
    assertEquals("0", data.datasets().getFirst().parameters().get("rms").value());

    var codec = new DriverBundleCodec();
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
  void rejectsUnknownUnitsInsteadOfGuessing() throws Exception {
    Files.writeString(temp.resolve("catalog-rules.json"), RULES);
    writeDriver("broken", DRIVER.replace("\"unit\":\"mH\"", "\"unit\":\"unknown\""));
    var driver = new MasterCatalogReader().read(temp).drivers().getFirst();
    var error = assertThrows(IllegalArgumentException.class, () -> new MasterDriverMapper().toEntry(driver));
    assertTrue(error.getMessage().contains("Unsupported source unit for le"));
  }
}
