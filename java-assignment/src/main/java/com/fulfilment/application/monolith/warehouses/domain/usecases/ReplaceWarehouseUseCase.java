package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.WarehouseNotFoundException;
import com.fulfilment.application.monolith.warehouses.domain.WarehouseValidationException;
import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.ReplaceWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class ReplaceWarehouseUseCase implements ReplaceWarehouseOperation {

  private final WarehouseStore warehouseStore;
  private final LocationResolver locationResolver;

  public ReplaceWarehouseUseCase(WarehouseStore warehouseStore, LocationResolver locationResolver) {
    this.warehouseStore = warehouseStore;
    this.locationResolver = locationResolver;
  }

  @Override
  @Transactional
  public void replace(Warehouse newWarehouse) {
    Warehouse existing = warehouseStore.findActiveByBusinessUnitCode(newWarehouse.businessUnitCode);
    if (existing == null) {
      throw new WarehouseNotFoundException(
          "Warehouse not found for business unit code: " + newWarehouse.businessUnitCode);
    }

    Location loc = locationResolver.resolveByIdentifier(newWarehouse.location);
    if (loc == null) {
      throw new WarehouseValidationException("Invalid or unknown location: " + newWarehouse.location);
    }

    List<Warehouse> activeAtNewLocation = warehouseStore.getActiveByLocation(newWarehouse.location);
    newWarehouse.validateForReplace(existing, loc, activeAtNewLocation);

    // Per Briefing: archive (hard delete) current, then create new with same BU code
    warehouseStore.remove(existing);

    Warehouse toCreate = new Warehouse();
    toCreate.businessUnitCode = newWarehouse.businessUnitCode;
    toCreate.location = newWarehouse.location;
    toCreate.capacity = newWarehouse.capacity;
    toCreate.stock = newWarehouse.stock;
    toCreate.createdAt = LocalDateTime.now();
    toCreate.archivedAt = null;
    warehouseStore.create(toCreate);
  }
}
