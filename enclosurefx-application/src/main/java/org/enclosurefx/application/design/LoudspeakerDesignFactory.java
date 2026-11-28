package org.enclosurefx.application.design;

import static org.enclosurefx.domain.parameter.Parameters.missing;

import java.util.List;
import org.enclosurefx.domain.enclosure.SealedEnclosure;
import org.enclosurefx.domain.loudspeaker.Loudspeaker;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesign;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.domain.loudspeaker.SingleDriver;

public class LoudspeakerDesignFactory {

  public static LoudspeakerDesign create(String name) {
    return new LoudspeakerDesign(
        LoudspeakerDesignId.create(),
        new Loudspeaker(
            name,
            new SealedEnclosure(missing(), DesignDefaults.enclosureLosses()),
            null,
            new SingleDriver()
        ),
        DesignDefaults.signal(),
        List.of()
    );
  }

}
