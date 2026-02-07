package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.WarehouseNotFoundException;
import com.fulfilment.application.monolith.warehouses.domain.WarehouseValidationException;
import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.ReplaceWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.LocalDateTime;

@ApplicationScoped
public class ReplaceWarehouseUseCase implements ReplaceWarehouseOperation {

  private final WarehouseStore warehouseStore;
  private final LocationResolver locationResolver;

  public ReplaceWarehouseUseCase(WarehouseStore warehouseStore, LocationResolver locationResolver) {
    this.warehouseStore = warehouseStore;
    this.locationResolver = locationResolver;
  }

  @Override
  public void replace(Warehouse newWarehouse) {
    if (newWarehouse.businessUnitCode == null || newWarehouse.businessUnitCode.isBlank()) {
      throw new WarehouseValidationException("Business unit code is required");
    }

    Warehouse existing = warehouseStore.findByBusinessUnitCode(newWarehouse.businessUnitCode);
    if (existing == null) {
      throw new WarehouseNotFoundException(
          "Warehouse not found for business unit code: " + newWarehouse.businessUnitCode);
    }

    Location loc = locationResolver.resolveByIdentifier(newWarehouse.location);
    if (loc == null) {
      throw new WarehouseValidationException("Invalid or unknown location: " + newWarehouse.location);
    }

    int existingStock = existing.stock == null ? 0 : existing.stock;
    int newCapacity = newWarehouse.capacity == null ? 0 : newWarehouse.capacity;
    int newStock = newWarehouse.stock == null ? 0 : newWarehouse.stock;

    if (newCapacity < existingStock) {
      throw new WarehouseValidationException(
          "New warehouse capacity must accommodate existing stock: " + existingStock);
    }

    if (newStock != existingStock) {
      throw new WarehouseValidationException(
          "Stock of the new warehouse must match the previous warehouse stock: " + existingStock);
    }

    Warehouse toSave = new Warehouse();
    toSave.id = existing.id;
    toSave.businessUnitCode = newWarehouse.businessUnitCode;
    toSave.location = newWarehouse.location;
    toSave.capacity = newWarehouse.capacity;
    toSave.stock = newWarehouse.stock;
    toSave.createdAt = LocalDateTime.now();
    toSave.archivedAt = null;

    warehouseStore.update(toSave);
  }
}
