package org.enclosurefx.serialization.v1.catalog;

import java.util.LinkedHashMap;
import org.enclosurefx.driver.catalog.domain.CatalogParameter;
import org.enclosurefx.driver.catalog.domain.CatalogToken;
import org.enclosurefx.driver.catalog.domain.CatalogUnit;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.CoilWiring;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.DatasetKind;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.Origin;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.ProductCodeType;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.VerificationSource;

final class DriverCatalogDataDocumentMapper {

  DriverCatalogDataDocument toDocument(DriverCatalogData data) {
    // Older entries have no metadata. Keep that distinction on the wire.
    if (DriverCatalogData.empty().equals(data)) {
      return null;
    }
    return new DriverCatalogDataDocument(
        data.verificationStatus().token(), data.aliases(), CatalogToken.texts(data.verifiedBy()),
        data.productCodes().stream().map(code ->
            new DriverCatalogDataDocument.ProductCodeDocument(
                code.type().token(), code.value(), code.url(), code.retrieved(), code.attributes())).toList(),
        toDocument(data.nominalImpedance()), data.defaultDatasetId(),
        data.datasets().stream().map(this::toDocument).toList(),
        data.rejected(), data.note(), data.storedAttributes());
  }

  DriverCatalogData toDomain(DriverCatalogDataDocument data) {
    if (data == null) {
      return DriverCatalogData.empty();
    }
    return new DriverCatalogData(
        DriverCatalogData.storedType(data.attributes()),
        DriverCatalogData.VerificationStatus.fromStoredToken(data.verificationStatus()),
        data.aliases(), data.verifiedBy().stream()
            .map(value -> CatalogToken.read(VerificationSource.class, value, "verifiedBy")).toList(),
        data.productCodes().stream().map(code -> new DriverCatalogData.ProductCode(
            CatalogToken.read(ProductCodeType.class, code.type(), "productCodes.type"),
            code.value(), code.url(), code.retrieved(), code.attributes())).toList(),
        toDomain(data.nominalImpedance()), data.defaultDatasetId(),
        data.datasets().stream().map(this::toDomain).toList(),
        data.rejected(), data.note(), DriverCatalogData.supplementalAttributes(data.attributes()));
  }

  private DriverCatalogDataDocument.QuantityDocument toDocument(DriverCatalogData.SourceQuantity quantity) {
    return quantity == null ? null
        : new DriverCatalogDataDocument.QuantityDocument(quantity.value(), CatalogToken.text(quantity.unit()), quantity.attributes());
  }

  private DriverCatalogData.SourceQuantity toDomain(DriverCatalogDataDocument.QuantityDocument quantity) {
    return quantity == null ? null
        : new DriverCatalogData.SourceQuantity(quantity.value(), CatalogToken.optional(CatalogUnit.class, quantity.unit(), "unit"), quantity.attributes());
  }

  private DriverCatalogDataDocument.DatasetDocument toDocument(DriverCatalogData.Dataset dataset) {
    var parameters = new LinkedHashMap<String, DriverCatalogDataDocument.QuantityDocument>();
    dataset.parameters().forEach((name, value) -> parameters.put(name.token(), toDocument(value)));
    var coils = dataset.voiceCoils();
    return new DriverCatalogDataDocument.DatasetDocument(
        dataset.id(), dataset.kind().token(), dataset.origin().fields(), parameters,
        coils == null ? null : new DriverCatalogDataDocument.VoiceCoilsDocument(coils.count(), CatalogToken.text(coils.wiring()), coils.attributes()),
        CatalogToken.texts(dataset.calculatedInSource()), dataset.extra(), dataset.note(), dataset.attributes());
  }

  private DriverCatalogData.Dataset toDomain(DriverCatalogDataDocument.DatasetDocument dataset) {
    var parameters = new LinkedHashMap<CatalogParameter, DriverCatalogData.SourceQuantity>();
    dataset.parameters().forEach((name, value) -> parameters.put(CatalogToken.read(CatalogParameter.class, name, "parameter name"), toDomain(value)));
    var coils = dataset.voiceCoils();
    return new DriverCatalogData.Dataset(
        dataset.id(), CatalogToken.read(DatasetKind.class, dataset.kind(), "dataset.kind"),
        Origin.fromFields(dataset.origin()), parameters,
        coils == null ? null : new DriverCatalogData.VoiceCoils(coils.count(), CatalogToken.optional(CoilWiring.class, coils.wiring(), "voiceCoils.wiring"), coils.attributes()),
        dataset.calculatedInSource().stream()
            .map(value -> CatalogToken.read(CatalogParameter.class, value, "calculatedInSource")).toList(),
        dataset.extra(), dataset.note(), dataset.attributes());
  }
}
