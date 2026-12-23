package org.enclosurefx.driver.importing.vituixcad;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import org.enclosurefx.driver.importing.DriverParser;
import org.enclosurefx.driver.importing.DriverRow;

public final class VituixCadDriverParser
    implements DriverParser {

  private final Supplier<InputStream> source;

  /** Constructor for user-provided data streams, without a bundled resource. */
  public VituixCadDriverParser() {
    this(() -> null);
  }

  public VituixCadDriverParser(
      Supplier<InputStream> source
  ) {
    this.source = Objects.requireNonNull(source);
  }

  @Override
  public List<DriverRow> parse() throws IOException {
    return parse(source.get());
  }

  /** Parse tab-separated VituixCAD driver data from a selected source. */
  public List<DriverRow> parse(InputStream input) throws IOException {

    if (input == null) {
      throw new IOException(
          "VituixCAD driver source not found"
      );
    }

    try (
        input;
        var reader = new InputStreamReader(
            input,
            StandardCharsets.UTF_8
        );
        var buffered = new BufferedReader(reader)
    ) {
      var headerLine = buffered.readLine();

      if (headerLine == null) {
        return List.of();
      }

      var columns = columns(headerLine);
      var result = new ArrayList<DriverRow>();

      String line;

      while ((line = buffered.readLine()) != null) {
        if (line.isBlank()) {
          continue;
        }

        result.add(
            parseRow(columns, line)
        );
      }

      return List.copyOf(result);
    }
  }

  private DriverRow parseRow(
      Map<String, Integer> columns,
      String line
  ) {
    var values = line.split("\t", -1);

    return new DriverRow(
        value(columns, values, "Manufacturer"),
        null,
        value(columns, values, "Model"),
        value(columns, values, "Type"),
        value(columns, values, "Status"),

        null,
        convert(
            value(columns, values, "Size [in]"),
            "0.0254"
        ),
        null,
        null,
        null,

        value(columns, values, "Re [ohm]"),
        value(columns, values, "fs [Hz]"),
        value(columns, values, "Qms"),
        value(columns, values, "Qes"),
        value(columns, values, "Qts"),
        value(columns, values, "Rms [Ns/m]"),

        convert(
            value(columns, values, "Mms [g]"),
            "0.001"
        ),

        convert(
            value(columns, values, "Cms [mm/N]"),
            "0.001"
        ),

        convert(
            value(columns, values, "Vas [l]"),
            "0.001"
        ),

        convert(
            value(columns, values, "Sd [cm2]"),
            "0.0001"
        ),

        value(columns, values, "BL [Tm]"),
        value(columns, values, "Pmax [W]"),

        convert(
            value(columns, values, "Xmax [mm]"),
            "0.001"
        ),

        convert(
            value(columns, values, "Le [mH]"),
            "0.001"
        )
    );
  }

  private Map<String, Integer> columns(
      String headerLine
  ) {
    var headers = headerLine.split("\t", -1);
    var result = new HashMap<String, Integer>();

    for (var index = 0;
        index < headers.length;
        index++) {
      result.put(
          headers[index],
          index
      );
    }

    return result;
  }

  private String value(
      Map<String, Integer> columns,
      String[] values,
      String column
  ) {
    var index = columns.get(column);

    if (index == null) {
      throw new IllegalArgumentException(
          "Missing VituixCAD column: "
              + column
      );
    }

    if (index >= values.length) {
      return null;
    }

    var value = values[index].trim();

    return value.isEmpty()
        ? null
        : value;
  }

  private String convert(
      String value,
      String factor
  ) {
    if (value == null) {
      return null;
    }

    return new BigDecimal(value)
        .multiply(new BigDecimal(factor))
        .stripTrailingZeros()
        .toPlainString();
  }
}
