package org.enclosurefx.serialization.v1.serialization;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;
import org.enclosurefx.platform.filesystem.AtomicFileWriter;
import org.enclosurefx.platform.filesystem.FileVersion;
import org.enclosurefx.serialization.v1.WorkspaceSerializationException;
import org.enclosurefx.serialization.v1.WorkspaceSerializer;
import org.enclosurefx.workspace.Workspace;
import org.enclosurefx.serialization.v1.workspace.WorkspaceDocument;
import org.enclosurefx.serialization.v1.workspace.WorkspaceDocumentMapper;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

public final class JacksonWorkspaceSerializer
    implements WorkspaceSerializer {

  private static final String FORMAT =
      "enclosurefx-workspace";

  private static final int CURRENT_VERSION = 1;

  private final ObjectMapper objectMapper;
  private final WorkspaceDocumentMapper v1Mapper;

  public JacksonWorkspaceSerializer(ObjectMapper objectMapper, WorkspaceDocumentMapper v1Mapper) {
    this.objectMapper = Objects.requireNonNull(objectMapper);
    this.v1Mapper = Objects.requireNonNull(v1Mapper);
  }

  @Override
  public void write(Path path, Workspace workspace) {
    var document = v1Mapper.toDocument(workspace);

    JsonNode tree = objectMapper.valueToTree(document);

    var serialized =
        new SerializedWorkspace(
            FORMAT,
            CURRENT_VERSION,
            tree
        );

    try {
      AtomicFileWriter.write(path,
          temporary -> objectMapper.writerWithDefaultPrettyPrinter()
              .writeValue(temporary.toFile(), serialized));
    } catch (IOException | RuntimeException failure) {
      throw new WorkspaceSerializationException(
          "Could not atomically save workspace to " + path, failure);
    }
  }

  @Override
  public void writeIfUnchanged(Path path, Workspace workspace, FileVersion expected) {
    var document = v1Mapper.toDocument(workspace);
    var tree = objectMapper.valueToTree(document);
    var serialized = new SerializedWorkspace(FORMAT, CURRENT_VERSION, tree);

    try {
      AtomicFileWriter.writeIfUnchanged(path, expected,
          temporary -> objectMapper.writerWithDefaultPrettyPrinter()
              .writeValue(temporary.toFile(), serialized));
    } catch (IOException | RuntimeException failure) {
      throw new WorkspaceSerializationException(
          "Could not safely save workspace to " + path, failure);
    }
  }

  @Override
  public Workspace read(Path path) {
    var serialized =
        objectMapper.readValue(
            path.toFile(),
            SerializedWorkspace.class
        );

    validateFormat(serialized);

    return switch (serialized.version()) {
      case 1 -> readV1(serialized.workspace());

      default -> throw new WorkspaceSerializationException(
          "Unsupported workspace version: "
              + serialized.version()
      );
    };
  }

  private Workspace readV1(JsonNode workspace) {
    var document =
        objectMapper.treeToValue(
            workspace,
            WorkspaceDocument.class
        );

    return v1Mapper.fromDocument(document);
  }

  private void validateFormat(SerializedWorkspace serialized) {
    if (!FORMAT.equals(serialized.format())) {
      throw new WorkspaceSerializationException("Unsupported workspace format: " + serialized.format());
    }
  }
}
