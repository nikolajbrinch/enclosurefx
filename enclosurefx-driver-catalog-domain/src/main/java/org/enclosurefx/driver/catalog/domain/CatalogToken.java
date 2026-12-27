package org.enclosurefx.driver.catalog.domain;

import java.util.List;

/** A fixed catalog vocabulary with an explicit, stable external representation. */
public interface CatalogToken {
  String token();

  static <E extends Enum<E> & CatalogToken> E read(Class<E> type, Object value, String field) {
    if (value instanceof String text) {
      for (E candidate : type.getEnumConstants()) {
        if (candidate.token().equals(text)) {
          return candidate;
        }
      }
    }
    throw new IllegalArgumentException("Invalid " + field + ": " + value);
  }

  static <E extends Enum<E> & CatalogToken> E optional(Class<E> type, Object value, String field) {
    return value == null ? null : read(type, value, field);
  }

  static String text(CatalogToken value) {
    return value == null ? null : value.token();
  }

  static List<String> texts(List<? extends CatalogToken> values) {
    return values.stream().map(CatalogToken::token).toList();
  }
}
