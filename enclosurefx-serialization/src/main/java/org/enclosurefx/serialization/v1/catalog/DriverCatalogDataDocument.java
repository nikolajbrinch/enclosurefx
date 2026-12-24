package org.enclosurefx.serialization.v1.catalog;

import java.util.List;
import java.util.Map;

/** Catalog metadata on the bundle boundary; never used by workspace documents. */
public record DriverCatalogDataDocument(
    String verificationStatus,
    List<String> aliases,
    List<String> verifiedBy,
    List<ProductCodeDocument> productCodes,
    QuantityDocument nominalImpedance,
    String defaultDatasetId,
    List<DatasetDocument> datasets,
    List<Map<String, Object>> rejected,
    String note,
    Map<String, Object> attributes
) {
  public record ProductCodeDocument(String type, String value, String url, String retrieved,
                                    Map<String, Object> attributes) {}

  public record QuantityDocument(String value, String unit, Map<String, Object> attributes) {}

  public record VoiceCoilsDocument(int count, String wiring, Map<String, Object> attributes) {}

  public record DatasetDocument(
      String id,
      String kind,
      Map<String, Object> origin,
      Map<String, QuantityDocument> parameters,
      VoiceCoilsDocument voiceCoils,
      List<String> calculatedInSource,
      Map<String, Object> extra,
      String note,
      Map<String, Object> attributes
  ) {}
}
