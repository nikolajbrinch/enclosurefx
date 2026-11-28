package org.enclosurefx.serialization.v1.workspace;

import org.enclosurefx.workspace.Workspace;
import org.enclosurefx.workspace.WorkspaceId;
import org.enclosurefx.serialization.v1.loudspeaker.LoudspeakerDesignDocumentMapper;


public final class WorkspaceDocumentMapper {

  private final WorkspacePreferencesDocumentMapper workspacePreferencesDocumentMapper = new WorkspacePreferencesDocumentMapper();
  private final WorkspaceStateDocumentMapper workspaceStateDocumentMapper = new WorkspaceStateDocumentMapper();
  private final LoudspeakerDesignDocumentMapper designMapper;


  public WorkspaceDocumentMapper(LoudspeakerDesignDocumentMapper designMapper) {
    this.designMapper = designMapper;
  }

  public WorkspaceDocument toDocument(Workspace workspace) {
    return new WorkspaceDocument(workspace.id().value(), workspace.name(),
        workspacePreferencesDocumentMapper.toDocument(workspace.preferences()),
        workspaceStateDocumentMapper.toDocument(workspace.state()),
        workspace.designs().stream().map(designMapper::toDocument).toList());
  }

  public Workspace fromDocument(WorkspaceDocument document) {
    return new Workspace(new WorkspaceId(document.id()),
        document.name(),
        workspacePreferencesDocumentMapper.fromDocument(document.preferences()),
        workspaceStateDocumentMapper.fromDocument(document.state()),
        document.designs().stream().map(designMapper::toDomain).toList());
  }
}
