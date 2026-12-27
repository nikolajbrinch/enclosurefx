package org.enclosurefx.driver.persistence.v1.repositories;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.enclosurefx.domain.loudspeaker.DriverId;
import org.enclosurefx.driver.catalog.domain.CatalogParameter;
import org.enclosurefx.driver.catalog.domain.CatalogToken;
import org.enclosurefx.driver.catalog.domain.CatalogUnit;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.CoilWiring;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.DatasetKind;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.Origin;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.ProductCodeType;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.VerificationSource;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.Dataset;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.ProductCode;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.SourceQuantity;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.VerificationStatus;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.VoiceCoils;
import org.enclosurefx.driver.persistence.v1.documents.catalog.SourceQuantityDocument;
import org.enclosurefx.driver.persistence.v1.documents.catalog.VoiceCoilsDocument;
import org.enclosurefx.persistence.jdbc.RowMapper;
import org.enclosurefx.persistence.jdbc.SqlExecutor;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/**
 * Stores the catalog-only portion of a driver. The caller owns the transaction
 * that includes both the physical driver row and these related rows.
 */
final class CatalogMetadataRepository {
  private static final TypeReference<List<String>> STRINGS = new TypeReference<>() {};
  private static final TypeReference<Map<String, Object>> OBJECT = new TypeReference<>() {};
  private static final TypeReference<List<Map<String, Object>>> OBJECTS = new TypeReference<>() {};
  private static final TypeReference<Map<String, SourceQuantityDocument>> PARAMETERS =
      new TypeReference<>() {};

  private static final String INSERT_METADATA = """
      INSERT INTO DRIVER_CATALOG_METADATA (
          DRIVER_ID, VERIFICATION_STATUS, ALIASES_JSON, VERIFIED_BY_JSON,
          NOMINAL_IMPEDANCE_SOURCE_JSON, DEFAULT_DATASET_ID, REJECTED_JSON, NOTE, ATTRIBUTES_JSON)
      VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
      """;
  private static final String INSERT_DATASET = """
      INSERT INTO DRIVER_DATASETS (
          DRIVER_ID, DATASET_ID, ORDINAL_POSITION, KIND, ORIGIN_JSON, PARAMETERS_JSON,
          VOICE_COILS_JSON, CALCULATED_IN_SOURCE_JSON, EXTRA_JSON, NOTE, ATTRIBUTES_JSON)
      VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
      """;
  private static final String INSERT_PRODUCT_CODE = """
      INSERT INTO DRIVER_PRODUCT_CODES (
          DRIVER_ID, ORDINAL_POSITION, CODE_TYPE, CODE_VALUE, SOURCE_URL, RETRIEVED, ATTRIBUTES_JSON)
      VALUES (?, ?, ?, ?, ?, ?, ?)
      """;

  private final SqlExecutor sql;
  private final JsonMapper json;

  CatalogMetadataRepository(SqlExecutor sql, JsonMapper json) {
    this.sql = sql;
    this.json = json;
  }

  DriverCatalogData findById(DriverId id) {
    return read(id).getOrDefault(id, DriverCatalogData.empty());
  }

  Map<DriverId, DriverCatalogData> findAll() {
    return read(null);
  }

  /**
   * Load the related collections in bounded queries rather than adding an
   * extra query per driver during a full catalog read.
   */
  private Map<DriverId, DriverCatalogData> read(DriverId id) {
    var headers = query("SELECT * FROM DRIVER_CATALOG_METADATA", id, "", this::readHeader);
    if (headers.isEmpty()) {
      return Map.of();
    }
    var datasets = group(query("SELECT * FROM DRIVER_DATASETS", id,
        " ORDER BY DRIVER_ID, ORDINAL_POSITION", this::readDataset));
    var codes = group(query("SELECT * FROM DRIVER_PRODUCT_CODES", id,
        " ORDER BY DRIVER_ID, ORDINAL_POSITION", this::readProductCode));

    var result = new LinkedHashMap<DriverId, DriverCatalogData>();
    for (var header : headers) {
      result.put(header.id(), new DriverCatalogData(
          DriverCatalogData.storedType(header.attributes()),
          header.status(), header.aliases(), header.verifiedBy().stream()
              .map(value -> CatalogToken.read(VerificationSource.class, value, "verifiedBy")).toList(),
          codes.getOrDefault(header.id(), List.of()), header.nominalImpedance(),
          header.defaultDatasetId(), datasets.getOrDefault(header.id(), List.of()),
          header.rejected(), header.note(), DriverCatalogData.supplementalAttributes(header.attributes())));
    }
    return result;
  }

  private <T> List<T> query(String select, DriverId id, String order, RowMapper<T> mapper) {
    return id == null
        ? sql.query(select + order, mapper)
        : sql.query(select + " WHERE DRIVER_ID = ?" + order,
            statement -> statement.setObject(1, id.value()), mapper);
  }

  private static <T> Map<DriverId, List<T>> group(List<Owned<T>> rows) {
    var result = new LinkedHashMap<DriverId, List<T>>();
    for (var row : rows) {
      result.computeIfAbsent(row.id(), ignored -> new ArrayList<>()).add(row.value());
    }
    return result;
  }

  private static DriverId id(ResultSet rs) throws SQLException {
    return new DriverId(UUID.fromString(rs.getString("DRIVER_ID")));
  }

  private Header readHeader(ResultSet rs) throws SQLException {
    return new Header(id(rs), VerificationStatus.fromStoredToken(rs.getString("VERIFICATION_STATUS")),
        readJson(rs, "ALIASES_JSON", STRINGS), readJson(rs, "VERIFIED_BY_JSON", STRINGS),
        toDomain(readNullable(rs, "NOMINAL_IMPEDANCE_SOURCE_JSON", SourceQuantityDocument.class)),
        rs.getString("DEFAULT_DATASET_ID"), readJson(rs, "REJECTED_JSON", OBJECTS),
        rs.getString("NOTE"), readJson(rs, "ATTRIBUTES_JSON", OBJECT));
  }

  private Owned<Dataset> readDataset(ResultSet rs) throws SQLException {
    var parameters = new LinkedHashMap<CatalogParameter, SourceQuantity>();
    readJson(rs, "PARAMETERS_JSON", PARAMETERS)
        .forEach((name, value) -> parameters.put(CatalogToken.read(CatalogParameter.class, name, "parameter name"), toDomain(value)));
    var coils = readNullable(rs, "VOICE_COILS_JSON", VoiceCoilsDocument.class);
    return new Owned<>(id(rs), new Dataset(
        rs.getString("DATASET_ID"), CatalogToken.read(DatasetKind.class, rs.getString("KIND"), "dataset.kind"),
        Origin.fromFields(readJson(rs, "ORIGIN_JSON", OBJECT)),
        parameters, coils == null ? null : new VoiceCoils(coils.count(), CatalogToken.optional(CoilWiring.class, coils.wiring(), "voiceCoils.wiring"), coils.attributes()),
        readJson(rs, "CALCULATED_IN_SOURCE_JSON", STRINGS).stream()
            .map(value -> CatalogToken.read(CatalogParameter.class, value, "calculatedInSource")).toList(),
        readJson(rs, "EXTRA_JSON", OBJECT),
        rs.getString("NOTE"), readJson(rs, "ATTRIBUTES_JSON", OBJECT)));
  }

  private Owned<ProductCode> readProductCode(ResultSet rs) throws SQLException {
    return new Owned<>(id(rs), new ProductCode(
        CatalogToken.read(ProductCodeType.class, rs.getString("CODE_TYPE"), "productCodes.type"), rs.getString("CODE_VALUE"),
        rs.getString("SOURCE_URL"), rs.getString("RETRIEVED"), readJson(rs, "ATTRIBUTES_JSON", OBJECT)));
  }

  private <T> T readJson(ResultSet rs, String column, TypeReference<T> type) throws SQLException {
    var text = rs.getString(column);
    if (text == null) {
      throw new SQLException("Missing catalog JSON column " + column);
    }
    try {
      T result = json.readValue(text, type);
      if (result == null) {
        throw new SQLException("Null catalog JSON column " + column);
      }
      return result;
    } catch (RuntimeException failure) {
      throw new SQLException("Invalid catalog JSON column " + column, failure);
    }
  }

  private <T> T readNullable(ResultSet rs, String column, Class<T> type) throws SQLException {
    var text = rs.getString(column);
    if (text == null) {
      return null;
    }
    try {
      return json.readValue(text, type);
    } catch (RuntimeException failure) {
      throw new SQLException("Invalid catalog JSON column " + column, failure);
    }
  }

  void insert(DriverId id, DriverCatalogData data) {
    if (DriverCatalogData.empty().equals(data)) {
      return;
    }
    sql.update(INSERT_METADATA, statement -> {
      statement.setObject(1, id.value());
      statement.setString(2, data.verificationStatus().token());
      statement.setString(3, json.writeValueAsString(data.aliases()));
      statement.setString(4, json.writeValueAsString(CatalogToken.texts(data.verifiedBy())));
      statement.setString(5, nullableJson(toDocument(data.nominalImpedance())));
      statement.setString(6, data.defaultDatasetId());
      statement.setString(7, json.writeValueAsString(data.rejected()));
      statement.setString(8, data.note());
      statement.setString(9, json.writeValueAsString(data.storedAttributes()));
    });
    for (int i = 0; i < data.datasets().size(); i++) {
      insertDataset(id, i, data.datasets().get(i));
    }
    for (int i = 0; i < data.productCodes().size(); i++) {
      insertProductCode(id, i, data.productCodes().get(i));
    }
  }

  /** Replace the complete snapshot; the dependent rows are cascade-deleted. */
  void replace(DriverId id, DriverCatalogData data) {
    sql.update("DELETE FROM DRIVER_CATALOG_METADATA WHERE DRIVER_ID = ?",
        statement -> statement.setObject(1, id.value()));
    insert(id, data);
  }

  private void insertDataset(DriverId id, int position, Dataset dataset) {
    var parameters = new LinkedHashMap<String, SourceQuantityDocument>();
    dataset.parameters().forEach((name, value) -> parameters.put(name.token(), toDocument(value)));
    var coils = dataset.voiceCoils();
    sql.update(INSERT_DATASET, statement -> {
      statement.setObject(1, id.value());
      statement.setString(2, dataset.id());
      statement.setInt(3, position);
      statement.setString(4, dataset.kind().token());
      statement.setString(5, json.writeValueAsString(dataset.origin().fields()));
      statement.setString(6, json.writeValueAsString(parameters));
      statement.setString(7, nullableJson(coils == null ? null
          : new VoiceCoilsDocument(coils.count(), CatalogToken.text(coils.wiring()), coils.attributes())));
      statement.setString(8, json.writeValueAsString(CatalogToken.texts(dataset.calculatedInSource())));
      statement.setString(9, json.writeValueAsString(dataset.extra()));
      statement.setString(10, dataset.note());
      statement.setString(11, json.writeValueAsString(dataset.attributes()));
    });
  }

  private void insertProductCode(DriverId id, int position, ProductCode code) {
    sql.update(INSERT_PRODUCT_CODE, statement -> {
      statement.setObject(1, id.value());
      statement.setInt(2, position);
      statement.setString(3, code.type().token());
      statement.setString(4, code.value());
      statement.setString(5, code.url());
      statement.setString(6, code.retrieved());
      statement.setString(7, json.writeValueAsString(code.attributes()));
    });
  }

  private String nullableJson(Object value) {
    return value == null ? null : json.writeValueAsString(value);
  }

  private static SourceQuantityDocument toDocument(SourceQuantity quantity) {
    return quantity == null ? null
        : new SourceQuantityDocument(quantity.value(), CatalogToken.text(quantity.unit()), quantity.attributes());
  }

  private static SourceQuantity toDomain(SourceQuantityDocument quantity) {
    return quantity == null ? null
        : new SourceQuantity(quantity.value(), CatalogToken.optional(CatalogUnit.class, quantity.unit(), "unit"), quantity.attributes());
  }

  private record Owned<T>(DriverId id, T value) {}

  private record Header(DriverId id, VerificationStatus status, List<String> aliases,
                        List<String> verifiedBy, SourceQuantity nominalImpedance,
                        String defaultDatasetId, List<Map<String, Object>> rejected,
                        String note, Map<String, Object> attributes) {}
}
