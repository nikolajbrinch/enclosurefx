package org.enclosurefx.physics;

public record EffectiveDriverCharacteristicsValues<T>(
    T referenceEfficiency,
    T sensitivity,
    T voltageSensitivity
) {
}
