package org.enclosurefx.driver.persistence.v1.repositories;

import javax.sql.DataSource;
import org.enclosurefx.persistence.jdbc.SqlExecutor;
import org.enclosurefx.persistence.jdbc.TransactionManager;
import org.enclosurefx.driver.persistence.v1.json.JsonMapperFactory;
import org.enclosurefx.driver.persistence.repositories.DriverRepository;
import org.enclosurefx.driver.persistence.repositories.ManufacturerRepository;

public final class V1RepositoryFactory {
  private final SqlExecutor executor;
  private final TransactionManager transactions;

  public V1RepositoryFactory(DataSource dataSource) {
    this.transactions = new TransactionManager(dataSource);
    this.executor = new SqlExecutor(transactions);
  }

  public TransactionManager transactionManager() {
    return transactions;
  }

  public void inTransaction(Runnable work) {
    transactions.inTransaction(work);
  }

  public ManufacturerRepository createManufacturerRepository() {
    return new V1ManufacturerRepository(executor);
  }

  public DriverRepository createDriverRepository() {
    var json = JsonMapperFactory.create();
    return new V1DriverRepository(executor, transactions, new DriverRowMapper(json),
        new CatalogMetadataRepository(executor, json));
  }
}
