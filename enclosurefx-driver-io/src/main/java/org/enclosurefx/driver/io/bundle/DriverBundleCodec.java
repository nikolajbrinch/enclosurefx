package org.enclosurefx.driver.io.bundle;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.Objects;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import org.enclosurefx.driver.catalog.domain.DriverCatalogEntry;
import org.enclosurefx.serialization.v1.catalog.BundledDriverCatalogDocument;
import org.enclosurefx.serialization.v1.catalog.DriverCatalogEntryDocumentMapper;
import org.enclosurefx.serialization.v1.catalog.DriverCatalogEntryMapperFactory;
import org.enclosurefx.serialization.v1.serialization.ObjectMapperFactory;
import tools.jackson.databind.ObjectMapper;

/**
 * Shared driver-bundle I/O for the offline generator and the application.
 * Reuses the existing Driver serializer; does not copy or move workspace DTOs.
 */
public final class DriverBundleCodec {
  public static final String FORMAT = "enclosurefx-driver-catalog";
  public static final int VERSION = 2;
  private static final int LEGACY_VERSION = 1;

  private final ObjectMapper objectMapper = ObjectMapperFactory.create();
  private final DriverCatalogEntryDocumentMapper mapper =
      DriverCatalogEntryMapperFactory.create();

  /** Read an uncompressed versioned driver bundle. */
  public List<DriverCatalogEntry> read(InputStream input) throws IOException {
    var document = objectMapper.readValue(Objects.requireNonNull(input),
        BundledDriverCatalogDocument.class);
    if (!FORMAT.equals(document.format())) {
      throw new IllegalArgumentException("Unexpected driver bundle format: " + document.format());
    }
    if (document.version() != VERSION && document.version() != LEGACY_VERSION) {
      throw new IllegalArgumentException("Unsupported driver bundle version: " + document.version());
    }
    return document.drivers().stream().map(mapper::toDomain).toList();
  }

  /** Write an uncompressed versioned driver bundle. */
  public void write(OutputStream output, List<DriverCatalogEntry> entries) throws IOException {
    var document = new BundledDriverCatalogDocument(FORMAT, VERSION,
        List.copyOf(entries).stream().map(mapper::toDocument).toList());
    objectMapper.writerWithDefaultPrettyPrinter()
        .writeValue(Objects.requireNonNull(output), document);
  }

  /** Read .json.gz. The input stream is closed after reading. */
  public List<DriverCatalogEntry> readCompressed(InputStream input) throws IOException {
    try (var gzip = new GZIPInputStream(Objects.requireNonNull(input))) {
      return read(gzip);
    }
  }

  /** Write .json.gz. The output stream is closed after writing. */
  public void writeCompressed(OutputStream output, List<DriverCatalogEntry> entries)
      throws IOException {
    try (var gzip = new GZIPOutputStream(Objects.requireNonNull(output))) {
      write(gzip, entries);
    }
  }
}
