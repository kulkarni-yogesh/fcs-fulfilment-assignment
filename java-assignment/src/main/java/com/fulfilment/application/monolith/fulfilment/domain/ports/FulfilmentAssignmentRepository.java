package com.fulfilment.application.monolith.fulfilment.domain.ports;

import java.util.List;

/** Port for fulfilment assignment persistence (hexagonal - repository owns DB access). */
public interface FulfilmentAssignmentRepository {

  boolean existsByStoreProductWarehouse(Long storeId, Long productId, Long warehouseId);

  long countByStoreAndProduct(Long storeId, Long productId);

  boolean existsByStoreAndWarehouse(Long storeId, Long warehouseId);

  long countDistinctWarehousesByStore(Long storeId);

  boolean existsByWarehouseAndProduct(Long warehouseId, Long productId);

  long countDistinctProductsByWarehouse(Long warehouseId);

  AssignmentRecord save(Long storeId, Long productId, Long warehouseId);

  void deleteByStoreProductWarehouse(Long storeId, Long productId, Long warehouseId);

  List<AssignmentRecord> findAll();

  record AssignmentRecord(Long id, Long storeId, Long productId, Long warehouseId) {}
}
