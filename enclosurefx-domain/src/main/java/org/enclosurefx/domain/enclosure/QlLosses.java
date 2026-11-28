package org.enclosurefx.domain.enclosure;

import org.enclosurefx.domain.quantity.QFactor;

public enum QlLosses {

  VERY_TIGHT(QFactor.of("30")),
  TIGHT(QFactor.of("20")),
  TYPICAL(QFactor.of("10")),
  DEFAULT(QFactor.of("7")),
  USER_DEFINED(null);

  private final QFactor qFactor;

  QlLosses(QFactor qFactor) {
    this.qFactor = qFactor;
  }

  public QFactor qFactor() {
    return qFactor;
  }

  public static QlLosses fromQFactor(QFactor qFactor) {
    for (var losses : values()) {
      if (losses.qFactor != null && losses.qFactor.equals(qFactor)) {
        return losses;
      }
    }

    return USER_DEFINED;
  }

}
