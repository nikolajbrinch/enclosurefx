package org.enclosurefx.application.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.enclosurefx.domain.catalog.DriverSource;
import org.enclosurefx.persistence.v1.V1DatabaseInitializer;
import org.enclosurefx.persistence.v1.repositories.V1RepositoryFactory;
import org.junit.jupiter.api.Test;

/** User-selected files and the bundle generator share exactly the same parsers. */
final class DriverFileImportServiceTest {
  @Test
  void importsWinIsdAndVituixCadFilesIntoUserDatabase() throws Exception {
    var database = new org.hsqldb.jdbc.JDBCDataSource();
    database.setUrl("jdbc:hsqldb:mem:file_import_" + UUID.randomUUID().toString().replace("-", ""));
    database.setUser("SA");
    database.setPassword("");
    try (var connection = database.getConnection()) {
      new V1DatabaseInitializer().initialize(connection);
    }
    var repositories = new V1RepositoryFactory(database);
    var drivers = new DriverService(repositories.createDriverRepository(),
        repositories.createManufacturerRepository(), repositories::inTransaction);
    var service = new DriverFileImportService(drivers);

    try (var source = DriverFileImportServiceTest.class.getResourceAsStream(
        "/drivers/winisd-test/Adire Audio AV3.wdr")) {
      assertNotNull(source);
      var id = service.importWinIsd(source);
      var entry = drivers.findById(id).orElseThrow();
      assertEquals(DriverSource.USER, entry.source());
      assertEquals("AV3", entry.driver().model());
    }

    var tsv = """
        Manufacturer\tModel\tType\tStatus\tSize [in]\tRe [ohm]\tfs [Hz]\tQms\tQes\tQts
        Eighteen Sound\t10NW650\tW\tActive\t10\t5\t51\t8\t0.29\t0.28
        """;
    var ids = service.importVituixCad(
        new ByteArrayInputStream(tsv.getBytes(StandardCharsets.UTF_8)));
    assertEquals(1, ids.size());
    var entry = drivers.findById(ids.getFirst()).orElseThrow();
    assertEquals(DriverSource.USER, entry.source());
    assertEquals("10NW650", entry.driver().model());
    assertEquals(2, drivers.findBySource(DriverSource.USER).size());
  }
}
