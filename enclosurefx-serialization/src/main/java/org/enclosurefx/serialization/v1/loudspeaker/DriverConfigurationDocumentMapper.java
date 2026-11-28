package org.enclosurefx.serialization.v1.loudspeaker;

import org.enclosurefx.domain.loudspeaker.DriverConfiguration;
import org.enclosurefx.domain.loudspeaker.ParallelDrivers;
import org.enclosurefx.domain.loudspeaker.SeriesDrivers;
import org.enclosurefx.domain.loudspeaker.SingleDriver;

public final class DriverConfigurationDocumentMapper {

  private final SingleDriverDocumentMapper singleDriverMapper;

  public DriverConfigurationDocumentMapper(SingleDriverDocumentMapper singleDriverMapper) {
    this.singleDriverMapper = singleDriverMapper;
  }

  public DriverConfigurationDocument toDocument(DriverConfiguration configuration) {
    return switch (configuration) {
      case SingleDriver single -> singleDriverMapper.toDocument(single);
      case SeriesDrivers series -> new SeriesDriversDocument(series.count(), toDocument(series.configuration()));
      case ParallelDrivers parallel -> new ParallelDriversDocument(parallel.count(), toDocument(parallel.configuration()));
    };
  }

  public DriverConfiguration toDomain(DriverConfigurationDocument document) {
    return switch (document) {
      case SingleDriverDocument single -> singleDriverMapper.toDomain(single);
      case SeriesDriversDocument series -> new SeriesDrivers(series.count(), toDomain(series.configuration()));
      case ParallelDriversDocument parallel -> new ParallelDrivers(parallel.count(), toDomain(parallel.configuration()));
    };
  }
}
