package org.enclosurefx.physics.vented;

public record PreparedVentedModel<T>(
    ResolvedVentedInput<T> input,
    T boxCompliance,
    T ventMass,
    T boxLossConductance,
    T ventResistance
) {
}
