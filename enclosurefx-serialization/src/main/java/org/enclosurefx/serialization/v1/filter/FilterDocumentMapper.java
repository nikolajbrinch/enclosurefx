package org.enclosurefx.serialization.v1.filter;

import org.enclosurefx.domain.filter.BesselFilter;
import org.enclosurefx.domain.filter.ButterworthFilter;
import org.enclosurefx.domain.filter.Filter;
import org.enclosurefx.domain.filter.LinkwitzRileyFilter;

public final class FilterDocumentMapper {

  private final BesselFilterDocumentMapper besselFilterDocumentMapper;
  private final ButterworthFilterDocumentMapper butterworthFilterDocumentMapper;
  private final LinkwitzRileyFilterDocumentMapper linkwitzRileyFilterDocumentMapper;

  public FilterDocumentMapper(
      BesselFilterDocumentMapper besselFilterDocumentMapper,
      ButterworthFilterDocumentMapper butterworthFilterDocumentMapper,
      LinkwitzRileyFilterDocumentMapper linkwitzRileyFilterDocumentMapper
  ) {
    this.besselFilterDocumentMapper = besselFilterDocumentMapper;
    this.butterworthFilterDocumentMapper = butterworthFilterDocumentMapper;
    this.linkwitzRileyFilterDocumentMapper = linkwitzRileyFilterDocumentMapper;
  }

  public FilterDocument toDocument(
      Filter filter
  ) {
    return switch (filter) {
      case BesselFilter value -> besselFilterDocumentMapper.toDocument(value);
      case ButterworthFilter value -> butterworthFilterDocumentMapper.toDocument(value);
      case LinkwitzRileyFilter value -> linkwitzRileyFilterDocumentMapper.toDocument(value);
    };
  }

  public Filter toDomain(
      FilterDocument document
  ) {
    return switch (document) {
      case BesselFilterDocument value -> besselFilterDocumentMapper.toDomain(value);
      case ButterworthFilterDocument value -> butterworthFilterDocumentMapper.toDomain(value);
      case LinkwitzRileyFilterDocument value -> linkwitzRileyFilterDocumentMapper.toDomain(value);
    };
  }
}
