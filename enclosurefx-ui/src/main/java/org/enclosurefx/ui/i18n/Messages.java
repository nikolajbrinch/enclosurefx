package org.enclosurefx.ui.i18n;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.ResourceBundle;

/** User-facing messages owned by the JavaFX module. */
public final class Messages {
  private static final String BASE_NAME = "org.enclosurefx.ui.i18n.messages";

  private Messages() {}

  public static ResourceBundle bundle() {
    return ResourceBundle.getBundle(BASE_NAME, Locale.getDefault());
  }

  public static String get(String key, Object... arguments) {
    var bundle = bundle();
    if (!bundle.containsKey(key)) {
      return key;
    }
    var pattern = bundle.getString(key);
    return arguments.length == 0
        ? pattern
        : new MessageFormat(pattern, bundle.getLocale()).format(arguments);
  }
}
