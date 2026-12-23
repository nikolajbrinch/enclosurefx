package org.enclosurefx.application.tools.importing.vituixcad;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class VituixCadDriverParserTest {

  @Test
  void parses10NW650() throws Exception {
    var input = """
        Manufacturer\tModel\tType\tStatus\tSize [in]\tRe [ohm]\tfs [Hz]\tQms\tQes\tQts\tRms [Ns/m]\tMms [g]\tCms [mm/N]\tVas [l]\tSd [cm2]\tBL [Tm]\tPmax [W]\tXmax [mm]\tBeta\tZ1k [ohm]\tZ10k [ohm]\tLe [mH]\tLeb [mH]\tKe [sH]\tRss [ohm]\tUSPL [dB]\tBL²/Re\tRevision\tUpdated
        Eighteen Sound\t10NW650\tW\tActive\t10\t5\t51\t8\t0.29\t0.28\t1.375\t34\t0.2838\t48\t346\t13.706\t300\t7\t0\t\t\t0.7\t\t\t\t97.5\t37.57\t\t2016-02-28/Datasheet Import
        """;

    var parser =
        new VituixCadDriverParser(
            () -> new ByteArrayInputStream(
                input.getBytes(StandardCharsets.UTF_8)
            )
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
        "Eighteen Sound",
        row.manufacturer()
    );

    assertEquals(
        "10NW650",
        row.model()
    );

    assertEquals(
        "W",
        row.type()
    );

    assertEquals(
        "Active",
        row.status()
    );

    /*
     * 10 in * 0.0254 = 0.254 m
     */
    assertEquals(
        "0.254",
        row.nominalDiameterMetres()
    );

    assertEquals(
        "5",
        row.reOhms()
    );

    assertEquals(
        "51",
        row.fsHz()
    );

    assertEquals(
        "8",
        row.qms()
    );

    assertEquals(
        "0.29",
        row.qes()
    );

    assertEquals(
        "0.28",
        row.qts()
    );

    assertEquals(
        "1.375",
        row.rmsNewtonSecondsPerMetre()
    );

    /*
     * 34 g -> 0.034 kg
     */
    assertEquals(
        "0.034",
        row.mmsKilograms()
    );

    /*
     * 0.2838 mm/N -> 0.0002838 m/N
     */
    assertEquals(
        "0.0002838",
        row.cmsMetresPerNewton()
    );

    /*
     * 48 L -> 0.048 m³
     */
    assertEquals(
        "0.048",
        row.vasCubicMetres()
    );

    /*
     * 346 cm² -> 0.0346 m²
     */
    assertEquals(
        "0.0346",
        row.sdSquareMetres()
    );

    assertEquals(
        "13.706",
        row.blTeslaMetres()
    );

    assertEquals(
        "300",
        row.powerWatts()
    );

    /*
     * 7 mm -> 0.007 m
     */
    assertEquals(
        "0.007",
        row.xmaxMetres()
    );

    /*
     * 0.7 mH -> 0.0007 H
     */
    assertEquals(
        "0.0007",
        row.leHenries()
    );
  }
}
