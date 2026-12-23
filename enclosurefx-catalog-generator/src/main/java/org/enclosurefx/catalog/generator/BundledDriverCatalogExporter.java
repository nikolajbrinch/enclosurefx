package org.enclosurefx.catalog.generator;

import java.io.FileOutputStream;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Connection;
import java.util.UUID;
import javax.sql.DataSource;
import java.io.OutputStream;
import java.nio.file.Path;
import java.util.zip.GZIPOutputStream;
import org.enclosurefx.catalog.v1.DriverCatalogCodec;
import org.enclosurefx.application.services.DriverService;
import org.enclosurefx.domain.catalog.DriverSource;
import org.enclosurefx.persistence.v1.V1DatabaseInitializer;
import org.enclosurefx.persistence.v1.repositories.V1RepositoryFactory;

public final class BundledDriverCatalogExporter {

  public static void main(String[] args)
      throws Exception {

    if (args.length != 1) {
      throw new IllegalArgumentException("Usage: BundledDriverCatalogExporter <output.json.gz>");
    }
    var output = Path.of(args[0]);
    if (output.getParent() != null) {
      java.nio.file.Files.createDirectories(output.getParent());
    }
    var dataSource = inMemoryDataSource();
    try (var connection = dataSource.getConnection()) {
      new V1DatabaseInitializer().initialize(connection);
    }

    {



      var repositories = new V1RepositoryFactory(dataSource);

      var driverService = new DriverService(
          repositories.createDriverRepository(),
          repositories.createManufacturerRepository(),
          repositories::inTransaction
      );

      var maintenance = BundledDriverMaintenanceFactory.create(driverService);
      maintenance.initialize();

      var drivers =
          driverService
              .findIdsBySource(DriverSource.SYSTEM)
              .stream()
              .map(id -> {
                var entry = driverService
                    .findById(id)
                    .orElseThrow(() ->
                        new IllegalStateException(
                            "Driver not found: " + id
                        )
                    );

                return entry;
              })
              .toList();

      try (OutputStream gzipOut = new GZIPOutputStream(
          new FileOutputStream(output.toFile()))) {
        new DriverCatalogCodec().write(gzipOut, drivers);
      }

      System.out.println(
          "Exported "
              + drivers.size()
              + " bundled drivers"
      );
    }
  }
  private static DataSource inMemoryDataSource() {
    var url = "jdbc:hsqldb:mem:catalog_export_" + UUID.randomUUID().toString().replace("-", "");
    return new DataSource() {
      @Override public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, "SA", "");
      }
      @Override public Connection getConnection(String user, String password) throws SQLException {
        return DriverManager.getConnection(url, user, password);
      }
      @Override public java.io.PrintWriter getLogWriter() { return null; }
      @Override public void setLogWriter(java.io.PrintWriter out) {}
      @Override public void setLoginTimeout(int seconds) {}
      @Override public int getLoginTimeout() { return 0; }
      @Override public java.util.logging.Logger getParentLogger() {
        return java.util.logging.Logger.getGlobal();
      }
      @Override public <T> T unwrap(Class<T> type) throws SQLException {
        throw new SQLException("Unsupported");
      }
      @Override public boolean isWrapperFor(Class<?> type) { return false; }
    };
  }

}
