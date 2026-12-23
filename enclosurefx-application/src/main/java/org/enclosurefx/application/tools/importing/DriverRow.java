package org.enclosurefx.application.tools.importing;

public record DriverRow(
    String manufacturer,
    String brand,
    String model,
    String type,
    String status,

    String nominalImpedanceOhms,
    String nominalDiameterMetres,
    String effectiveDiameterMetres,
    String outerDiameterMetres,
    String depthMetres,

    String reOhms,
    String fsHz,
    String qms,
    String qes,
    String qts,
    String rmsNewtonSecondsPerMetre,
    String mmsKilograms,
    String cmsMetresPerNewton,
    String vasCubicMetres,
    String sdSquareMetres,
    String blTeslaMetres,
    String powerWatts,
    String xmaxMetres,
    String leHenries) {

}
