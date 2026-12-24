package org.enclosurefx.driver.catalog;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Objects;
import org.enclosurefx.driver.catalog.domain.DriverSource;
import org.enclosurefx.domain.loudspeaker.DriverId;
import org.enclosurefx.driver.importing.DriverLimitsResolver;
import org.enclosurefx.driver.importing.DriverMapper;
import org.enclosurefx.driver.importing.NominalDiameterResolver;
import org.enclosurefx.driver.importing.NominalImpedanceResolver;
import org.enclosurefx.driver.importing.vituixcad.VituixCadDriverParser;
import org.enclosurefx.driver.importing.winisd.WinIsdDriverParser;
import org.enclosurefx.driver.catalog.domain.identity.ManufacturerNormalizer;

/** Import individual external driver files as user-owned database entries. */
public final class DriverFileImportService {
  private final DriverService drivers;
  private final DriverMapper mapper;

  public DriverFileImportService(DriverService drivers) {
    this.drivers = Objects.requireNonNull(drivers);
    this.mapper = new DriverMapper(new ManufacturerNormalizer()::normalize,
        new NominalDiameterResolver(), new NominalImpedanceResolver(),
        new DriverLimitsResolver());
  }

  /** WinISD and Matt .wdr files use the same underlying parser. */
  public DriverId importWinIsd(InputStream source) throws IOException {
    return drivers.save(DriverSource.USER,
        mapper.toDomain(new WinIsdDriverParser().parseSingle(Objects.requireNonNull(source))));
  }

  /** VituixCAD table exports can contain multiple drivers. */
  public List<DriverId> importVituixCad(InputStream source) throws IOException {
    return new VituixCadDriverParser().parse(Objects.requireNonNull(source)).stream()
        .map(mapper::toDomain)
        .map(driver -> drivers.save(DriverSource.USER, driver))
        .toList();
  }
}
