package org.enclosurefx.ui.menu;

import java.nio.file.Path;

import org.enclosurefx.application.platform.ApplicationFiles;

public final class RecentWorkspaceFormatter {

  private final Path home = Path.of(System.getProperty("user.home")).toAbsolutePath().normalize();

  public String format(Path path) {
    var absolute = path.toAbsolutePath().normalize();

    var name = ApplicationFiles.workspaceName(absolute.getFileName().toString());

    var parent = absolute.getParent();

    return parent == null ? name : name + " [" + formatPath(parent) + "]";
  }

  private String formatPath(Path path) {
    if (path.startsWith(home)) {
      var relative = home.relativize(path);

      return relative.getNameCount() == 0 ? "~" : "~/" + relative;
    }

    return path.toString();
  }
}
