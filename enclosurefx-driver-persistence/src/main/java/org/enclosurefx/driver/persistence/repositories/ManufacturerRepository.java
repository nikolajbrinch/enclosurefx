package org.enclosurefx.driver.persistence.repositories;

import java.util.UUID;
import org.enclosurefx.driver.catalog.domain.DriverSource;

/** Repository responsible exclusively for MANUFACTURERS. */
public interface ManufacturerRepository {
  UUID ensure(DriverSource source, String name);
}
