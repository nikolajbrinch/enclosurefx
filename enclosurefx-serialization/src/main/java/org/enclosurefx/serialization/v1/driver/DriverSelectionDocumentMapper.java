package org.enclosurefx.serialization.v1.driver;

import org.enclosurefx.domain.loudspeaker.DriverId;
import org.enclosurefx.domain.loudspeaker.DriverSelection;
import org.enclosurefx.model.codec.v1.driver.DriverDocumentMapper;

public final class DriverSelectionDocumentMapper {

  private final DriverDocumentMapper driverDocumentMapper;

  public DriverSelectionDocumentMapper(DriverDocumentMapper driverDocumentMapper) {
    this.driverDocumentMapper = driverDocumentMapper;
  }

  public DriverSelectionDocument toDocument(DriverSelection selection) {
    if (selection == null) {
      return null;
    }

    return new DriverSelectionDocument(selection.catalogId().value(), driverDocumentMapper.toDocument(selection.driver()));
  }

  public DriverSelection toDomain(DriverSelectionDocument document) {
    if (document == null) {
      return null;
    }

    return new DriverSelection(new DriverId(document.catalogId()), driverDocumentMapper.toDomain(document.driver()));
  }
}
