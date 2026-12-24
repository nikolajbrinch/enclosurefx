package org.enclosurefx.driver.persistence.v1.documents.catalog;

import java.util.Map;

public record VoiceCoilsDocument(int count, String wiring, Map<String, Object> attributes) {}
