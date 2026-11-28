package org.enclosurefx.physics.sealed;

import org.enclosurefx.physics.EffectiveThieleSmallValues;

public record EffectiveSealedEnclosureValues<T>(
    EffectiveThieleSmallValues<T> driver,
    T enclosureVolume,
    T boxCompliance,
    T combinedCompliance,
    T systemResonance,
    T qtc,
    T boxAbsorptionResistance,
    T boxLeakageConductance
) {
}
