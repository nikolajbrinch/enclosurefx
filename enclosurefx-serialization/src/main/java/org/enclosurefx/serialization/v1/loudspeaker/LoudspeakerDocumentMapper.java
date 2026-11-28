package org.enclosurefx.serialization.v1.loudspeaker;

import org.enclosurefx.domain.loudspeaker.Loudspeaker;
import org.enclosurefx.serialization.v1.driver.DriverSelectionDocumentMapper;
import org.enclosurefx.serialization.v1.enclosure.EnclosureDocumentMapper;

public final class LoudspeakerDocumentMapper {

  private final EnclosureDocumentMapper enclosureMapper;
  private final DriverSelectionDocumentMapper driverMapper;
  private final DriverConfigurationDocumentMapper driverConfigurationMapper;

  public LoudspeakerDocumentMapper(EnclosureDocumentMapper enclosureMapper, DriverSelectionDocumentMapper driverMapper,
      DriverConfigurationDocumentMapper driverConfigurationMapper) {
    this.enclosureMapper = enclosureMapper;
    this.driverMapper = driverMapper;
    this.driverConfigurationMapper = driverConfigurationMapper;
  }

  public LoudspeakerDocument toDocument(Loudspeaker loudspeaker) {
    return new LoudspeakerDocument(loudspeaker.name(), enclosureMapper.toDocument(loudspeaker.enclosure()),
        driverMapper.toDocument(loudspeaker.driver()),
        driverConfigurationMapper.toDocument(loudspeaker.driverConfiguration()));
  }

  public Loudspeaker toDomain(LoudspeakerDocument document) {
    return new Loudspeaker(document.name(), enclosureMapper.toDomain(document.enclosure()),
        driverMapper.toDomain(document.driver()),
        driverConfigurationMapper.toDomain(document.driverConfiguration()));
  }
}
