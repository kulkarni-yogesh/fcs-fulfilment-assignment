package com.fulfilment.application.monolith.warehouses.adapters.database;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class WarehouseRepository implements WarehouseStore, PanacheRepository<DbWarehouse> {

  @Override
  public List<Warehouse> getAll() {
    return this.listAll().stream().map(DbWarehouse::toWarehouse).toList();
  }

  @Override
  public List<Warehouse> getActiveByLocation(String location) {
    return find("location = ?1 and archivedAt is null", location)
        .list().stream().map(DbWarehouse::toWarehouse).toList();
  }

  @Override
  public void create(Warehouse warehouse) {
    DbWarehouse db = DbWarehouse.fromWarehouse(warehouse);
    persist(db);
    warehouse.id = db.id;
  }

  @Override
  public void update(Warehouse warehouse) {
    DbWarehouse db = warehouse.id != null
        ? findById(warehouse.id)
        : find("businessUnitCode", warehouse.businessUnitCode).firstResult();
    if (db == null) {
      return;
    }
    db.location = warehouse.location;
    db.capacity = warehouse.capacity;
    db.stock = warehouse.stock;
    db.createdAt = warehouse.createdAt;
    db.archivedAt = warehouse.archivedAt;
    persist(db);
    warehouse.id = db.id;
  }

  @Override
  public void remove(Warehouse warehouse) {
    DbWarehouse db = warehouse.id != null
        ? findById(warehouse.id)
        : find("businessUnitCode", warehouse.businessUnitCode).firstResult();
    if (db != null) {
      delete(db);
    }
  }

  @Override
  public Warehouse findActiveByBusinessUnitCode(String buCode) {
    if (buCode == null) {
      return null;
    }
    DbWarehouse db = find("businessUnitCode = ?1 and archivedAt is null", buCode).firstResult();
    return db == null ? null : db.toWarehouse();
  }

  @Override
  public Warehouse getById(Long id) {
    if (id == null) {
      return null;
    }
    DbWarehouse db = findById(id);
    return db == null ? null : db.toWarehouse();
  }
}
