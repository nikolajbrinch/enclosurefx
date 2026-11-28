package org.enclosurefx.ui.units;

/**
 * Selects the presentation unit for a quantity independently of its
 * physical type. In particular, port volume and enclosure volume differ.
 */
public enum UnitRole {
  LENGTH,
  AREA,
  SMALL_VOLUME,
  ENCLOSURE_VOLUME;

  public Unit<?> resolve(UnitProfile profile) {
    return switch (this) {
      case LENGTH -> profile.lengthUnit();
      case AREA -> profile.areaUnit();
      case SMALL_VOLUME -> profile.smallVolumeUnit();
      case ENCLOSURE_VOLUME -> profile.enclosureVolumeUnit();
    };
  }
}
