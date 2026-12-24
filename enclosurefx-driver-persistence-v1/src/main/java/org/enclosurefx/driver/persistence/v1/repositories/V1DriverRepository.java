package org.enclosurefx.driver.persistence.v1.repositories;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.enclosurefx.driver.catalog.domain.DriverCatalogEntry;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData;
import org.enclosurefx.driver.catalog.domain.DriverSource;
import org.enclosurefx.domain.driver.Driver;
import org.enclosurefx.domain.loudspeaker.DriverId;
import org.enclosurefx.math.DecimalMath;
import org.enclosurefx.math.function.BigDecimalEvaluator;
import org.enclosurefx.driver.catalog.domain.identity.CatalogIdentityResolver;
import org.enclosurefx.driver.catalog.domain.identity.ManufacturerNormalizer;
import org.enclosurefx.driver.catalog.domain.identity.DriverModelNormalizer;
import org.enclosurefx.persistence.jdbc.SqlExecutor;
import org.enclosurefx.persistence.jdbc.TransactionManager;
import org.enclosurefx.driver.persistence.repositories.DriverRepository;

/**
 * JDBC implementation of DRIVERS; manufacturer IDs are supplied by the service.
 */
public final class V1DriverRepository implements DriverRepository {
  private static final String SELECT =
      "SELECT D.*, M.NAME AS MANUFACTURER FROM DRIVERS D"
          + " JOIN MANUFACTURERS M ON D.MANUFACTURER_ID = M.ID";
  private final SqlExecutor sql;
  private final TransactionManager transactions;
  private final DriverRowMapper mapper;
  private final CatalogMetadataRepository metadata;
  private final ManufacturerNormalizer manufacturerNormalizer = new ManufacturerNormalizer();
  private final CatalogIdentityResolver identities =
      new CatalogIdentityResolver(manufacturerNormalizer, new DriverModelNormalizer());
  private final BigDecimalEvaluator evaluator = new BigDecimalEvaluator(DecimalMath.MC);

  V1DriverRepository(SqlExecutor sql, TransactionManager transactions, DriverRowMapper mapper,
      CatalogMetadataRepository metadata) {
    this.sql = sql;
    this.transactions = transactions;
    this.mapper = mapper;
    this.metadata = metadata;
  }

  private static DriverId id(String value) {
    return new DriverId(UUID.fromString(value));
  }

  @Override public Optional<DriverCatalogEntry> findById(DriverId id) {
    return transactions.inTransaction(() -> {
      return sql.query(SELECT + " WHERE D.ID = ?", s -> s.setObject(1, id.value()), mapper)
          .stream().findFirst().map(entry -> withMetadata(entry, metadata.findById(id)));
    });
  }

  @Override public List<DriverCatalogEntry> findAll() {
    return transactions.inTransaction(() -> {
      var entries = sql.query(SELECT, mapper);
      var data = metadata.findAll();
      return entries.stream()
          .map(entry -> withMetadata(entry, data.getOrDefault(entry.id(), DriverCatalogData.empty())))
          .toList();
    });
  }

  private static DriverCatalogEntry withMetadata(DriverCatalogEntry entry, DriverCatalogData data) {
    return new DriverCatalogEntry(entry.id(), entry.source(), entry.driver(), data);
  }

  @Override public long count() {
    return sql.query("SELECT COUNT(*) FROM DRIVERS", rs -> rs.getLong(1)).getFirst();
  }

  private String driverHash(Driver driver) {
    var impedance = driver.nominalImpedance().optional();
    if (impedance.isPresent()) {
      return identities.driverHash(driver.manufacturer(), driver.model(), evaluator.apply(impedance.get().ohms()));
    }
    return CatalogIdentityResolver.hash("driver:v1:"
        + identities.manufacturerKey(driver.manufacturer()).substring("manufacturer:v1:".length())
        + "|" + new DriverModelNormalizer().normalize(driver.model(), 0) + "|missing");
  }

  private int write(DriverCatalogEntry entry, boolean update, boolean generatedId, UUID manufacturerId) {
    var driver = entry.driver();
    String[] params = mapper.write(driver);
    StringBuilder columns = new StringBuilder("ID, SOURCE, MANUFACTURER_ID, IDENTITY_HASH, MODEL, ACTIVE");
    StringBuilder values = new StringBuilder(generatedId ? "UUID(), ?, ?, ?, ?, ?" : "?, ?, ?, ?, ?, ?");
    StringBuilder assignments = new StringBuilder(
        "SOURCE = ?, MANUFACTURER_ID = ?, IDENTITY_HASH = ?, MODEL = ?, ACTIVE = ?");
    for (String column : DriverRowMapper.PARAMETER_COLUMNS) {
      columns.append(", ").append(column);
      values.append(", ?");
      assignments.append(", ").append(column).append(" = ?");
    }
    String statement = update
        ? "UPDATE DRIVERS SET " + assignments + " WHERE ID = ?"
        : "INSERT INTO DRIVERS (" + columns + ") VALUES (" + values + ")";
    return sql.update(statement, s -> {
      int i = 1;
      if (!update && !generatedId) s.setObject(i++, entry.id().value());
      s.setString(i++, entry.source().name());
      s.setObject(i++, manufacturerId);
      s.setString(i++, driverHash(driver));
      s.setString(i++, driver.model());
      s.setBoolean(i++, driver.active());
      for (String param : params) s.setString(i++, param);
      if (update) s.setObject(i, entry.id().value());
    });
  }

  @Override public DriverId save(DriverCatalogEntry entry, UUID manufacturerId) {
    transactions.inTransaction(() -> {
      write(entry, false, false, manufacturerId);
      metadata.insert(entry.id(), entry.catalogData());
    });
    return entry.id();
  }

  @Override public DriverId save(DriverSource source, Driver driver, DriverCatalogData catalogData,
      UUID manufacturerId) {
    return transactions.inTransaction(() -> {
      // The physical insert uses HSQLDB's UUID() function; attach the metadata to that ID.
      write(new DriverCatalogEntry(new DriverId(new UUID(0, 0)), source, driver, catalogData),
          false, true, manufacturerId);
      var id = findMatchingId(source, driver).orElseThrow();
      metadata.insert(id, catalogData);
      return id;
    });
  }

  @Override public void update(DriverCatalogEntry entry, UUID manufacturerId) {
    transactions.inTransaction(() -> {
      if (write(entry, true, false, manufacturerId) != 1) {
        throw new IllegalArgumentException("Unknown driver " + entry.id());
      }
      metadata.replace(entry.id(), entry.catalogData());
    });
  }

  @Override public List<DriverId> findIdsBySource(DriverSource source) {
    return sql.query("SELECT ID FROM DRIVERS WHERE SOURCE = ?",
        s -> s.setString(1, source.name()), rs -> id(rs.getString(1)));
  }

  @Override public Optional<DriverId> findMatchingId(DriverSource source, Driver driver) {
    return sql.query("SELECT ID FROM DRIVERS WHERE SOURCE = ? AND IDENTITY_HASH = ?",
        s -> { s.setString(1, source.name()); s.setString(2, driverHash(driver)); },
        rs -> id(rs.getString(1))).stream().findFirst();
  }

  @Override public void delete(DriverId id) {
    sql.update("DELETE FROM DRIVERS WHERE ID = ?", s -> s.setObject(1, id.value()));
  }

  @Override public void deleteBySource(DriverSource source) {
    sql.update("DELETE FROM DRIVERS WHERE SOURCE = ?", s -> s.setString(1, source.name()));
  }
}
