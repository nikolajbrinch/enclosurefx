package org.enclosurefx.catalog.v1;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.Objects;
import org.enclosurefx.domain.catalog.DriverCatalogEntry;
import tools.jackson.databind.ObjectMapper;

/**
 * Versioned distribution format for the driver catalog, independent of
 * workspace serialization and of the offline catalog generator.
 */
public final class DriverCatalogCodec {
  public static final String FORMAT = "enclosurefx-driver-catalog";
  public static final int VERSION = 1;

  private final ObjectMapper objectMapper = new ObjectMapper();
  private final DriverCatalogEntryDocumentMapper entryMapper =
      DriverCatalogEntryMapperFactory.create();

  public List<DriverCatalogEntry> read(InputStream input) throws IOException {
    var document = objectMapper.readValue(Objects.requireNonNull(input),
        BundledDriverCatalogDocument.class);
    if (!FORMAT.equals(document.format())) {
      throw new IllegalArgumentException("Unsupported driver catalog format: " + document.format());
    }
    if (document.version() != VERSION) {
      throw new IllegalArgumentException("Unsupported driver catalog version: " + document.version());
    }
    return document.drivers().stream().map(entryMapper::toDomain).toList();
  }

  public void write(OutputStream output, List<DriverCatalogEntry> entries) throws IOException {
    var document = new BundledDriverCatalogDocument(FORMAT, VERSION,
        List.copyOf(entries).stream().map(entryMapper::toDocument).toList());
    objectMapper.writerWithDefaultPrettyPrinter().writeValue(
        Objects.requireNonNull(output), document);
  }
}
