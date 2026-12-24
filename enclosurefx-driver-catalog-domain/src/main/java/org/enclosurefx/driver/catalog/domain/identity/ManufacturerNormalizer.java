package org.enclosurefx.driver.catalog.domain.identity;

import java.util.Locale;
import java.util.Map;

public final class ManufacturerNormalizer {

  private static final Map<String, String> ALIASES =
      Map.ofEntries(
          Map.entry("acoustica beyma", "Beyma"),
          Map.entry("beyma speakers", "Beyma"),
          Map.entry("beyma", "Beyma"),

          Map.entry("b&c speakers", "B&C Speakers"),
          Map.entry("b&c", "B&C Speakers"),

          Map.entry("18 sound", "Eighteen Sound"),
          Map.entry("18sound", "Eighteen Sound"),
          Map.entry("eighteen sound", "Eighteen Sound"),

          Map.entry("scan speak", "Scan-Speak"),
          Map.entry("scanspeak", "Scan-Speak"),
          Map.entry("scan-speak", "Scan-Speak"),

          Map.entry("eminence speaker", "Eminence"),
          Map.entry("eminence speakers", "Eminence"),
          Map.entry("eminence", "Eminence"),

          Map.entry("faital pro", "FaitalPRO"),
          Map.entry("faitalpro", "FaitalPRO"),

          Map.entry("seas", "SEAS"),

          Map.entry("sinus live", "Sinuslive"),
          Map.entry("sinuslive", "Sinuslive"),

          Map.entry("algo sound.inc", "AuraSound"),
          Map.entry("algo sound, inc.", "AuraSound"),
          Map.entry("algo sound inc", "AuraSound"),
          Map.entry("aurasound", "AuraSound"),

          Map.entry("ample  audio", "Ample Audio"),
          Map.entry("ample audio", "Ample Audio"),

          Map.entry("precisiondevices", "Precision Devices"),
          Map.entry("precision devices", "Precision Devices"),

          Map.entry("p. audio", "P.Audio"),
          Map.entry("p.audio", "P.Audio"),

          Map.entry("arc", "ARC Audio"),
          Map.entry("arc audio", "ARC Audio")

      );

  public String normalize(String manufacturer) {
    if (manufacturer == null) {
      return null;
    }

    var trimmed = manufacturer.trim();

    if (trimmed.isEmpty()) {
      return null;
    }

    var key = normalizeKey(trimmed);

    return ALIASES.getOrDefault(key, trimmed);
  }

  private String normalizeKey(String value) {
    return value.toLowerCase(Locale.ROOT)
        .replaceAll("\\s+", " ")
        .trim();
  }
}
