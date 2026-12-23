package org.enclosurefx.serialization.v1.filter;

import org.enclosurefx.domain.filter.FilterPass;
import org.enclosurefx.domain.filter.LinkwitzRileyFilter;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.serialization.v1.math.ValueDocumentMapper;

public final class LinkwitzRileyFilterDocumentMapper {

  private final ValueDocumentMapper valueMapper;

  private final FilterOrderMapper filterOrderMapper;

  public LinkwitzRileyFilterDocumentMapper(ValueDocumentMapper valueMapper, FilterOrderMapper filterOrderMapper) {
    this.valueMapper = valueMapper;
    this.filterOrderMapper = filterOrderMapper;
  }


  public LinkwitzRileyFilterDocument toDocument(LinkwitzRileyFilter filter) {
    return new LinkwitzRileyFilterDocument(
        filter.pass().name(),
        filterOrderMapper.toDocument(filter.order()),
        valueMapper.toDocument(filter.cutoff().hertz()));
  }

  public LinkwitzRileyFilter toDomain(LinkwitzRileyFilterDocument document) {
    return new LinkwitzRileyFilter(
        FilterPass.valueOf(document.pass()),
        filterOrderMapper.toDomain(document.order()),
        new Frequency(valueMapper.toDomain(document.cutoff())));
  }
}
