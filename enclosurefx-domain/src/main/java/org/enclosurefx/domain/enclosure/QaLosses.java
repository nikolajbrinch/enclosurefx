package org.enclosurefx.domain.enclosure;

import org.enclosurefx.domain.quantity.QFactor;

public enum QaLosses {
  NO_FILL(QFactor.of("120")),
  LIGHT_FILL(QFactor.of("80")),
  WALL_LINING(QFactor.of("40")),
  HEAVY_FILL(QFactor.of("20")),
  USER_DEFINED(null);

  private final QFactor qFactor;

  QaLosses(QFactor qFactor) {
    this.qFactor = qFactor;
  }

  public QFactor qFactor() {
    return qFactor;
  }

  public static QaLosses fromQFactor(QFactor qFactor) {
    for (var losses : values()) {
      if (losses.qFactor != null && losses.qFactor.equals(qFactor)) {
        return losses;
      }
    }

    return USER_DEFINED;
  }

}
