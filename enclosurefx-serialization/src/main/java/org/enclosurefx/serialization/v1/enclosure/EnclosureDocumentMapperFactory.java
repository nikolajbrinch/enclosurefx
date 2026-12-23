package org.enclosurefx.serialization.v1.enclosure;

import org.enclosurefx.serialization.v1.math.ValueDocumentMapper;
import org.enclosurefx.serialization.v1.parameters.ParameterValueDocumentMapper;
import org.enclosurefx.serialization.v1.port.EndCorrectionCoefficientMapper;
import org.enclosurefx.serialization.v1.port.EndCorrectionCoefficientMapperImpl;
import org.enclosurefx.serialization.v1.port.PortDocumentMapper;
import org.enclosurefx.serialization.v1.port.PortGeometryDocumentMapper;
import org.enclosurefx.serialization.v1.port.PortTerminationDocumentMapper;
import org.enclosurefx.serialization.v1.quantity.FrequencyMapper;
import org.enclosurefx.serialization.v1.quantity.FrequencyMapperImpl;
import org.enclosurefx.serialization.v1.quantity.LengthMapper;
import org.enclosurefx.serialization.v1.quantity.LengthMapperImpl;
import org.enclosurefx.serialization.v1.quantity.QFactorMapper;
import org.enclosurefx.serialization.v1.quantity.QFactorMapperImpl;
import org.enclosurefx.serialization.v1.quantity.VolumeMapper;
import org.enclosurefx.serialization.v1.quantity.VolumeMapperImpl;
import org.mapstruct.factory.Mappers;

public class EnclosureDocumentMapperFactory {

  private EnclosureDocumentMapperFactory() {
  }

  public static EnclosureDocumentMapper create() {
    var valueDocumentMapper = new ValueDocumentMapper();
    var parameterValueDocumentMapper = new ParameterValueDocumentMapper();
    var volumeMapper = new VolumeMapperImpl();
    var lengthMapper = new LengthMapperImpl();
    var frequencyMapper = new FrequencyMapperImpl();
    var qFactoryMapper = new QFactorMapperImpl();
    var endCorrectionCoefficientMapper = new EndCorrectionCoefficientMapperImpl();

    var enclosureLossesDocumentMapper = new EnclosureLossesDocumentMapper(
        valueDocumentMapper,
        parameterValueDocumentMapper,
        qFactoryMapper
    );

    var portGeometryDocumentMapper = new PortGeometryDocumentMapper(
        lengthMapper,
        valueDocumentMapper,
        parameterValueDocumentMapper
    );

    var portTerminationDocumentMapper = new PortTerminationDocumentMapper(
        lengthMapper,
        valueDocumentMapper,
        parameterValueDocumentMapper,
        endCorrectionCoefficientMapper
    );

    var portDocumentMapper = new PortDocumentMapper(
        valueDocumentMapper,
        parameterValueDocumentMapper,
        lengthMapper,
        portGeometryDocumentMapper,
        portTerminationDocumentMapper
    );

    var sealedEnclosureDocumentMapper =
        new SealedEnclosureDocumentMapper(
            volumeMapper,
            valueDocumentMapper,
            parameterValueDocumentMapper,
            enclosureLossesDocumentMapper
        );

    var ventedEnclosureDocumentMapper = new VentedEnclosureDocumentMapper(
        volumeMapper,
        frequencyMapper,
        qFactoryMapper,
        valueDocumentMapper,
        parameterValueDocumentMapper,
        enclosureLossesDocumentMapper,
        portDocumentMapper
    );

    return
        new EnclosureDocumentMapper(sealedEnclosureDocumentMapper, ventedEnclosureDocumentMapper);
  }

}
