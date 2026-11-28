package org.enclosurefx.physics;

public record EffectiveDriverValues<T>(
    EffectiveThieleSmallValues<T> parameters,
    EffectiveDriverCharacteristicsValues<T> characteristics
) {
}
