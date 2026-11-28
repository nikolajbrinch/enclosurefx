package org.enclosurefx.application.platform;

public final class ApplicationFiles {

  public static final String WORKSPACE_EXTENSION = ".enclosurefx";
  public static final String SETTINGS_FILE_NAME = "settings.yaml";
  public static final String SYSTEM_DRIVER_DATABASE_FILE_NAME = "system-drivers.db";
  public static final String USER_DRIVER_DATABASE_FILE_NAME = "user-drivers.db";

  private ApplicationFiles() {
  }

  public static String workspaceName(String fileName) {
    return fileName.endsWith(WORKSPACE_EXTENSION) ? fileName.substring(0, fileName.length() - WORKSPACE_EXTENSION.length()) : fileName;
  }
}
