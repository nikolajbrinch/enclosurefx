package org.enclosurefx.workspace.graph;

import java.util.Arrays;
import java.util.Locale;

/** Stable identities for the user's 16 application palette entries. */
public enum DesignColourSlot {
  COLOR_01(0),
  COLOR_02(1),
  COLOR_03(2),
  COLOR_04(3),
  COLOR_05(4),
  COLOR_06(5),
  COLOR_07(6),
  COLOR_08(7),
  COLOR_09(8),
  COLOR_10(9),
  COLOR_11(10),
  COLOR_12(11),
  COLOR_13(12),
  COLOR_14(13),
  COLOR_15(14),
  COLOR_16(15);

  private final int palettePosition;

  DesignColourSlot(int palettePosition) {
    this.palettePosition = palettePosition;
  }

  /** Placement in the current palette; never persisted as an identifier. */
  public int palettePosition() {
    return palettePosition;
  }

  public String persistentId() {
    return name().toLowerCase(Locale.ROOT);
  }

  public static DesignColourSlot fromPersistentId(String id) {
    return valueOf(id.toUpperCase(Locale.ROOT));
  }

  public static DesignColourSlot atPalettePosition(int position) {
    return Arrays.stream(values()).filter(slot -> slot.palettePosition == position)
        .findFirst().orElseThrow(() -> new IllegalArgumentException("Unknown palette position: " + position));
  }

  /** Migration only: old workspace files persisted the zero-based palette position. */
  public static DesignColourSlot fromLegacyIndex(int index) {
    return atPalettePosition(index);
  }
}
