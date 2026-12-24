package org.enclosurefx.driver.persistence.repositories;

import java.util.List;
import java.util.Optional;

public interface Repository<ID, T> {

  ID save(T driver);

  void update(T driver);

  Optional<T> findById(ID id);

  List<T> findAll();

  void delete(ID id);

  long count();
}
