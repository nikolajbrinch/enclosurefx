package org.enclosurefx.serialization.v1.serialization;

import tools.jackson.databind.JsonNode;

public record SerializedWorkspace(String format, int version, JsonNode workspace) {

}
