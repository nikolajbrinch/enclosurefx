package org.enclosurefx.ui.platform.javafx;

import java.io.File;
import java.nio.file.Path;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Window;
import org.enclosurefx.ui.workspace.SaveChangesResult;
import org.enclosurefx.ui.workspace.SaveConflictChoice;
import org.enclosurefx.ui.i18n.Messages;
import org.enclosurefx.ui.workspace.WorkspaceFileDialogs;

public final class JavaFxWorkspaceFileDialogs implements WorkspaceFileDialogs {

  private static final FileChooser.ExtensionFilter WORKSPACE_FILTER = new FileChooser.ExtensionFilter(Messages.get("workspace_file_filter"),
      "*.enclosurefx");

  @Override
  public Optional<Path> saveWorkspace(Window owner) {
    var chooser = createChooser();
    var file = chooser.showSaveDialog(owner);

    return Optional.ofNullable(file).map(File::toPath);
  }

  @Override
  public Optional<Path> openWorkspace(Window owner) {
    var chooser = createChooser();
    var file = chooser.showOpenDialog(owner);

    return Optional.ofNullable(file).map(File::toPath);
  }

  private FileChooser createChooser() {
    var chooser = new FileChooser();

    chooser.getExtensionFilters().add(WORKSPACE_FILTER);

    chooser.setSelectedExtensionFilter(WORKSPACE_FILTER);

    return chooser;
  }

  @Override
  public void showWorkspaceAlreadyOpen(Window owner, String workspaceName) {
    var alert = new Alert(Alert.AlertType.WARNING);
    alert.initOwner(owner);
    alert.setTitle(Messages.get("workspace_already_open_title"));
    alert.setHeaderText(Messages.get("workspace_already_open_header", workspaceName));
    alert.setContentText(Messages.get("workspace_already_open_content"));
    alert.showAndWait();
  }

  @Override
  public void showWorkspaceNotFound(Window owner, Path path) {
    var alert = new Alert(Alert.AlertType.WARNING);
    if (owner != null) {
      alert.initOwner(owner);
    }
    alert.setTitle(Messages.get("workspace_missing_title"));
    alert.setHeaderText(Messages.get("workspace_missing_header"));
    alert.setContentText(Messages.get("workspace_missing_content", path));
    alert.showAndWait();
  }

  @Override
  public void showWorkspaceSaveError(Window owner, Path path, Throwable cause) {
    var alert = new Alert(Alert.AlertType.ERROR);
    if (owner != null) {
      alert.initOwner(owner);
    }
    alert.setTitle(Messages.get("workspace_save_error_title"));
    alert.setHeaderText(Messages.get("workspace_save_error_header", path));
    var detail = cause;
    while (detail.getCause() != null && detail.getCause() != detail) {
      detail = detail.getCause();
    }
    var reason = detail.getMessage();
    alert.setContentText(Messages.get("workspace_save_error_content",
        reason == null || reason.isBlank() ? detail.getClass().getSimpleName() : reason));
    alert.showAndWait();
  }

  @Override
  public void showWorkspaceOpenError(Window owner, Path path, Throwable cause) {
    var alert = new Alert(Alert.AlertType.ERROR);
    if (owner != null) {
      alert.initOwner(owner);
    }
    alert.setTitle(Messages.get("workspace_open_error_title"));
    alert.setHeaderText(Messages.get("workspace_open_error_header", path));
    var detail = cause;
    while (detail.getCause() != null && detail.getCause() != detail) {
      detail = detail.getCause();
    }
    var reason = detail.getMessage();
    var explanation = reason == null || reason.isBlank()
        ? detail.getClass().getSimpleName() : reason;
    alert.setContentText(Messages.get("workspace_open_error_content", explanation));
    alert.showAndWait();
  }

  @Override
  public SaveConflictChoice confirmWorkspaceSaveConflict(Window owner, Path destination) {
    var alert = new Alert(Alert.AlertType.WARNING);
    if (owner != null) {
      alert.initOwner(owner);
    }
    alert.setTitle(Messages.get("workspace_conflict_title"));
    alert.setHeaderText(Messages.get("workspace_conflict_header", destination));
    alert.setContentText(Messages.get("workspace_conflict_choice_content"));

    var overwrite = new ButtonType(Messages.get("workspace_conflict_overwrite"), ButtonBar.ButtonData.YES);
    var saveAs = new ButtonType(Messages.get("workspace_conflict_save_as"), ButtonBar.ButtonData.NO);
    var cancel = new ButtonType(Messages.get("workspace_save_changes_cancel"), ButtonBar.ButtonData.CANCEL_CLOSE);
    alert.getButtonTypes().setAll(overwrite, saveAs, cancel);
    var choice = alert.showAndWait();
    if (choice.isPresent() && choice.get() == overwrite) {
      return SaveConflictChoice.OVERWRITE;
    }
    if (choice.isPresent() && choice.get() == saveAs) {
      return SaveConflictChoice.SAVE_AS;
    }
    return SaveConflictChoice.CANCEL;
  }

  @Override
  public SaveChangesResult confirmSaveChanges(Window owner, String workspaceName) {
    var alert = new Alert(Alert.AlertType.CONFIRMATION);

    alert.initOwner(owner);
    alert.initModality(Modality.WINDOW_MODAL);
    alert.setTitle(Messages.get("workspace_save_changes_title"));
    alert.setHeaderText(Messages.get("workspace_save_changes_header", workspaceName));

    var save = new ButtonType(Messages.get("workspace_save_changes_save"), ButtonBar.ButtonData.YES);
    var discard = new ButtonType(Messages.get("workspace_save_changes_discard"), ButtonBar.ButtonData.NO);
    var cancel = new ButtonType(Messages.get("workspace_save_changes_cancel"), ButtonBar.ButtonData.CANCEL_CLOSE);

    alert.getButtonTypes().setAll(save, discard, cancel);

    var result = alert.showAndWait();

    if (result.isEmpty() || result.get() == cancel) {
      return SaveChangesResult.CANCEL;
    }

    if (result.get() == save) {
      return SaveChangesResult.SAVE;
    }

    return SaveChangesResult.DISCARD;
  }
}
