package org.enclosurefx.driver.io.bundle.v1;

import org.enclosurefx.driver.io.bundle.v1.driver.DriverDocumentMapperFactory;

public final class DriverCatalogEntryMapperFactory {

  private DriverCatalogEntryMapperFactory() {
  }

  public static DriverCatalogEntryDocumentMapper create() {
    return new DriverCatalogEntryDocumentMapper(DriverDocumentMapperFactory.create());
  }
}
