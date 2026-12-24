package org.enclosurefx.driver.generator;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.enclosurefx.driver.catalog.domain.DriverCatalogEntry;
import org.enclosurefx.driver.catalog.domain.DriverSource;
import org.enclosurefx.domain.loudspeaker.DriverId;
import org.enclosurefx.driver.importing.DriverLimitsResolver;
import org.enclosurefx.driver.importing.DriverMapper;
import org.enclosurefx.driver.importing.DriverParser;
import org.enclosurefx.driver.importing.DriverRow;
import org.enclosurefx.driver.importing.NominalDiameterResolver;
import org.enclosurefx.driver.importing.NominalImpedanceResolver;
import org.enclosurefx.driver.importing.vituixcad.VituixCadDriverParser;
import org.enclosurefx.driver.importing.winisd.WinIsdDriverParser;
import org.enclosurefx.math.DecimalMath;
import org.enclosurefx.math.function.BigDecimalEvaluator;
import org.enclosurefx.driver.catalog.domain.identity.DriverModelNormalizer;
import org.enclosurefx.driver.catalog.domain.identity.ManufacturerNormalizer;

/**
 * Offline build of a distribution candidate. No application services, database,
 * or workspace serialization are involved.
 */
public final class DriverBundleGenerator {

  public List<DriverCatalogEntry> collect(boolean includeMatt) throws IOException {
    var mapper = new DriverMapper(new ManufacturerNormalizer()::normalize,
        new NominalDiameterResolver(), new NominalImpedanceResolver(),
        new DriverLimitsResolver());
    var sources = new ArrayList<DriverParser>();
    sources.add(() -> parseWinIsdResources(
        "/drivers/winisd", "/drivers/winisd/index.txt"));
    sources.add(new VituixCadDriverParser(() -> DriverBundleGenerator.class
        .getResourceAsStream("/drivers/vituixcad/VituixCAD_Drivers.txt")));

    // Matt's WDR source can be opted into explicitly. Never silently change
    // the shipped bundle or the source precedence.
    if (includeMatt) {
      sources.add(() -> parseWinIsdResources(
          "/drivers/matt", "/drivers/matt/index.txt"));
    }

    var evaluator = new BigDecimalEvaluator(DecimalMath.MC);
    var identities = new DriverIdentityResolver(new DriverModelNormalizer(), evaluator);
    var scoring = new DriverQualityScorer(evaluator);
    var entries = new ArrayList<DriverCatalogEntry>();

    for (int source = 0; source < sources.size(); source++) {
      var rows = sources.get(source).parse();
      for (int row = 0; row < rows.size(); row++) {
        var driver = mapper.toDomain(rows.get(row));
        var key = source + ":" + row + ":" + driver.manufacturer() + ":" + driver.model();
        var id = new DriverId(UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8)));
        entries.add(identities.canonicalize(
            new DriverCatalogEntry(id, DriverSource.SYSTEM, driver)));
      }
    }

    // Preserve the existing quality-based duplicate policy. The generated
    // bundle is for review only; its contents are not installed automatically.
    var selected = new LinkedHashMap<DriverId, DriverCatalogEntry>();
    for (var entry : entries) {
      selected.put(entry.id(), entry);
    }
    for (var duplicateGroup : identities.findDuplicates(entries)) {
      var best = duplicateGroup.stream()
          .max(Comparator.comparingInt(entry -> scoring.score(entry.driver())))
          .orElseThrow();
      var canonical = identities.canonicalize(best, duplicateGroup);
      duplicateGroup.forEach(entry -> selected.remove(entry.id()));
      selected.put(best.id(), canonical);
    }

    return selected.values().stream()
        .sorted(Comparator
            .comparing((DriverCatalogEntry e) -> e.driver().manufacturer(),
                Comparator.nullsFirst(String.CASE_INSENSITIVE_ORDER))
            .thenComparing(e -> e.driver().model(),
                Comparator.nullsFirst(String.CASE_INSENSITIVE_ORDER))
            .thenComparing(e -> e.id().value()))
        .toList();
  }

  /**
   * Source discovery belongs to the generator, not the reusable parser.
   * In JPMS, resources in this module must be opened by code in this
   * module rather than by a parser in org.enclosurefx.driver.io.
   */
  private static List<DriverRow> parseWinIsdResources(String directory, String index)
      throws IOException {
    var rows = new ArrayList<DriverRow>();
    var parser = new WinIsdDriverParser();

    try (var indexStream = openResource(index);
         var reader = new BufferedReader(new InputStreamReader(
             indexStream, StandardCharsets.UTF_8))) {
      String fileName;
      while ((fileName = reader.readLine()) != null) {
        fileName = fileName.trim();
        if (fileName.isBlank()
            || !fileName.toLowerCase(Locale.ROOT).endsWith(".wdr")) {
          continue;
        }
        try (var stream = openResource(directory + "/" + fileName)) {
          rows.add(parser.parseSingle(stream));
        }
      }
    }
    return List.copyOf(rows);
  }

  private static InputStream openResource(String name) throws IOException {
    var stream = DriverBundleGenerator.class.getResourceAsStream(name);
    if (stream == null) {
      throw new IOException("Missing generator resource: " + name);
    }
    return stream;
  }
}
