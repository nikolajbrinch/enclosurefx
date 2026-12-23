package org.enclosurefx.driver.importing.winisd;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import org.enclosurefx.driver.importing.DriverParser;
import org.enclosurefx.driver.importing.DriverRow;

public final class WinIsdDriverParser
    implements DriverParser {

  private final Class<?> resourceAnchor;
  private final String directory;
  private final String indexResource;

  /** For importing one user-provided .wdr, without any catalog index. */
  public WinIsdDriverParser() {
    this(WinIsdDriverParser.class, "", "");
  }

  public WinIsdDriverParser(
      Class<?> resourceAnchor,
      String directory,
      String indexResource
  ) {
    this.resourceAnchor =
        Objects.requireNonNull(resourceAnchor);

    this.directory =
        Objects.requireNonNull(directory);

    this.indexResource =
        Objects.requireNonNull(indexResource);
  }

  @Override
  public List<DriverRow> parse()
      throws IOException {

    var result = new ArrayList<DriverRow>();

    try (
        var indexStream =
            openResource(indexResource);

        var indexReader =
            new BufferedReader(
                new InputStreamReader(
                    indexStream,
                    StandardCharsets.UTF_8
                )
            )
    ) {
      String fileName;

      while ((fileName = indexReader.readLine()) != null) {
        fileName = fileName.trim();

        if (fileName.isBlank()
            || !isDriverFile(fileName)) {
          continue;
        }

        var resource =
            directory + "/" + fileName;

        try (
            var driverStream =
                openResource(resource);

            var driverReader =
                new InputStreamReader(
                    driverStream,
                    StandardCharsets.UTF_8
                )
        ) {
          result.add(
              parseDriver(driverReader)
          );
        }
      }
    }

    return List.copyOf(result);
  }

  /** Parse a standalone .wdr input without the bundled index. */
  public DriverRow parseSingle(InputStream input) throws IOException {
    return parseDriver(new InputStreamReader(Objects.requireNonNull(input), StandardCharsets.UTF_8));
  }

  private DriverRow parseDriver(
      Reader reader
  ) throws IOException {
    Objects.requireNonNull(reader);

    try (var buffered =
        new BufferedReader(reader)) {

      var values =
          new HashMap<String, String>();

      String line;
      boolean inDriverSection = false;

      while ((line = buffered.readLine()) != null) {
        line = line.trim();

        if (line.isBlank()) {
          continue;
        }

        if (line.startsWith("[")
            && line.endsWith("]")) {

          inDriverSection =
              line.equalsIgnoreCase(
                  "[Driver]"
              );

          continue;
        }

        if (!inDriverSection) {
          continue;
        }

        var separator =
            line.indexOf('=');

        if (separator < 0) {
          continue;
        }

        var key =
            line.substring(
                0,
                separator
            ).trim();

        var value =
            line.substring(
                separator + 1
            ).trim();

        values.put(
            key,
            value.isEmpty()
                ? null
                : value
        );
      }

      return row(values);
    }
  }

  private DriverRow row(
      Map<String, String> values
  ) {
    return new DriverRow(
        manufacturer(values),
        value(values, "Brand"),
        value(values, "Model"),
        null,
        null,

        positiveValue(values, "Znom"),
        null,
        positiveValue(values, "Dd"),
        positiveValue(values, "Outer"),
        positiveValue(values, "Depth"),

        value(values, "Re"),
        value(values, "Fs"),
        value(values, "Qms"),
        value(values, "Qes"),
        value(values, "Qts"),
        value(values, "Rms"),
        value(values, "Mms"),
        value(values, "Cms"),
        value(values, "Vas"),
        value(values, "Sd"),
        value(values, "BL"),
        positiveValue(values, "Pe"),
        positiveValue(values, "Xmax"),
        positiveValue(values, "Le")
    );
  }

  private String value(
      Map<String, String> values,
      String key
  ) {
    var value = values.get(key);

    if (value == null
        || value.isBlank()) {
      return null;
    }

    return value
        .trim()
        .replace(',', '.');
  }

  private String manufacturer(
      Map<String, String> values
  ) {
    var brand = value(values, "Brand");

    if (brand != null) {
      return brand;
    }

    return value(values, "Manufacturer");
  }

  private String positiveValue(
      Map<String, String> values,
      String key
  ) {
    var value = value(values, key);

    if (value == null) {
      return null;
    }

    return new BigDecimal(value)
        .signum() > 0
        ? value
        : null;
  }

  private boolean isDriverFile(
      String fileName
  ) {
    return fileName
        .toLowerCase(Locale.ROOT)
        .endsWith(".wdr");
  }

  private InputStream openResource(
      String resource
  ) throws IOException {

    var stream =
        resourceAnchor
            .getResourceAsStream(resource);

    if (stream == null) {
      throw new IOException(
          "Missing resource: " + resource
      );
    }

    return stream;
  }
}
