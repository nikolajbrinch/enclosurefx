package org.enclosurefx.application.settings;

public class ApplicationSettingsDocumentMapper {

  private final ApplicationPreferencesDocumentMapper applicationPreferencesDocumentMapper = new ApplicationPreferencesDocumentMapper();
  private final ApplicationStateDocumentMapper applicationStateDocumentMapper = new ApplicationStateDocumentMapper();

  public ApplicationSettingsDocument toDocument(ApplicationSettings settings) {
    return new ApplicationSettingsDocument(applicationPreferencesDocumentMapper.toDocument(settings.preferences()),
        applicationStateDocumentMapper.toDocument(settings.state()));
  }

  public ApplicationSettings fromDocument(ApplicationSettingsDocument document) {
    return new ApplicationSettings(applicationPreferencesDocumentMapper.fromDocument(document.preferences()),
        applicationStateDocumentMapper.fromDocument(document.state()));
  }

}
