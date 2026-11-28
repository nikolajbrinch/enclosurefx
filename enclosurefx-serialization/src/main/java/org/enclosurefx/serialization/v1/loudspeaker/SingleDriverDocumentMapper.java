package org.enclosurefx.serialization.v1.loudspeaker;

import org.enclosurefx.domain.loudspeaker.SingleDriver;

public final class SingleDriverDocumentMapper {

  public SingleDriverDocument toDocument(SingleDriver driver) {
    return new SingleDriverDocument();
  }

  public SingleDriver toDomain(SingleDriverDocument document) {
    return new SingleDriver();
  }
}
