package org.enclosurefx.physics.sealed.calculations;

import org.enclosurefx.domain.enclosure.SealedEnclosure;
import org.enclosurefx.domain.loudspeaker.Loudspeaker;
import org.enclosurefx.physics.calculations.EffectiveDriverResolver;
import org.enclosurefx.physics.sealed.formulas.SealedEnclosureFormulas;

public final class SealedLoudspeakerCalculator {

  private final EffectiveDriverResolver effectiveDriverResolver;

  public SealedLoudspeakerCalculator(
      EffectiveDriverResolver effectiveDriverResolver
  ) {
    this.effectiveDriverResolver = effectiveDriverResolver;
  }

  public SealedLoudspeakerResult calculate(Loudspeaker loudspeaker) {
    if (!(loudspeaker.enclosure() instanceof SealedEnclosure enclosure)) {
      throw new IllegalArgumentException(
          "Loudspeaker must use a sealed enclosure"
      );
    }

    var driver = loudspeaker.driver();

    var effectiveDriver = effectiveDriverResolver.resolve(
        driver,
        loudspeaker.driverConfiguration()
    );

    var parameters = effectiveDriver.parameters();

    var netVolume = enclosure.netVolume()
        .optional()
        .orElseThrow(() ->
            new IllegalStateException("Enclosure net volume is missing")
        );

    return new SealedLoudspeakerResult(
        SealedEnclosureFormulas.fc(
            parameters.fs().optional().orElseThrow(),
            parameters.vas().optional().orElseThrow(),
            netVolume
        ),
        SealedEnclosureFormulas.qtc(
            parameters.qts().optional().orElseThrow(),
            parameters.vas().optional().orElseThrow(),
            netVolume
        )
    );
  }
}
