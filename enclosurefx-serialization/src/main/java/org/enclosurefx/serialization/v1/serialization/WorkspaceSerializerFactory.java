package org.enclosurefx.serialization.v1.serialization;

import org.enclosurefx.serialization.v1.WorkspaceSerializer;
import org.enclosurefx.serialization.v1.driver.DriverDocumentMapperFactory;
import org.enclosurefx.serialization.v1.enclosure.EnclosureDocumentMapperFactory;
import org.enclosurefx.serialization.v1.workspace.WorkspaceDocumentMapperFactory;

public final class WorkspaceSerializerFactory {

  private WorkspaceSerializerFactory() {
  }

  public static WorkspaceSerializer create() {
    return new JacksonWorkspaceSerializer(ObjectMapperFactory.create(),
        WorkspaceDocumentMapperFactory.create(DriverDocumentMapperFactory.create(), EnclosureDocumentMapperFactory.create()));
  }
}
