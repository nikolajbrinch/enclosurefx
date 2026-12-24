package org.enclosurefx.driver.persistence.v1.repositories;

import java.util.Optional;
import java.util.UUID;
import org.enclosurefx.driver.catalog.domain.DriverSource;
import org.enclosurefx.driver.catalog.domain.identity.CatalogIdentityResolver;
import org.enclosurefx.driver.catalog.domain.identity.DriverModelNormalizer;
import org.enclosurefx.driver.catalog.domain.identity.ManufacturerNormalizer;
import org.enclosurefx.persistence.jdbc.SqlExecutor;
import org.enclosurefx.driver.persistence.repositories.ManufacturerRepository;

public final class V1ManufacturerRepository implements ManufacturerRepository {
  private final SqlExecutor sql;
  private final ManufacturerNormalizer normalizer = new ManufacturerNormalizer();
  private final CatalogIdentityResolver identities =
      new CatalogIdentityResolver(normalizer, new DriverModelNormalizer());

  V1ManufacturerRepository(SqlExecutor sql) {
    this.sql = sql;
  }

  private Optional<UUID> findId(DriverSource source, String hash) {
    return sql.query("SELECT ID FROM MANUFACTURERS WHERE SOURCE = ? AND IDENTITY_HASH = ?",
        s -> { s.setString(1, source.name()); s.setString(2, hash); },
        rs -> (UUID) rs.getObject(1)).stream().findFirst();
  }

  @Override public UUID ensure(DriverSource source, String name) {
    String hash = identities.manufacturerHash(name);
    if (source == DriverSource.USER) {
      var system = findId(DriverSource.SYSTEM, hash);
      if (system.isPresent()) return system.get();
    }
    var existing = findId(source, hash);
    if (existing.isPresent()) return existing.get();
    sql.update("INSERT INTO MANUFACTURERS (ID, SOURCE, NAME, IDENTITY_HASH) VALUES (UUID(), ?, ?, ?)", s -> {
      s.setString(1, source.name());
      s.setString(2, normalizer.normalize(name));
      s.setString(3, hash);
    });
    return findId(source, hash).orElseThrow();
  }
}
