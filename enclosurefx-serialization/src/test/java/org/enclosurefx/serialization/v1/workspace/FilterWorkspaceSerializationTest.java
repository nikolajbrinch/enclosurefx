package org.enclosurefx.serialization.v1.workspace;

import static org.enclosurefx.domain.parameter.Parameters.missing;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;
import org.enclosurefx.domain.enclosure.EnclosureLosses;
import org.enclosurefx.domain.enclosure.SealedEnclosure;
import org.enclosurefx.domain.filter.BesselFilter;
import org.enclosurefx.domain.filter.ButterworthFilter;
import org.enclosurefx.domain.filter.FilterEntry;
import org.enclosurefx.domain.filter.FilterId;
import org.enclosurefx.domain.filter.FilterOrder;
import org.enclosurefx.domain.filter.FilterPass;
import org.enclosurefx.domain.filter.LinkwitzRileyFilter;
import org.enclosurefx.domain.loudspeaker.DriverConfigurations;
import org.enclosurefx.domain.loudspeaker.Loudspeaker;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesign;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.serialization.v1.serialization.WorkspaceSerializerFactory;
import org.enclosurefx.workspace.Workspace;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Saves filters to a real workspace file and reads them back. */
class FilterWorkspaceSerializationTest {

  @TempDir Path temp;

  @Test
  void filtersKeepTypeSettingsEnabledStateAndSequence() {
    var filters = List.of(
        new FilterEntry(FilterId.create(), new ButterworthFilter(
            FilterPass.HIGH, FilterOrder.of(3), Frequency.hertz("32.5")), true),
        new FilterEntry(FilterId.create(), new LinkwitzRileyFilter(
            FilterPass.LOW, FilterOrder.of(4), Frequency.hertz("120")), false));

    assertEquals(filters, saveAndLoad(filters));
  }

  @Test
  void besselFilterIsNotRestoredAsButterworth() {
    var filters = List.of(new FilterEntry(FilterId.create(), new BesselFilter(
        FilterPass.LOW, FilterOrder.of(4), Frequency.hertz("80")), true));

    assertEquals(filters, saveAndLoad(filters));
  }

  @Test
  void savedJsonDistinguishesAllFilterTypes() throws Exception {
    var filters = List.of(
        new FilterEntry(FilterId.create(), new BesselFilter(
            FilterPass.LOW, FilterOrder.of(4), Frequency.hertz("80")), true),
        new FilterEntry(FilterId.create(), new ButterworthFilter(
            FilterPass.HIGH, FilterOrder.of(3), Frequency.hertz("32.5")), true),
        new FilterEntry(FilterId.create(), new LinkwitzRileyFilter(
            FilterPass.LOW, FilterOrder.of(4), Frequency.hertz("120")), false));

    assertEquals(filters, saveAndLoad(filters));
    var json = Files.readString(temp.resolve("filters.efx"));
    assertTypeName(json, "bessel-filter");
    assertTypeName(json, "butterworth-filter");
    assertTypeName(json, "linkwitz-riley-filter");
  }

  private static void assertTypeName(String json, String typeName) {
    var pattern = Pattern.compile("\"type\"\\s*:\\s*\"" + typeName + "\"");
    assertTrue(pattern.matcher(json).find(), "Missing JSON filter type: " + typeName);
  }

  private List<FilterEntry> saveAndLoad(List<FilterEntry> filters) {
    var design = new LoudspeakerDesign(LoudspeakerDesignId.create(),
        new Loudspeaker("Filter fixture",
            new SealedEnclosure(missing(), new EnclosureLosses(missing(), missing())),
            null, DriverConfigurations.single()),
        missing(), filters);
    var workspace = Workspace.create("Filter fixture");
    workspace.addDesign(design);
    var serializer = WorkspaceSerializerFactory.create();
    var file = temp.resolve("filters.efx");
    serializer.write(file, workspace);
    return serializer.read(file).designs().getFirst().filters();
  }
}
