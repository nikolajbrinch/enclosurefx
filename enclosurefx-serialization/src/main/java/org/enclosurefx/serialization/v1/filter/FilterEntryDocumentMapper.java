package org.enclosurefx.serialization.v1.filter;

import org.enclosurefx.domain.filter.FilterEntry;
import org.enclosurefx.domain.filter.FilterId;

public final class FilterEntryDocumentMapper {

  private final FilterDocumentMapper filterMapper;

  public FilterEntryDocumentMapper(
      FilterDocumentMapper filterMapper
  ) {
    this.filterMapper = filterMapper;
  }

  public FilterEntryDocument toDocument(
      FilterEntry entry
  ) {
    return new FilterEntryDocument(
        entry.id().value(),
        filterMapper.toDocument(entry.filter()),
        entry.enabled()
    );
  }

  public FilterEntry toDomain(
      FilterEntryDocument document
  ) {
    return new FilterEntry(
        new FilterId(document.id()),
        filterMapper.toDomain(document.filter()),
        document.enabled()
    );
  }
}
