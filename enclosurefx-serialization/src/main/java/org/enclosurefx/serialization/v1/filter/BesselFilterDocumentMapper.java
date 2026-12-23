package org.enclosurefx.serialization.v1.filter;

import org.enclosurefx.domain.filter.BesselFilter;
import org.enclosurefx.domain.filter.FilterPass;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.serialization.v1.math.ValueDocumentMapper;

public final class BesselFilterDocumentMapper {

  private final ValueDocumentMapper valueMapper;

  private final FilterOrderMapper filterOrderMapper;

  public BesselFilterDocumentMapper(ValueDocumentMapper valueMapper, FilterOrderMapper filterOrderMapper) {
    this.valueMapper = valueMapper;
    this.filterOrderMapper = filterOrderMapper;
  }


  public BesselFilterDocument toDocument(BesselFilter filter) {
    return new BesselFilterDocument(
        filter.pass().name(),
        filterOrderMapper.toDocument(filter.order()),
        valueMapper.toDocument(filter.cutoff().hertz()));
  }

  public BesselFilter toDomain(BesselFilterDocument document) {
    return new BesselFilter(
        FilterPass.valueOf(document.pass()),
        filterOrderMapper.toDomain(document.order()),
        new Frequency(valueMapper.toDomain(document.cutoff())));
  }
}
