package org.enclosurefx.serialization.v1.loudspeaker;

import org.enclosurefx.domain.loudspeaker.LoudspeakerDesign;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.domain.signal.Signal;
import org.enclosurefx.serialization.v1.filter.FilterEntryDocumentMapper;
import org.enclosurefx.serialization.v1.math.ValueDocumentMapper;
import org.enclosurefx.serialization.v1.parameters.ParameterValueDocumentMapper;
import org.enclosurefx.serialization.v1.quantity.VoltageMapper;

public final class LoudspeakerDesignDocumentMapper {

  private final ValueDocumentMapper valueDocumentMapper;
  private final ParameterValueDocumentMapper parameterValueDocumentMapper;
  private final VoltageMapper voltageMapper;
  private final LoudspeakerDocumentMapper loudspeakerMapper;
  private final FilterEntryDocumentMapper filterEntryMapper;

  public LoudspeakerDesignDocumentMapper(
      ValueDocumentMapper valueDocumentMapper,
      ParameterValueDocumentMapper parameterValueDocumentMapper,
      VoltageMapper voltageMapper,
      LoudspeakerDocumentMapper loudspeakerMapper,
      FilterEntryDocumentMapper filterEntryMapper
  ) {
    this.valueDocumentMapper = valueDocumentMapper;
    this.parameterValueDocumentMapper = parameterValueDocumentMapper;
    this.voltageMapper = voltageMapper;
    this.loudspeakerMapper = loudspeakerMapper;
    this.filterEntryMapper = filterEntryMapper;
  }

  public LoudspeakerDesignDocument toDocument(LoudspeakerDesign design) {
    return new LoudspeakerDesignDocument(
        design.id().value(),
        loudspeakerMapper.toDocument(design.loudspeaker()),
        parameterValueDocumentMapper.toDocument(
            design.signal(),
            this::toDocument
        ),
        design.filters()
            .stream()
            .map(filterEntryMapper::toDocument)
            .toList()
    );
  }

  public LoudspeakerDesign toDomain(
      LoudspeakerDesignDocument document
  ) {
    return new LoudspeakerDesign(
        new LoudspeakerDesignId(document.id()),
        loudspeakerMapper.toDomain(document.loudspeaker()),
        parameterValueDocumentMapper.toDomain(
            document.signal(),
            this::toDomain),
        document.filters()
            .stream()
            .map(filterEntryMapper::toDomain)
            .toList()
    );
  }

  private SignalDocument toDocument(Signal signal) {
    return new SignalDocument(
        parameterValueDocumentMapper.toDocument(
            signal.voltage(),
            voltage -> valueDocumentMapper.toDocument(voltageMapper.map(voltage))
        )
    );
  }

  private Signal toDomain(SignalDocument signal) {
    return new Signal(
        parameterValueDocumentMapper.toDomain(
            signal.voltage(),
            voltage -> voltageMapper.map(valueDocumentMapper.toDomain(voltage))
        )
    );
  }
}
