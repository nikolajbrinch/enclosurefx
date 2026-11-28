package org.enclosurefx.ui.i18n;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Locale;
import org.junit.jupiter.api.Test;

class MessagesHistoryTest {
  @Test
  void formatsEnglishHistoryLabels() {
    var previous = Locale.getDefault();
    try {
      Locale.setDefault(Locale.ENGLISH);
      assertEquals("Undo Change port length",
          Messages.get("menu_undo_action", Messages.get("history_change_port_length")));
      assertEquals("Redo Change port length",
          Messages.get("menu_redo_action", Messages.get("history_change_port_length")));
      assertEquals("Undo", Messages.get("menu_undo"));
    } finally {
      Locale.setDefault(previous);
    }
  }

  @Test
  void formatsDanishHistoryLabels() {
    var previous = Locale.getDefault();
    try {
      Locale.setDefault(Locale.forLanguageTag("da-DK"));
      assertEquals("Fortryd ændring af portlængde",
          Messages.get("menu_undo_action", Messages.get("history_change_port_length")));
      assertEquals("Gentag ændring af portlængde",
          Messages.get("menu_redo_action", Messages.get("history_change_port_length")));
    } finally {
      Locale.setDefault(previous);
    }
  }
}
