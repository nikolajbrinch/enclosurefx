package org.enclosurefx.persistence.repositories;

import java.util.UUID;
import org.enclosurefx.domain.catalog.DriverSource;

/** Repository responsible exclusively for MANUFACTURERS. */
public interface ManufacturerRepository {
  UUID ensure(DriverSource source, String name);
}
