package org.enclosurefx.application.tools.importing;

import java.io.IOException;
import java.util.List;

public interface DriverParser {

  public List<DriverRow> parse() throws IOException;

}
