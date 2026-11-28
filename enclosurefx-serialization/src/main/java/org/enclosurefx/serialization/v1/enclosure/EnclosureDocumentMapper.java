package org.enclosurefx.serialization.v1.enclosure;

import org.enclosurefx.domain.enclosure.Enclosure;
import org.enclosurefx.domain.enclosure.SealedEnclosure;
import org.enclosurefx.domain.enclosure.VentedEnclosure;

public final class EnclosureDocumentMapper {

  private final SealedEnclosureDocumentMapper sealedMapper;
  private final VentedEnclosureDocumentMapper ventedMapper;

  public EnclosureDocumentMapper(SealedEnclosureDocumentMapper sealedMapper, VentedEnclosureDocumentMapper ventedMapper) {
    this.sealedMapper = sealedMapper;
    this.ventedMapper = ventedMapper;
  }

  public EnclosureDocument toDocument(Enclosure enclosure) {
    return switch (enclosure) {
      case SealedEnclosure sealed -> sealedMapper.toDocument(sealed);
      case VentedEnclosure vented -> ventedMapper.toDocument(vented);
    };
  }

  public Enclosure toDomain(EnclosureDocument document) {
    return switch (document) {
      case SealedEnclosureDocument sealed -> sealedMapper.toDomain(sealed);
      case VentedEnclosureDocument vented -> ventedMapper.toDomain(vented);
    };
  }
}
