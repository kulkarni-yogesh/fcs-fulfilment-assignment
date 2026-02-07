package com.fulfilment.application.monolith.fulfilment;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.List;

/**
 * Manages Product-Warehouse-Store fulfilment associations with constraints:
 * - Max 2 warehouses per product per store
 * - Max 3 warehouses per store
 * - Max 5 product types per warehouse
 */
@ApplicationScoped
public class FulfilmentService {

  private static final int MAX_WAREHOUSES_PER_PRODUCT_PER_STORE = 2;
  private static final int MAX_WAREHOUSES_PER_STORE = 3;
  private static final int MAX_PRODUCTS_PER_WAREHOUSE = 5;

  @Transactional
  public FulfilmentAssignment assign(Long storeId, Long productId, Long warehouseId) {
    if (storeId == null || productId == null || warehouseId == null) {
      throw new FulfilmentValidationException("storeId, productId and warehouseId are required");
    }

    if (FulfilmentAssignment.find("storeId = ?1 and productId = ?2 and warehouseId = ?3",
            storeId, productId, warehouseId)
        .firstResult() != null) {
      throw new FulfilmentValidationException(
          "Assignment already exists for store=" + storeId + ", product=" + productId + ", warehouse=" + warehouseId);
    }

    long countForProductStore =
        FulfilmentAssignment.count("storeId = ?1 and productId = ?2", storeId, productId);
    if (countForProductStore >= MAX_WAREHOUSES_PER_PRODUCT_PER_STORE) {
      throw new FulfilmentValidationException(
          "Product can be fulfilled by at most " + MAX_WAREHOUSES_PER_PRODUCT_PER_STORE
              + " warehouses per store");
    }

    boolean warehouseAlreadyFulfilsStore =
        FulfilmentAssignment.find("storeId = ?1 and warehouseId = ?2", storeId, warehouseId)
            .firstResult() != null;
    if (!warehouseAlreadyFulfilsStore) {
      long distinctWarehousesForStore =
          FulfilmentAssignment.find("storeId", storeId).list().stream()
              .map(FulfilmentAssignment.class::cast)
              .map(a -> a.warehouseId)
              .distinct()
              .count();
      if (distinctWarehousesForStore >= MAX_WAREHOUSES_PER_STORE) {
        throw new FulfilmentValidationException(
            "Store can be fulfilled by at most " + MAX_WAREHOUSES_PER_STORE + " warehouses");
      }
    }

    boolean productAlreadyInWarehouse =
        FulfilmentAssignment.find("warehouseId = ?1 and productId = ?2", warehouseId, productId)
            .firstResult() != null;
    if (!productAlreadyInWarehouse) {
      long distinctProductsForWarehouse =
          FulfilmentAssignment.find("warehouseId", warehouseId).list().stream()
              .map(FulfilmentAssignment.class::cast)
              .map(a -> a.productId)
              .distinct()
              .count();
      if (distinctProductsForWarehouse >= MAX_PRODUCTS_PER_WAREHOUSE) {
        throw new FulfilmentValidationException(
            "Warehouse can store at most " + MAX_PRODUCTS_PER_WAREHOUSE + " product types");
      }
    }

    FulfilmentAssignment assignment = new FulfilmentAssignment(storeId, productId, warehouseId);
    assignment.persist();
    return assignment;
  }

  @Transactional
  public void unassign(Long storeId, Long productId, Long warehouseId) {
    FulfilmentAssignment assignment =
        FulfilmentAssignment.find("storeId = ?1 and productId = ?2 and warehouseId = ?3",
            storeId, productId, warehouseId).firstResult();
    if (assignment != null) {
      assignment.delete();
    }
  }

  @SuppressWarnings("unchecked")
  public List<FulfilmentAssignment> listAll() {
    return FulfilmentAssignment.listAll();
  }
}
