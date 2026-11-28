package org.enclosurefx.physics.vented;

import org.enclosurefx.physics.EffectiveThieleSmallValues;

public record ResolvedVentedInput<T>(
    EffectiveThieleSmallValues<T> driver,
    T enclosureVolume,
    T tuning,
    T qa,
    T ql,
    T qp,
    T portArea
) {
}

