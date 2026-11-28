package org.enclosurefx.physics;

import org.enclosurefx.domain.quantity.Frequency;
import org.jspecify.annotations.Nullable;

public record FrequencyResponseMetrics(
    @Nullable Frequency f3,
    @Nullable Frequency f6,
    @Nullable Frequency f10
) {

}
