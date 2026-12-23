package org.enclosurefx.driver.io.bundle;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.Objects;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import org.enclosurefx.domain.catalog.DriverCatalogEntry;
import org.enclosurefx.driver.io.bundle.v1.BundledDriverCatalogDocument;
import org.enclosurefx.driver.io.bundle.v1.DriverCatalogEntryMapperFactory;
import tools.jackson.databind.ObjectMapper;

/**
 * Shared wire format for bundled drivers, independent of workspace serialization.
 *
 * <p>Accepts the existing enclosurefx-driver-catalog v1 JSON unchanged.
 * The application and the offline generator both use this codec.
 */
public final class DriverBundleCodec {
  public static final String FORMAT = "enclosurefx-driver-catalog";
  public static final int VERSION = 1;

  private final ObjectMapper objectMapper = new ObjectMapper();
  private final org.enclosurefx.driver.io.bundle.v1.DriverCatalogEntryDocumentMapper entries =
      DriverCatalogEntryMapperFactory.create();

  public List<DriverCatalogEntry> read(InputStream input) throws IOException {
    var document = objectMapper.readValue(Objects.requireNonNull(input),
        BundledDriverCatalogDocument.class);
    if (!FORMAT.equals(document.format())) {
      throw new IllegalArgumentException("Unsupported driver bundle format: " + document.format());
    }
    if (VERSION != document.version()) {
      throw new IllegalArgumentException("Unsupported driver bundle version: " + document.version());
    }
    return document.drivers().stream().map(entries::toDomain).toList();
  }

  public void write(OutputStream output, List<DriverCatalogEntry> drivers) throws IOException {
    var document = new BundledDriverCatalogDocument(FORMAT, VERSION,
        List.copyOf(drivers).stream().map(entries::toDocument).toList());
    objectMapper.writerWithDefaultPrettyPrinter()
        .writeValue(Objects.requireNonNull(output), document);
  }

  /** Read an application-bundled .json.gz directly. Closes the supplied stream. */
  public List<DriverCatalogEntry> readGzip(InputStream input) throws IOException {
    try (var gzip = new GZIPInputStream(Objects.requireNonNull(input))) {
      return read(gzip);
    }
  }

  /** Write a compressed distribution bundle. Closes the supplied stream. */
  public void writeGzip(OutputStream output, List<DriverCatalogEntry> drivers) throws IOException {
    try (var gzip = new GZIPOutputStream(Objects.requireNonNull(output))) {
      write(gzip, drivers);
    }
  }
}
