package org.enclosurefx.application.settings;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import org.enclosurefx.platform.filesystem.AtomicFileWriter;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.dataformat.yaml.YAMLFactory;

public final class FileApplicationSettingsStore implements ApplicationSettingsStore {

  private final Path file;

  private final ObjectMapper mapper = new ObjectMapper(new YAMLFactory());

  private final ApplicationSettingsDocumentMapper documentMapper = new ApplicationSettingsDocumentMapper();

  public FileApplicationSettingsStore(Path file) {
    this.file = Objects.requireNonNull(file);
  }

  @Override
  public ApplicationSettings load() {
    if (Files.notExists(file)) {
      return ApplicationSettings.defaults();
    }

    var document = mapper.readValue(file.toFile(), ApplicationSettingsDocument.class);

    return documentMapper.fromDocument(document);
  }

  @Override
  public void save(ApplicationSettings settings) {
    try {
      Files.createDirectories(file.getParent());

      var document = documentMapper.toDocument(settings);
      AtomicFileWriter.write(file, temporary -> mapper.writeValue(temporary.toFile(), document));
    } catch (IOException e) {
      throw new IllegalStateException("Could not save settings: " + file, e);
    }
  }
}
