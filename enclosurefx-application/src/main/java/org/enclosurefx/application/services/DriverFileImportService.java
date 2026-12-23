package org.enclosurefx.application.services;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Objects;
import org.enclosurefx.domain.catalog.DriverSource;
import org.enclosurefx.domain.loudspeaker.DriverId;
import org.enclosurefx.driver.importing.DriverLimitsResolver;
import org.enclosurefx.driver.importing.DriverMapper;
import org.enclosurefx.driver.importing.NominalDiameterResolver;
import org.enclosurefx.driver.importing.NominalImpedanceResolver;
import org.enclosurefx.driver.importing.vituixcad.VituixCadDriverParser;
import org.enclosurefx.driver.importing.winisd.WinIsdDriverParser;
import org.enclosurefx.persistence.identity.ManufacturerNormalizer;

/**
 * Application-facing import of individual driver files into the USER catalog.
 * Parser logic and bundle I/O are shared; persistence stays in the application.
 */
public final class DriverFileImportService {
  private final DriverService drivers;
  private final DriverMapper mapper;

  public DriverFileImportService(DriverService drivers) {
    this.drivers = Objects.requireNonNull(drivers);
    this.mapper = new DriverMapper(new ManufacturerNormalizer()::normalize,
        new NominalDiameterResolver(), new NominalImpedanceResolver(),
        new DriverLimitsResolver());
  }

  /** WinISD and Matt .wdr files use the same underlying driver format. */
  public DriverId importWinIsd(InputStream input) throws IOException {
    return drivers.save(DriverSource.USER,
        mapper.toDomain(new WinIsdDriverParser().parseSingle(Objects.requireNonNull(input))));
  }

  /** A VituixCAD tabular export can contain several drivers. */
  public List<DriverId> importVituixCad(InputStream input) throws IOException {
    var rows = new VituixCadDriverParser().parse(Objects.requireNonNull(input));
    return rows.stream().map(mapper::toDomain)
        .map(driver -> drivers.save(DriverSource.USER, driver)).toList();
  }
}
