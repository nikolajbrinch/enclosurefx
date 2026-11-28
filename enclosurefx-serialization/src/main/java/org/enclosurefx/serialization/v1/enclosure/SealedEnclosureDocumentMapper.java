package org.enclosurefx.serialization.v1.enclosure;

import org.enclosurefx.domain.enclosure.SealedEnclosure;
import org.enclosurefx.serialization.v1.math.ValueDocumentMapper;
import org.enclosurefx.serialization.v1.parameters.ParameterValueDocumentMapper;
import org.enclosurefx.serialization.v1.quantity.VolumeMapper;

public final class SealedEnclosureDocumentMapper {

  private final VolumeMapper volumeMapper;
  private final ValueDocumentMapper valueDocumentMapper;
  private final ParameterValueDocumentMapper parameterValueDocumentMapper;
  private final EnclosureLossesDocumentMapper enclosureLossesDocumentMapper;

  public SealedEnclosureDocumentMapper(
      VolumeMapper volumeMapper,
      ValueDocumentMapper valueDocumentMapper,
      ParameterValueDocumentMapper parameterValueDocumentMapper,
      EnclosureLossesDocumentMapper enclosureLossesDocumentMapper
  ) {
    this.volumeMapper = volumeMapper;
    this.valueDocumentMapper = valueDocumentMapper;
    this.parameterValueDocumentMapper = parameterValueDocumentMapper;
    this.enclosureLossesDocumentMapper = enclosureLossesDocumentMapper;
  }

  public SealedEnclosureDocument toDocument(
      SealedEnclosure enclosure) {
    return new SealedEnclosureDocument(
        parameterValueDocumentMapper.toDocument(
            enclosure.netVolume(),
            volume -> valueDocumentMapper.toDocument(
                volumeMapper.map(volume)
            )
        ),
        enclosureLossesDocumentMapper.toDocument(
            enclosure.losses()
        )
    );
  }

  public SealedEnclosure toDomain(
      SealedEnclosureDocument document
  ) {
    return new SealedEnclosure(
        parameterValueDocumentMapper.toDomain(
            document.netVolume(),
            valueDocument -> volumeMapper.map(
                valueDocumentMapper.toDomain(
                    valueDocument
                )
            )
        ),
        enclosureLossesDocumentMapper.toDomain(
            document.losses()
        )
    );
  }
}
