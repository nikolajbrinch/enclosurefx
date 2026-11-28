package org.enclosurefx.physics.vented;

import org.enclosurefx.physics.EffectiveDriverValues;

public record EffectiveVentedEnclosureValues<T>(
    EffectiveDriverValues<T> driver,

    T enclosureVolume,
    T tuning,
    T portArea,

    /*
     * Driver-referred enclosure compliance.
     */
    T boxCompliance,

    /*
     * Driver-referred vent mass.
     */
    T ventMass,

    /*
     * Driver-referred absorption resistance Rab.
     *
     * This resistance is in series with the enclosure
     * compliance.
     */
    T boxAbsorptionResistance,

    /*
     * Driver-referred leakage conductance:
     *
     * Gl = 1 / Ral
     *
     * Leakage is a parallel branch, so conductance is
     * the natural representation. Zero means no leakage.
     */
    T boxLeakageConductance,

    /*
     * Driver-referred port resistance Rap.
     *
     * This resistance is in series with the vent mass.
     */
    T ventResistance,

    /*
     * Bullock/Benson coefficients.
     *
     * Retained temporarily while the acoustic response
     * calculations are migrated to the physical
     * small-signal model.
     */
    T b3,
    T b4,

    T a4,
    T a3,
    T a2,
    T a1,
    T a0
) {
}
