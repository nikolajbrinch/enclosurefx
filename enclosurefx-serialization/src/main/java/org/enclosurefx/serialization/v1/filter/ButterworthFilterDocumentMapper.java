package org.enclosurefx.serialization.v1.filter;

import org.enclosurefx.domain.filter.ButterworthFilter;
import org.enclosurefx.domain.filter.FilterPass;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.serialization.v1.math.ValueDocumentMapper;

public final class ButterworthFilterDocumentMapper {

  private final ValueDocumentMapper valueMapper;

  private final FilterOrderMapper filterOrderMapper;

  public ButterworthFilterDocumentMapper(ValueDocumentMapper valueMapper, FilterOrderMapper filterOrderMapper) {
    this.valueMapper = valueMapper;
    this.filterOrderMapper = filterOrderMapper;
  }


  public ButterworthFilterDocument toDocument(ButterworthFilter filter) {
    return new ButterworthFilterDocument(
        filter.pass().name(),
        filterOrderMapper.toDocument(filter.order()),
        valueMapper.toDocument(filter.cutoff().hertz()));
  }

  public ButterworthFilter toDomain(ButterworthFilterDocument document) {
    return new ButterworthFilter(
        FilterPass.valueOf(document.pass()),
        filterOrderMapper.toDomain(document.order()),
        new Frequency(valueMapper.toDomain(document.cutoff())));
  }
}
