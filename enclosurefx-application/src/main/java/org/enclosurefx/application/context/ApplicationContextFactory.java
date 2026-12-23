package org.enclosurefx.application.context;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.DriverManager;
import java.util.zip.GZIPInputStream;
import org.enclosurefx.application.services.DriverService;
import org.enclosurefx.kernel.Kernel;
import org.enclosurefx.application.platform.ApplicationPaths;
import org.enclosurefx.application.settings.DefaultApplicationSettingsService;
import org.enclosurefx.application.settings.FileApplicationSettingsStore;
import org.enclosurefx.application.tools.catalog.BundledDriverCatalogImporter;
import org.enclosurefx.persistence.v1.V1DatabaseInitializer;
import org.enclosurefx.persistence.v1.repositories.V1RepositoryFactory;
import org.enclosurefx.serialization.v1.serialization.WorkspaceSerializerFactory;

public final class ApplicationContextFactory {
  private ApplicationContextFactory() {}

  public static ApplicationContext create() throws Exception {
    Path path = ApplicationPaths.driverDatabaseFile();
    Files.createDirectories(path.getParent());
    String url = "jdbc:hsqldb:file:" + path.toAbsolutePath().normalize();
    var source = new org.hsqldb.jdbc.JDBCDataSource();
    source.setUrl(url);
    source.setUser("SA");
    source.setPassword("");
    try (var connection = source.getConnection()) {
      try (var tables = connection.getMetaData().getTables(null, null, "DATABASE_VERSION", new String[]{"TABLE"})) {
        if (!tables.next()) {
          new V1DatabaseInitializer().initialize(connection);
        }
      }
    }
    var repositories = new V1RepositoryFactory(source);
    var drivers = new DriverService(repositories.createDriverRepository(), repositories.createManufacturerRepository(), repositories::inTransaction);
    var workspaceSerializer = WorkspaceSerializerFactory.create();
    var settings = new DefaultApplicationSettingsService(new FileApplicationSettingsStore(ApplicationPaths.settingsFile()));
    // HSQLDB file databases are explicitly shut down when the context closes.
    AutoCloseable database = () -> {
      try (var connection = DriverManager.getConnection(url, "SA", "");
           var statement = connection.createStatement()) {
        statement.execute("SHUTDOWN");
      }
    };
    try {
      importBundledDriverCatalog(drivers);
      // One kernel per application, independent of workspace windows.
      return new ApplicationContext(drivers, database, workspaceSerializer, settings, Kernel.create());
    } catch (Exception | Error failure) {
      try { database.close(); } catch (Exception closeFailure) { failure.addSuppressed(closeFailure); }
      throw failure;
    }
  }

  private static void importBundledDriverCatalog(DriverService drivers) throws IOException {
    try (var resource = ApplicationContextFactory.class.getResourceAsStream("/drivers/bundled-drivers.json.gz")) {
      if (resource == null) throw new IllegalStateException("Bundled driver catalog not found");
      try (var input = new GZIPInputStream(resource)) {
        new BundledDriverCatalogImporter(drivers).importFrom(input);
      }
    }
  }
}
