package com.fulfilment.application.monolith.warehouses.domain.ports;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import java.util.List;

public interface WarehouseStore {

  List<Warehouse> getAll();

  /** Active warehouses (archivedAt is null) at the given location. */
  List<Warehouse> getActiveByLocation(String location);

  void create(Warehouse warehouse);

  void update(Warehouse warehouse);

  void remove(Warehouse warehouse);

  /** Find active warehouse by business unit code (archivedAt is null). */
  Warehouse findActiveByBusinessUnitCode(String buCode);

  /** Find warehouse by database id. */
  Warehouse getById(Long id);
}
