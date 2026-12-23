package org.enclosurefx.catalog.generator;

import org.enclosurefx.persistence.identity.ManufacturerNormalizer;
import org.enclosurefx.persistence.identity.DriverModelNormalizer;

import java.util.List;
import org.enclosurefx.driver.importing.DriverMapper;
import org.enclosurefx.driver.importing.NominalDiameterResolver;
import org.enclosurefx.driver.importing.NominalImpedanceResolver;
import org.enclosurefx.driver.importing.DriverLimitsResolver;
import org.enclosurefx.domain.catalog.DriverSource;
import org.enclosurefx.math.DecimalMath;
import org.enclosurefx.math.function.BigDecimalEvaluator;
import org.enclosurefx.application.services.DriverService;
import org.enclosurefx.driver.importing.vituixcad.VituixCadDriverParser;
import org.enclosurefx.driver.importing.winisd.WinIsdDriverParser;

public final class BundledDriverMaintenanceFactory {

  public static BundledDriverMaintenance create(DriverService driverRepository) {
    var driverMapper =
        new DriverMapper(
            new ManufacturerNormalizer()::normalize,
            new NominalDiameterResolver(),
            new NominalImpedanceResolver(),
            new DriverLimitsResolver()
        );

    var vituixCadBootstrap =
        new DriverBootstrap(
            DriverSource.SYSTEM,
            driverRepository,
            new VituixCadDriverParser(
                () -> BundledDriverMaintenanceFactory.class
                    .getResourceAsStream(
                        "/drivers/vituixcad/VituixCAD_Drivers.txt"
                    )
            ),
            driverMapper
        );

    var winIsdDefaultBundleBootstrap =
        new DriverBootstrap(
            DriverSource.SYSTEM,
            driverRepository,
            new WinIsdDriverParser(
                BundledDriverMaintenanceFactory.class,
                "/drivers/winisd",
                "/drivers/winisd/index.txt"
            ),
            driverMapper
        );

    // Matt remains an available input source. Enable it explicitly after
    // canonical source selection has been agreed; it must not silently
    // change the shipped bundle.
    var winIsdMattBundleBootstrap = new DriverBootstrap(
        DriverSource.SYSTEM, driverRepository,
        new WinIsdDriverParser(BundledDriverMaintenanceFactory.class,
            "/drivers/matt", "/drivers/matt/index.txt"),
        driverMapper);

    return new BundledDriverMaintenance(
        List.of(winIsdDefaultBundleBootstrap, vituixCadBootstrap),
        new DriverSanitizer(
            driverRepository,
            new DriverIdentityResolver(new DriverModelNormalizer(),
                new BigDecimalEvaluator(DecimalMath.MC)),
            new DriverQualityScorer(
                new BigDecimalEvaluator(DecimalMath.MC))
        ));
  }

}
