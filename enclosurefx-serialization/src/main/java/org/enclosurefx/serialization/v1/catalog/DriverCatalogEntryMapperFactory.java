package org.enclosurefx.serialization.v1.catalog;

import org.enclosurefx.serialization.v1.driver.DriverDocumentMapperFactory;

public final class DriverCatalogEntryMapperFactory {

  private DriverCatalogEntryMapperFactory() {
  }

  public static DriverCatalogEntryDocumentMapper create() {
    return new DriverCatalogEntryDocumentMapper(DriverDocumentMapperFactory.create());
  }
}
