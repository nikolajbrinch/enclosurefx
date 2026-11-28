package org.enclosurefx.ui.units;

import org.enclosurefx.application.settings.UnitSystem;

/**
 * Application-wide display conventions. Small port volumes and enclosure
 * volumes deliberately use separate units.
 */
public enum UnitProfile {

  METRIC_MM("Metric (millimeters)",
      LengthUnit.MILLIMETRE, AreaUnit.SQUARE_CENTIMETRE,
      VolumeUnit.CUBIC_CENTIMETRE, VolumeUnit.LITRE),

  METRIC_CM("Metric (centimeters)",
      LengthUnit.CENTIMETRE, AreaUnit.SQUARE_CENTIMETRE,
      VolumeUnit.CUBIC_CENTIMETRE, VolumeUnit.LITRE),

  IMPERIAL("Imperial",
      LengthUnit.INCH, AreaUnit.SQUARE_INCH,
      VolumeUnit.CUBIC_INCH, VolumeUnit.CUBIC_FOOT);

  private final String displayName;
  private final LengthUnit lengthUnit;
  private final AreaUnit areaUnit;
  private final VolumeUnit smallVolumeUnit;
  private final VolumeUnit enclosureVolumeUnit;

  UnitProfile(String displayName, LengthUnit lengthUnit, AreaUnit areaUnit,
      VolumeUnit smallVolumeUnit, VolumeUnit enclosureVolumeUnit) {
    this.displayName = displayName;
    this.lengthUnit = lengthUnit;
    this.areaUnit = areaUnit;
    this.smallVolumeUnit = smallVolumeUnit;
    this.enclosureVolumeUnit = enclosureVolumeUnit;
  }

  public static UnitProfile of(UnitSystem system) {
    return UnitProfile.valueOf(system.name());
  }

  public String displayName() {
    return displayName;
  }

  public LengthUnit lengthUnit() {
    return lengthUnit;
  }

  public AreaUnit areaUnit() {
    return areaUnit;
  }

  public VolumeUnit smallVolumeUnit() {
    return smallVolumeUnit;
  }

  public VolumeUnit enclosureVolumeUnit() {
    return enclosureVolumeUnit;
  }
}
