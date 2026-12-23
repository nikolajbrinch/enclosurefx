package org.enclosurefx.catalog.generator;

import org.enclosurefx.domain.catalog.DriverCatalogEntry;
import org.enclosurefx.domain.catalog.DriverSource;
import org.enclosurefx.application.services.DriverService;
import org.enclosurefx.driver.importing.DriverParser;
import org.enclosurefx.driver.importing.DriverMapper;

public final class DriverBootstrap {

  private final DriverSource source;
  private final DriverService repository;
  private final DriverParser parser;
  private final DriverMapper mapper;

  public DriverBootstrap(
      DriverSource source,
      DriverService repository,
      DriverParser parser,
      DriverMapper mapper
  ) {
    this.source = source;
    this.repository = repository;
    this.parser = parser;
    this.mapper = mapper;
  }

  public void initialize() throws Exception {
    for (var row : parser.parse()) {
      var driver = mapper.toDomain(row);
      var existingId = repository.findMatchingId(source, driver);

      if (existingId.isPresent()) {
        repository.update(
            new DriverCatalogEntry(existingId.get(), source, driver));
      } else {
        repository.save(source, driver);
      }
    }
  }
}
