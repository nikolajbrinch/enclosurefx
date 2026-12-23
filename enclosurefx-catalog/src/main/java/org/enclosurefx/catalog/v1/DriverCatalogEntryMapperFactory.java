package org.enclosurefx.catalog.v1;

import org.enclosurefx.model.codec.v1.driver.DriverDocumentMapperFactory;

public final class DriverCatalogEntryMapperFactory {

  private DriverCatalogEntryMapperFactory() {
  }

  public static DriverCatalogEntryDocumentMapper create() {
    return new DriverCatalogEntryDocumentMapper(DriverDocumentMapperFactory.create());
  }
}
