package org.enclosurefx.serialization.v1.workspace;

import org.enclosurefx.serialization.v1.driver.DriverDocumentMapper;
import org.enclosurefx.serialization.v1.driver.DriverSelectionDocumentMapper;
import org.enclosurefx.serialization.v1.enclosure.EnclosureDocumentMapper;
import org.enclosurefx.serialization.v1.filter.BesselFilterDocumentMapper;
import org.enclosurefx.serialization.v1.filter.ButterworthFilterDocumentMapper;
import org.enclosurefx.serialization.v1.filter.FilterDocumentMapper;
import org.enclosurefx.serialization.v1.filter.FilterEntryDocumentMapper;
import org.enclosurefx.serialization.v1.filter.FilterOrderMapper;
import org.enclosurefx.serialization.v1.filter.LinkwitzRileyFilterDocumentMapper;
import org.enclosurefx.serialization.v1.loudspeaker.DriverConfigurationDocumentMapper;
import org.enclosurefx.serialization.v1.loudspeaker.LoudspeakerDesignDocumentMapper;
import org.enclosurefx.serialization.v1.loudspeaker.LoudspeakerDocumentMapper;
import org.enclosurefx.serialization.v1.loudspeaker.SingleDriverDocumentMapper;
import org.enclosurefx.serialization.v1.math.ValueDocumentMapper;
import org.enclosurefx.serialization.v1.parameters.ParameterValueDocumentMapper;
import org.enclosurefx.serialization.v1.quantity.VoltageMapper;
import org.enclosurefx.serialization.v1.quantity.VoltageMapperImpl;
import org.mapstruct.factory.Mappers;

public final class WorkspaceDocumentMapperFactory {

  private WorkspaceDocumentMapperFactory() {
  }

  public static WorkspaceDocumentMapper create(
      DriverDocumentMapper driverDocumentMapper,
      EnclosureDocumentMapper enclosureDocumentMapper) {

    /*
     * Math  values
     */
    var parameterValueDocumentMapper = new ParameterValueDocumentMapper();
    var valueDocumentMapper = new ValueDocumentMapper();
    var voltageMapper = new VoltageMapperImpl();

    var driverSelectionDocumentMapper =
        new DriverSelectionDocumentMapper(
            driverDocumentMapper
        );

    /*
     * Driver configuration
     */
    var singleDriverDocumentMapper = new SingleDriverDocumentMapper();

    var driverConfigurationDocumentMapper =
        new DriverConfigurationDocumentMapper(
            singleDriverDocumentMapper);


    /*
     * Filters
     */
    var filterOrderMapper = new FilterOrderMapper();
    var besselFilterDocumentMapper = new BesselFilterDocumentMapper(valueDocumentMapper, filterOrderMapper);
    var butterworthFilterDocumentMapper = new ButterworthFilterDocumentMapper(valueDocumentMapper, filterOrderMapper);
    var linkwitzRileyfilterDocumentMapper = new LinkwitzRileyFilterDocumentMapper(valueDocumentMapper, filterOrderMapper);

    var filterEntryDocumentMapper = new FilterEntryDocumentMapper(new FilterDocumentMapper(
        besselFilterDocumentMapper,
        butterworthFilterDocumentMapper,
        linkwitzRileyfilterDocumentMapper));

    var loudspeakerDocumentMapper =
        new LoudspeakerDocumentMapper(
            enclosureDocumentMapper,
            driverSelectionDocumentMapper,
            driverConfigurationDocumentMapper
        );

    /*
     * Design
     */
    var loudspeakerDesignDocumentMapper = new LoudspeakerDesignDocumentMapper(
        valueDocumentMapper,
        parameterValueDocumentMapper,
        voltageMapper,
        loudspeakerDocumentMapper,
        filterEntryDocumentMapper);

    /*
     * Workspace
     */
    return new WorkspaceDocumentMapper(
        loudspeakerDesignDocumentMapper);
  }
}
