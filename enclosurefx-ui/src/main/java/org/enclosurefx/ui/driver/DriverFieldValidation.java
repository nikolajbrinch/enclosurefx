package org.enclosurefx.ui.driver;

/**
 * Pure message selection; JavaFX presentation is handled by the controller.
 */
final class DriverFieldValidation {
  private DriverFieldValidation() {}

  static String messageKey(boolean nonPositive, String derivationMessageKey) {
    return nonPositive ? "validation_positive_driver_parameter" : derivationMessageKey;
  }
}
