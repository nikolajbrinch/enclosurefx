package org.enclosurefx.application.tools.importing;

import org.enclosurefx.persistence.identity.ManufacturerNormalizer;
import org.enclosurefx.persistence.identity.DriverModelNormalizer;

import java.util.List;
import org.enclosurefx.application.context.ApplicationContextFactory;
import org.enclosurefx.domain.catalog.DriverSource;
import org.enclosurefx.math.DecimalMath;
import org.enclosurefx.math.function.BigDecimalEvaluator;
import org.enclosurefx.application.services.DriverService;
import org.enclosurefx.application.tools.importing.vituixcad.VituixCadDriverParser;
import org.enclosurefx.application.tools.importing.winisd.WinIsdDriverParser;

public final class BundledDriverMaintenanceFactory {

  public static BundledDriverMaintenance create(DriverService driverRepository) {
    var driverMapper =
        new DriverMapper(
            new ManufacturerNormalizer(),
            new NominalDiameterResolver(),
            new NominalImpedanceResolver(),
            new DriverLimitsResolver()
        );

    var vituixCadBootstrap =
        new DriverBootstrap(
            DriverSource.SYSTEM,
            driverRepository,
            new VituixCadDriverParser(
                () -> ApplicationContextFactory.class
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
                ApplicationContextFactory.class,
                "/drivers/winisd",
                "/drivers/winisd/index.txt"
            ),
            driverMapper
        );

//    var winIsdMattBundleBootstrap =
//        new DriverBootstrap(
//            DriverSource.BUNDLED,
//            driverRepository,
//            new WinIsdDriverParser(
//                ApplicationContextFactory.class,
//                "/drivers/matt",
//                "/drivers/matt/index.txt"
//            ),
//            driverMapper
//        );

    return new BundledDriverMaintenance(
        List.of(winIsdDefaultBundleBootstrap, /* winIsdMattBundleBootstrap, */ vituixCadBootstrap),
        new DriverSanitizer(
            driverRepository,
            new DriverIdentityResolver(new DriverModelNormalizer(),
                new BigDecimalEvaluator(DecimalMath.MC)),
            new DriverQualityScorer(
                new BigDecimalEvaluator(DecimalMath.MC))
        ));
  }

}
