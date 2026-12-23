package org.enclosurefx.serialization.v1.enclosure;

import static org.enclosurefx.domain.parameter.Parameters.supplied;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.enclosurefx.domain.enclosure.EnclosureLossMode;
import org.enclosurefx.domain.enclosure.EnclosureLosses;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.serialization.v1.math.ValueDocumentMapper;
import org.enclosurefx.serialization.v1.parameters.ParameterValueDocumentMapper;
import org.enclosurefx.serialization.v1.quantity.QFactorMapperImpl;
import org.junit.jupiter.api.Test;

class EnclosureLossesDocumentMapperTest {

  private final EnclosureLossesDocumentMapper mapper = new EnclosureLossesDocumentMapper(
      new ValueDocumentMapper(), new ParameterValueDocumentMapper(), new QFactorMapperImpl());

  @Test
  void roundTripsCombinedModeWithoutDiscardingDetailedValues() {
    var loss = new EnclosureLosses(
        supplied(QFactor.of("80")), supplied(QFactor.of("10")),
        supplied(QFactor.of("7")), EnclosureLossMode.COMBINED);
    var document = mapper.toDocument(loss);
    assertEquals(EnclosureLossMode.COMBINED, document.mode());
    assertEquals(loss, mapper.toDomain(document));
  }

  @Test
  void readsLegacyV1LossDocumentAsDetailedMode() {
    var original = new EnclosureLosses(supplied(QFactor.of("80")), supplied(QFactor.of("10")));
    var current = mapper.toDocument(original);
    // Older v1 workspaces contain only qa and ql. Jackson reads absent
    // qb/mode components of this record as null.
    var legacy = new EnclosureLossesDocument(current.qa(), current.ql(), null, null);
    var restored = mapper.toDomain(legacy);
    assertEquals(EnclosureLossMode.DETAILED, restored.mode());
    assertTrue(restored.qb().optional().isEmpty());
    assertEquals(original.qa(), restored.qa());
    assertEquals(original.ql(), restored.ql());
  }
}
