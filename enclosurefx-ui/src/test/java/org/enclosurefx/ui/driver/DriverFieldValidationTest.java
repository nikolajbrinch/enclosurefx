package org.enclosurefx.ui.driver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

final class DriverFieldValidationTest {
  @Test
  void nonPositiveTakesPrecedenceOverFailedQDerivation() {
    assertEquals("validation_positive_driver_parameter",
        DriverFieldValidation.messageKey(true, "validation_qes_not_derivable"));
    assertEquals("validation_positive_driver_parameter",
        DriverFieldValidation.messageKey(true, "validation_qms_not_derivable"));
  }

  @Test
  void showsDerivationErrorForMissingQAndClearsWhenCorrected() {
    assertEquals("validation_qes_not_derivable",
        DriverFieldValidation.messageKey(false, "validation_qes_not_derivable"));
    assertNull(DriverFieldValidation.messageKey(false, null));
  }
}
