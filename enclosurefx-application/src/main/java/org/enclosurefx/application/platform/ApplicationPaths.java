package org.enclosurefx.application.platform;

import java.nio.file.Path;
import org.enclosurefx.platform.OperatingSystem;
import org.enclosurefx.platform.OperatingSystem;

public final class ApplicationPaths {

  private static final String APPLICATION_NAME = "EnclosureFX";
  private static final String APPLICATION_NAME_LOWERCASE = "enclosurefx";

  private ApplicationPaths() {
  }

  public static Path configurationDirectory() {
    var home = home();

    return switch (OperatingSystem.current()) {
      case MACOS -> macosApplicationDirectory(home);
      case LINUX -> linuxConfigurationDirectory(home);
      case WINDOWS -> windowsConfigurationDirectory(home);
    };
  }

  public static Path dataDirectory() {
    var home = home();

    return switch (OperatingSystem.current()) {
      case MACOS -> macosApplicationDirectory(home);
      case LINUX -> linuxDataDirectory(home);
      case WINDOWS -> windowsDataDirectory(home);
    };
  }

  public static Path settingsFile() {
    return configurationDirectory()
        .resolve(ApplicationFiles.SETTINGS_FILE_NAME);
  }

  public static Path driverDatabaseFile() {
    return dataDirectory().resolve("drivers");
  }

  public static Path systemDriverDatabaseFile() {
    return dataDirectory()
        .resolve(ApplicationFiles.SYSTEM_DRIVER_DATABASE_FILE_NAME);
  }

  public static Path userDriverDatabaseFile() {
    return dataDirectory()
        .resolve(ApplicationFiles.USER_DRIVER_DATABASE_FILE_NAME);
  }

  private static Path home() {
    return Path.of(System.getProperty("user.home"));
  }

  private static Path macosApplicationDirectory(Path home) {
    return home
        .resolve("Library")
        .resolve("Application Support")
        .resolve(APPLICATION_NAME);
  }

  private static Path linuxConfigurationDirectory(Path home) {
    return xdgDirectory(
        "XDG_CONFIG_HOME",
        home.resolve(".config")
    ).resolve(APPLICATION_NAME_LOWERCASE);
  }

  private static Path linuxDataDirectory(Path home) {
    return xdgDirectory(
        "XDG_DATA_HOME",
        home.resolve(".local/share")
    ).resolve(APPLICATION_NAME_LOWERCASE);
  }

  private static Path windowsConfigurationDirectory(Path home) {
    return windowsDirectory(
        "APPDATA",
        home.resolve("AppData/Roaming")
    ).resolve(APPLICATION_NAME);
  }

  private static Path windowsDataDirectory(Path home) {
    return windowsDirectory(
        "LOCALAPPDATA",
        home.resolve("AppData/Local")
    ).resolve(APPLICATION_NAME);
  }

  private static Path xdgDirectory(
      String variable,
      Path fallback
  ) {
    var value = System.getenv(variable);

    if (value != null && !value.isBlank()) {
      var path = Path.of(value);

      if (path.isAbsolute()) {
        return path;
      }
    }

    return fallback;
  }

  private static Path windowsDirectory(
      String variable,
      Path fallback
  ) {
    var value = System.getenv(variable);

    if (value != null && !value.isBlank()) {
      return Path.of(value);
    }

    return fallback;
  }
}
