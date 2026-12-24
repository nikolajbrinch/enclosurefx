package org.enclosurefx.serialization.v1.catalog;

import java.util.LinkedHashMap;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData;

final class DriverCatalogDataDocumentMapper {

  DriverCatalogDataDocument toDocument(DriverCatalogData data) {
    // Older entries have no metadata. Keep that distinction on the wire.
    if (DriverCatalogData.empty().equals(data)) {
      return null;
    }
    return new DriverCatalogDataDocument(
        data.verificationStatus().name(), data.aliases(), data.verifiedBy(),
        data.productCodes().stream().map(code ->
            new DriverCatalogDataDocument.ProductCodeDocument(
                code.type(), code.value(), code.url(), code.retrieved(), code.attributes())).toList(),
        toDocument(data.nominalImpedance()), data.defaultDatasetId(),
        data.datasets().stream().map(this::toDocument).toList(),
        data.rejected(), data.note(), data.attributes());
  }

  DriverCatalogData toDomain(DriverCatalogDataDocument data) {
    if (data == null) {
      return DriverCatalogData.empty();
    }
    return new DriverCatalogData(
        DriverCatalogData.VerificationStatus.valueOf(data.verificationStatus()),
        data.aliases(), data.verifiedBy(),
        data.productCodes().stream().map(code -> new DriverCatalogData.ProductCode(
            code.type(), code.value(), code.url(), code.retrieved(), code.attributes())).toList(),
        toDomain(data.nominalImpedance()), data.defaultDatasetId(),
        data.datasets().stream().map(this::toDomain).toList(),
        data.rejected(), data.note(), data.attributes());
  }

  private DriverCatalogDataDocument.QuantityDocument toDocument(DriverCatalogData.SourceQuantity quantity) {
    return quantity == null ? null
        : new DriverCatalogDataDocument.QuantityDocument(quantity.value(), quantity.unit(), quantity.attributes());
  }

  private DriverCatalogData.SourceQuantity toDomain(DriverCatalogDataDocument.QuantityDocument quantity) {
    return quantity == null ? null
        : new DriverCatalogData.SourceQuantity(quantity.value(), quantity.unit(), quantity.attributes());
  }

  private DriverCatalogDataDocument.DatasetDocument toDocument(DriverCatalogData.Dataset dataset) {
    var parameters = new LinkedHashMap<String, DriverCatalogDataDocument.QuantityDocument>();
    dataset.parameters().forEach((name, value) -> parameters.put(name, toDocument(value)));
    var coils = dataset.voiceCoils();
    return new DriverCatalogDataDocument.DatasetDocument(
        dataset.id(), dataset.kind(), dataset.origin(), parameters,
        coils == null ? null : new DriverCatalogDataDocument.VoiceCoilsDocument(coils.count(), coils.wiring(), coils.attributes()),
        dataset.calculatedInSource(), dataset.extra(), dataset.note(), dataset.attributes());
  }

  private DriverCatalogData.Dataset toDomain(DriverCatalogDataDocument.DatasetDocument dataset) {
    var parameters = new LinkedHashMap<String, DriverCatalogData.SourceQuantity>();
    dataset.parameters().forEach((name, value) -> parameters.put(name, toDomain(value)));
    var coils = dataset.voiceCoils();
    return new DriverCatalogData.Dataset(
        dataset.id(), dataset.kind(), dataset.origin(), parameters,
        coils == null ? null : new DriverCatalogData.VoiceCoils(coils.count(), coils.wiring(), coils.attributes()),
        dataset.calculatedInSource(), dataset.extra(), dataset.note(), dataset.attributes());
  }
}
