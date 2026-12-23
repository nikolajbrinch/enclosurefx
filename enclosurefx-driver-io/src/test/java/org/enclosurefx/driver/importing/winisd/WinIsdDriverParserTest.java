package org.enclosurefx.driver.importing.winisd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class WinIsdDriverParserTest {

  @Test
  void parsesStandaloneWdrWithoutCatalogIndex() throws Exception {
    var parser = new WinIsdDriverParser(
        WinIsdDriverParserTest.class,
        "/drivers/winisd-test",
        "/drivers/winisd-test/index.txt");
    try (var source = WinIsdDriverParserTest.class
        .getResourceAsStream("/drivers/winisd-test/Adire Audio AV3.wdr")) {
      org.junit.jupiter.api.Assertions.assertNotNull(source);
      var driver = parser.parseSingle(source);
      assertEquals("AV3", driver.model());
      assertEquals("3.4", driver.reOhms());
    }
  }

  @Test
  void parsesDriver() throws Exception {
    var parser =
        new WinIsdDriverParser(
            WinIsdDriverParserTest.class,
            "/drivers/winisd-test",
            "/drivers/winisd-test/index.txt"
        );

    var rows =
        parser.parse();

    assertEquals(
        1,
        rows.size()
    );

    var row =
        rows.getFirst();

    assertEquals(
        "Adire Audio",
        row.brand()
    );

    assertEquals(
        "AV3",
        row.model()
    );

    assertEquals(
        "6",
        row.nominalImpedanceOhms()
    );

    assertEquals(
        "0.0649",
        row.effectiveDiameterMetres()
    );

    assertEquals(
        "3.4",
        row.reOhms()
    );

    assertEquals(
        "113.2",
        row.fsHz()
    );

    assertEquals(
        "3.19",
        row.qms()
    );

    assertEquals(
        "0.798",
        row.qes()
    );

    assertEquals(
        "0.638",
        row.qts()
    );

    assertEquals(
        "0.51285",
        row.rmsNewtonSecondsPerMetre()
    );

    assertEquals(
        "0.0023",
        row.mmsKilograms()
    );

    assertEquals(
        "0.0008594",
        row.cmsMetresPerNewton()
    );

    assertEquals(
        "0.00134",
        row.vasCubicMetres()
    );

    assertEquals(
        "0.00331",
        row.sdSquareMetres()
    );

    assertEquals(
        "2.64",
        row.blTeslaMetres()
    );

    assertEquals(
        "15",
        row.powerWatts()
    );

    assertEquals(
        "0.002",
        row.xmaxMetres()
    );

    assertNull(
        row.leHenries()
    );
  }
}
