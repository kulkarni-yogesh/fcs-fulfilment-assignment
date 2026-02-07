package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.WarehouseValidationException;
import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.CreateWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class CreateWarehouseUseCase implements CreateWarehouseOperation {

  private final WarehouseStore warehouseStore;
  private final LocationResolver locationResolver;

  public CreateWarehouseUseCase(WarehouseStore warehouseStore, LocationResolver locationResolver) {
    this.warehouseStore = warehouseStore;
    this.locationResolver = locationResolver;
  }

  @Override
  public void create(Warehouse warehouse) {
    if (warehouse.businessUnitCode == null || warehouse.businessUnitCode.isBlank()) {
      throw new WarehouseValidationException("Business unit code is required");
    }

    if (warehouseStore.findByBusinessUnitCode(warehouse.businessUnitCode) != null) {
      throw new WarehouseValidationException(
          "Business unit code already exists: " + warehouse.businessUnitCode);
    }

    Location loc = locationResolver.resolveByIdentifier(warehouse.location);
    if (loc == null) {
      throw new WarehouseValidationException("Invalid or unknown location: " + warehouse.location);
    }

    List<Warehouse> activeAtLocation =
        warehouseStore.getAll().stream()
            .filter(w -> warehouse.location.equals(w.location) && w.archivedAt == null)
            .toList();
    if (activeAtLocation.size() >= loc.maxNumberOfWarehouses) {
      throw new WarehouseValidationException(
          "Maximum number of warehouses at location " + warehouse.location + " already reached");
    }

    int totalCapacityAtLocation =
        activeAtLocation.stream()
            .mapToInt(w -> w.capacity == null ? 0 : w.capacity)
            .sum();
    int newCapacity = warehouse.capacity == null ? 0 : warehouse.capacity;
    if (totalCapacityAtLocation + newCapacity > loc.maxCapacity) {
      throw new WarehouseValidationException(
          "Total capacity at location " + warehouse.location + " would exceed maximum "
              + loc.maxCapacity);
    }

    int stock = warehouse.stock == null ? 0 : warehouse.stock;
    if (stock > newCapacity) {
      throw new WarehouseValidationException(
          "Stock cannot exceed warehouse capacity");
    }

    warehouse.createdAt = LocalDateTime.now();
    warehouse.archivedAt = null;
    warehouseStore.create(warehouse);
  }
}
