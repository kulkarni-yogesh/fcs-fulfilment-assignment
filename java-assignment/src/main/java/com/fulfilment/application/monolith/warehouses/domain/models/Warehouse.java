package com.fulfilment.application.monolith.warehouses.domain.models;

import com.fulfilment.application.monolith.warehouses.domain.WarehouseValidationException;
import java.time.LocalDateTime;
import java.util.List;

public class Warehouse {

  /** Database id; null when not yet persisted. */
  public Long id;

  public String businessUnitCode;
  public String location;
  public Integer capacity;
  public Integer stock;
  public LocalDateTime createdAt;
  public LocalDateTime archivedAt;

  /** Validations for create: BU code, stock vs capacity. Caller provides location and active-at-location. */
  public void validateForCreate(Location loc, List<Warehouse> activeAtLocation) {
    if (businessUnitCode == null || businessUnitCode.isBlank()) {
      throw new WarehouseValidationException("Business unit code is required");
    }
    int cap = capacity == null ? 0 : capacity;
    int stk = stock == null ? 0 : stock;
    if (stk > cap) {
      throw new WarehouseValidationException("Stock cannot exceed warehouse capacity");
    }
    if (activeAtLocation.size() >= loc.maxNumberOfWarehouses) {
      throw new WarehouseValidationException(
          "Maximum number of warehouses at location " + location + " already reached");
    }
    int totalCapacity = activeAtLocation.stream().mapToInt(w -> w.capacity == null ? 0 : w.capacity).sum();
    if (totalCapacity + cap > loc.maxCapacity) {
      throw new WarehouseValidationException(
          "Total capacity at location " + location + " would exceed maximum " + loc.maxCapacity);
    }
  }

  /**
   * Validations for replace: BU code, capacity accommodates stock, stock matches,
   * creation feasibility at new location. Excludes existing from count/capacity when at same location.
   */
  public void validateForReplace(Warehouse existing, Location loc, List<Warehouse> activeAtNewLocation) {
    if (businessUnitCode == null || businessUnitCode.isBlank()) {
      throw new WarehouseValidationException("Business unit code is required");
    }
    int existingStock = existing.stock == null ? 0 : existing.stock;
    int newCap = capacity == null ? 0 : capacity;
    int newStock = stock == null ? 0 : stock;
    if (newCap < existingStock) {
      throw new WarehouseValidationException(
          "New warehouse capacity must accommodate existing stock: " + existingStock);
    }
    if (newStock != existingStock) {
      throw new WarehouseValidationException(
          "Stock of the new warehouse must match the previous warehouse stock: " + existingStock);
    }
    boolean existingAtNewLocation = existing.location != null && existing.location.equals(location);
    int effectiveCount = existingAtNewLocation ? activeAtNewLocation.size() : activeAtNewLocation.size() + 1;
    if (effectiveCount > loc.maxNumberOfWarehouses) {
      throw new WarehouseValidationException(
          "Maximum number of warehouses at location " + location + " already reached");
    }
    int currentCapacity = activeAtNewLocation.stream().mapToInt(w -> w.capacity == null ? 0 : w.capacity).sum();
    int effectiveCapacity = existingAtNewLocation ? currentCapacity - (existing.capacity == null ? 0 : existing.capacity) + newCap : currentCapacity + newCap;
    if (effectiveCapacity > loc.maxCapacity) {
      throw new WarehouseValidationException(
          "Total capacity at location " + location + " would exceed maximum " + loc.maxCapacity);
    }
  }
}
