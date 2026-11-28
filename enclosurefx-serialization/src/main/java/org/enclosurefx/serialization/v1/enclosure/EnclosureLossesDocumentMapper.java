package org.enclosurefx.serialization.v1.enclosure;

import org.enclosurefx.domain.enclosure.EnclosureLosses;
import org.enclosurefx.domain.enclosure.EnclosureLossMode;
import org.enclosurefx.domain.parameter.Parameters;
import org.enclosurefx.serialization.v1.math.ValueDocumentMapper;
import org.enclosurefx.serialization.v1.parameters.ParameterValueDocumentMapper;
import org.enclosurefx.serialization.v1.quantity.QFactorMapper;

public class EnclosureLossesDocumentMapper {

  private final ValueDocumentMapper valueDocumentMapper;
  private final ParameterValueDocumentMapper parameterValueDocumentMapper;
  private final QFactorMapper qFactorMapper;

  public EnclosureLossesDocumentMapper(ValueDocumentMapper valueDocumentMapper,
      ParameterValueDocumentMapper parameterValueDocumentMapper,
      QFactorMapper qFactorMapper) {
    this.valueDocumentMapper = valueDocumentMapper;
    this.parameterValueDocumentMapper = parameterValueDocumentMapper;
    this.qFactorMapper = qFactorMapper;
  }

  public EnclosureLossesDocument toDocument(EnclosureLosses losses) {
    return new EnclosureLossesDocument(
        parameterValueDocumentMapper.toDocument(
            losses.qa(),
            qa -> valueDocumentMapper.toDocument(qFactorMapper.map(qa))
        ),
        parameterValueDocumentMapper.toDocument(
            losses.ql(),
            ql -> valueDocumentMapper.toDocument(qFactorMapper.map(ql))
        ),
        parameterValueDocumentMapper.toDocument(
            losses.qb(),
            qb -> valueDocumentMapper.toDocument(qFactorMapper.map(qb))
        ),
        losses.mode()
    );
  }

  public EnclosureLosses toDomain(EnclosureLossesDocument document) {
    return new EnclosureLosses(
        parameterValueDocumentMapper.toDomain(
            document.qa(),
            qa -> qFactorMapper.map(valueDocumentMapper.toDomain(qa))
        ),
        parameterValueDocumentMapper.toDomain(
            document.ql(),
            ql -> qFactorMapper.map(valueDocumentMapper.toDomain(ql))
        ),
        document.qb() == null ? Parameters.missing()
            : parameterValueDocumentMapper.toDomain(document.qb(),
                qb -> qFactorMapper.map(valueDocumentMapper.toDomain(qb))),
        document.mode() == null ? EnclosureLossMode.DETAILED : document.mode()
    );
  }
}
