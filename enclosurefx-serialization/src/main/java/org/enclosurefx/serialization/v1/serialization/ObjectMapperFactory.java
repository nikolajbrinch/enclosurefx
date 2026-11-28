package org.enclosurefx.serialization.v1.serialization;

import tools.jackson.databind.ObjectMapper;

public final class ObjectMapperFactory {

  private ObjectMapperFactory() {
  }

  public static ObjectMapper create() {
    return new ObjectMapper();
  }
}
