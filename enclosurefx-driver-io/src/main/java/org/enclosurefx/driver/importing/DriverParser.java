package org.enclosurefx.driver.importing;

import java.io.IOException;
import java.util.List;

public interface DriverParser {

  public List<DriverRow> parse() throws IOException;

}
