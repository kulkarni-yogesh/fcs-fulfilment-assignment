package com.fulfilment.application.monolith.fulfilment;

import com.fulfilment.application.monolith.fulfilment.domain.ports.FulfilmentAssignmentRepository;
import com.fulfilment.application.monolith.fulfilment.domain.ports.FulfilmentAssignmentRepository.AssignmentRecord;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;

/**
 * Application service for Product-Warehouse-Store fulfilment (hexagonal).
 * Delegates persistence to FulfilmentAssignmentRepository; no DB queries here.
 */
@ApplicationScoped
public class FulfilmentService {

  private static final int MAX_WAREHOUSES_PER_PRODUCT_PER_STORE = 2;
  private static final int MAX_WAREHOUSES_PER_STORE = 3;
  private static final int MAX_PRODUCTS_PER_WAREHOUSE = 5;

  @Inject FulfilmentAssignmentRepository repository;

  @Transactional
  public AssignmentRecord assign(Long storeId, Long productId, Long warehouseId) {
    if (storeId == null || productId == null || warehouseId == null) {
      throw new FulfilmentValidationException("storeId, productId and warehouseId are required");
    }

    if (repository.existsByStoreProductWarehouse(storeId, productId, warehouseId)) {
      throw new FulfilmentValidationException(
          "Assignment already exists for store=" + storeId + ", product=" + productId + ", warehouse=" + warehouseId);
    }

    if (repository.countByStoreAndProduct(storeId, productId) >= MAX_WAREHOUSES_PER_PRODUCT_PER_STORE) {
      throw new FulfilmentValidationException(
          "Product can be fulfilled by at most " + MAX_WAREHOUSES_PER_PRODUCT_PER_STORE
              + " warehouses per store");
    }

    if (!repository.existsByStoreAndWarehouse(storeId, warehouseId)
        && repository.countDistinctWarehousesByStore(storeId) >= MAX_WAREHOUSES_PER_STORE) {
      throw new FulfilmentValidationException(
          "Store can be fulfilled by at most " + MAX_WAREHOUSES_PER_STORE + " warehouses");
    }

    if (!repository.existsByWarehouseAndProduct(warehouseId, productId)
        && repository.countDistinctProductsByWarehouse(warehouseId) >= MAX_PRODUCTS_PER_WAREHOUSE) {
      throw new FulfilmentValidationException(
          "Warehouse can store at most " + MAX_PRODUCTS_PER_WAREHOUSE + " product types");
    }

    return repository.save(storeId, productId, warehouseId);
  }

  @Transactional
  public void unassign(Long storeId, Long productId, Long warehouseId) {
    repository.deleteByStoreProductWarehouse(storeId, productId, warehouseId);
  }

  public List<AssignmentRecord> listAll() {
    return repository.findAll();
  }
}
