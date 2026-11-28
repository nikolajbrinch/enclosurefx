package org.enclosurefx.domain.port;

import org.enclosurefx.domain.quantity.QFactor;

public enum QpLosses {

  LOW_LOSS(QFactor.of("100")),
  GOOD(QFactor.of("70")),
  TYPICAL(QFactor.of("50")),
  RESTRICTED(QFactor.of("20")),
  USER_DEFINED(null);

  private final QFactor qFactor;

  QpLosses(QFactor qFactor) {
    this.qFactor = qFactor;
  }

  public QFactor qFactor() {
    return qFactor;
  }

  public static QpLosses fromQFactor(QFactor qFactor) {
    for (var losses : values()) {
      if (losses.qFactor != null && losses.qFactor.equals(qFactor)) {
        return losses;
      }
    }

    return USER_DEFINED;
  }

}
