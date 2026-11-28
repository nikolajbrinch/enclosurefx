package org.enclosurefx.ui.i18n;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.ResourceBundle;
import org.junit.jupiter.api.Test;

/** Regression checks for the two supported UI message catalogues. */
class MessagesBundleTest {
  private static final String BASE = "org.enclosurefx.ui.i18n.messages";

  private static ResourceBundle bundle(Locale locale) {
    return ResourceBundle.getBundle(BASE, locale);
  }

  @Test
  void danishAndDefaultCataloguesHaveTheSameKeys() {
    var english = bundle(Locale.ROOT);
    var danish = bundle(Locale.forLanguageTag("da-DK"));

    assertFalse(english.keySet().isEmpty());
    assertEquals(english.keySet(), danish.keySet());
    for (var key : english.keySet()) {
      assertTrue(key.matches("[a-z][a-z0-9_]*"), () -> "Not snake_case: " + key);
      assertFalse(english.getString(key).isBlank(), () -> "Blank English message: " + key);
      assertFalse(danish.getString(key).isBlank(), () -> "Blank Danish message: " + key);
      // Compile every pattern, including those normally shown without arguments.
      new MessageFormat(english.getString(key), Locale.ENGLISH);
      new MessageFormat(danish.getString(key), Locale.forLanguageTag("da-DK"));
    }
  }

  @Test
  void formattedMessagesUseTheirLocale() {
    var en = bundle(Locale.ROOT);
    var da = bundle(Locale.forLanguageTag("da-DK"));
    assertEquals("12: 34.5 Hz", new MessageFormat(
        en.getString("graph_response_frequency_long"), Locale.ENGLISH)
        .format(new Object[] {12, 34.5}));
    assertTrue(new MessageFormat(
        da.getString("graph_response_frequency_long"), Locale.forLanguageTag("da-DK"))
        .format(new Object[] {12, 34.5}).contains("34,5"));
  }
}
