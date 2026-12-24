package org.enclosurefx.driver.persistence.v1.documents.catalog;

import java.util.Map;

/** An original source value, not a converted simulation quantity. */
public record SourceQuantityDocument(String value, String unit, Map<String, Object> attributes) {}
