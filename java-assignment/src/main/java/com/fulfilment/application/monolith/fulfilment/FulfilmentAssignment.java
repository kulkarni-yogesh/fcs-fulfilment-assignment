package com.fulfilment.application.monolith.fulfilment;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Associates a Warehouse as a fulfilment unit for a Product at a Store.
 * Constraints: max 2 warehouses per product per store; max 3 warehouses per store;
 * max 5 product types per warehouse.
 */
@Entity
@Table(
    name = "fulfilment_assignment",
    uniqueConstraints = @UniqueConstraint(columnNames = {"storeId", "productId", "warehouseId"}))
public class FulfilmentAssignment extends PanacheEntity {

  public Long storeId;
  public Long productId;
  public Long warehouseId;

  public FulfilmentAssignment() {}

  public FulfilmentAssignment(Long storeId, Long productId, Long warehouseId) {
    this.storeId = storeId;
    this.productId = productId;
    this.warehouseId = warehouseId;
  }
}
