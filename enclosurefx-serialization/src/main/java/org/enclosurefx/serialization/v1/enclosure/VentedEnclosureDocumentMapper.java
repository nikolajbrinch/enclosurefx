package org.enclosurefx.serialization.v1.enclosure;

import org.enclosurefx.domain.enclosure.VentedEnclosure;
import org.enclosurefx.serialization.v1.math.ValueDocumentMapper;
import org.enclosurefx.serialization.v1.parameters.ParameterValueDocumentMapper;
import org.enclosurefx.serialization.v1.port.PortDocumentMapper;
import org.enclosurefx.serialization.v1.quantity.FrequencyMapper;
import org.enclosurefx.serialization.v1.quantity.QFactorMapper;
import org.enclosurefx.serialization.v1.quantity.VolumeMapper;

public final class VentedEnclosureDocumentMapper {

  private final VolumeMapper volumeMapper;
  private final QFactorMapper qFactoryMapper;
  private final ValueDocumentMapper valueDocumentMapper;
  private final ParameterValueDocumentMapper parameterValueDocumentMapper;
  private final EnclosureLossesDocumentMapper enclosureLossesDocumentMapper;
  private final PortDocumentMapper portDocumentMapper;
  private final FrequencyMapper frequencyMapper;

  public VentedEnclosureDocumentMapper(
      VolumeMapper volumeMapper,
      FrequencyMapper frequencyMapper,
      QFactorMapper qFactoryMapper,
      ValueDocumentMapper valueDocumentMapper,
      ParameterValueDocumentMapper parameterValueDocumentMapper,
      EnclosureLossesDocumentMapper enclosureLossesDocumentMapper,
      PortDocumentMapper portDocumentMapper
  ) {
    this.volumeMapper = volumeMapper;
    this.frequencyMapper = frequencyMapper;
    this.qFactoryMapper = qFactoryMapper;
    this.valueDocumentMapper = valueDocumentMapper;
    this.parameterValueDocumentMapper = parameterValueDocumentMapper;
    this.enclosureLossesDocumentMapper = enclosureLossesDocumentMapper;
    this.portDocumentMapper = portDocumentMapper;
  }

  public VentedEnclosureDocument toDocument(
      VentedEnclosure enclosure
  ) {
    return new VentedEnclosureDocument(
        parameterValueDocumentMapper.toDocument(
            enclosure.netVolume(),
            volume -> valueDocumentMapper.toDocument(volumeMapper.map(volume))
        ),
        enclosureLossesDocumentMapper.toDocument(
            enclosure.losses()
        ),
        parameterValueDocumentMapper.toDocument(
            enclosure.tuning(),
            frequency -> valueDocumentMapper.toDocument(frequencyMapper.map(frequency))
        ),
        portDocumentMapper.toDocument(
            enclosure.port()
        ),
        parameterValueDocumentMapper.toDocument(
            enclosure.qp(),
            qp -> valueDocumentMapper.toDocument(qFactoryMapper.map(qp))
        )
    );
  }

  public VentedEnclosure toDomain(
      VentedEnclosureDocument document
  ) {
    return new VentedEnclosure(
        parameterValueDocumentMapper.toDomain(
            document.netVolume(),
            valueDocument -> volumeMapper.map(valueDocumentMapper.toDomain(valueDocument))
        ),
        enclosureLossesDocumentMapper.toDomain(
            document.losses()
        ),
        parameterValueDocumentMapper.toDomain(
            document.tuning(),
            valueDocument -> frequencyMapper.map(valueDocumentMapper.toDomain(valueDocument))
        ),
        portDocumentMapper.toDomain(
            document.port()
        ),
        parameterValueDocumentMapper.toDomain(
            document.qp(),
            valueDocument -> qFactoryMapper.map(valueDocumentMapper.toDomain(valueDocument))
        )
    );
  }
}
