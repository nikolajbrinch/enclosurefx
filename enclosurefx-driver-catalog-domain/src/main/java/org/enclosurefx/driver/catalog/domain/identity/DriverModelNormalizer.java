package org.enclosurefx.driver.catalog.domain.identity;

import java.util.Locale;
import java.util.regex.Pattern;

public final class DriverModelNormalizer {

  public String normalize(String model, int impedance) {
    var canonical = canonicalize(model, impedance);

    if (canonical == null) {
      return "";
    }

    return canonical.replaceAll("[\\s_-]+", "")
        .toLowerCase(Locale.ROOT);
  }

  public String canonicalize(String model, int impedance) {
    if (model == null) {
      return null;
    }

    var result = model.trim()
        .replaceAll("\\s+", " ");

    var quotedImpedance = Pattern.quote(Integer.toString(impedance));

    /*
     * Explicit unit:
     *
     *   16ohm
     *   16 ohm
     *   16Ohms
     *   16 Ohms
     *   -16ohm
     *   /16 Ohms
     *   16Ω
     *
     * Because the unit is present we don't require
     * whitespace or punctuation before the number.
     */
    result = result.replaceFirst("(?i)"
            + "\\s*[-_/]?\\s*"
            + quotedImpedance
            + "\\s*(?:ohms?|[ΩΩ])"
            + "\\s*$",
        ""
    );

    /*
     * Bare impedance suffix:
     *
     *   -16
     *   /16
     *   _16
     *   <space>16
     *
     * Here a separator IS required, otherwise a real
     * model number ending in 16 could be damaged.
     */
    result = result.replaceFirst("(?i)"
            + "\\s*(?:[-_/]|\\s)\\s*"
            + quotedImpedance
            + "\\s*$",
        ""
    );

    return result.trim()
        .replaceAll("\\s+", " ");
  }
}
