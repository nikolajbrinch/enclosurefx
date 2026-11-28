package org.enclosurefx.domain.loudspeaker;

import java.util.List;
import org.enclosurefx.domain.filter.FilterEntry;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.signal.Signal;

public record LoudspeakerDesign(
    LoudspeakerDesignId id,
    Loudspeaker loudspeaker,
    ParameterValue<Signal> signal,
    List<FilterEntry> filters) {

  public LoudspeakerDesign {
    filters = List.copyOf(filters);
  }

  public LoudspeakerDesign withLoudspeaker(Loudspeaker loudspeaker) {
    return new LoudspeakerDesign(
        id,
        loudspeaker,
        signal,
        filters
    );
  }

  public LoudspeakerDesign withFilters(List<FilterEntry> filters) {
    return new LoudspeakerDesign(
        id,
        loudspeaker,
        signal,
        filters
    );
  }

  public LoudspeakerDesign withSignal(ParameterValue<Signal> signal) {
    return new LoudspeakerDesign(
        id,
        loudspeaker,
        signal,
        filters
    );
  }

}
