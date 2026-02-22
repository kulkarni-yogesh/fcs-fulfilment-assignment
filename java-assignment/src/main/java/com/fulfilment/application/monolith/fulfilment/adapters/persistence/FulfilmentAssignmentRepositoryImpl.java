package com.fulfilment.application.monolith.fulfilment.adapters.persistence;

import com.fulfilment.application.monolith.fulfilment.FulfilmentAssignment;
import com.fulfilment.application.monolith.fulfilment.domain.ports.FulfilmentAssignmentRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

/** Adapter: persistence layer for fulfilment assignments. Owns all DB queries. */
@ApplicationScoped
public class FulfilmentAssignmentRepositoryImpl implements FulfilmentAssignmentRepository {

  @Override
  public boolean existsByStoreProductWarehouse(Long storeId, Long productId, Long warehouseId) {
    return FulfilmentAssignment.find("storeId = ?1 and productId = ?2 and warehouseId = ?3",
            storeId, productId, warehouseId)
        .firstResult() != null;
  }

  @Override
  public long countByStoreAndProduct(Long storeId, Long productId) {
    return FulfilmentAssignment.count("storeId = ?1 and productId = ?2", storeId, productId);
  }

  @Override
  public boolean existsByStoreAndWarehouse(Long storeId, Long warehouseId) {
    return FulfilmentAssignment.find("storeId = ?1 and warehouseId = ?2", storeId, warehouseId)
        .firstResult() != null;
  }

  @Override
  public long countDistinctWarehousesByStore(Long storeId) {
    return FulfilmentAssignment.find("storeId", storeId).list().stream()
        .map(FulfilmentAssignment.class::cast)
        .map(a -> a.warehouseId)
        .distinct()
        .count();
  }

  @Override
  public boolean existsByWarehouseAndProduct(Long warehouseId, Long productId) {
    return FulfilmentAssignment.find("warehouseId = ?1 and productId = ?2", warehouseId, productId)
        .firstResult() != null;
  }

  @Override
  public long countDistinctProductsByWarehouse(Long warehouseId) {
    return FulfilmentAssignment.find("warehouseId", warehouseId).list().stream()
        .map(FulfilmentAssignment.class::cast)
        .map(a -> a.productId)
        .distinct()
        .count();
  }

  @Override
  public AssignmentRecord save(Long storeId, Long productId, Long warehouseId) {
    FulfilmentAssignment a = new FulfilmentAssignment(storeId, productId, warehouseId);
    a.persist();
    return new AssignmentRecord(a.id, a.storeId, a.productId, a.warehouseId);
  }

  @Override
  public void deleteByStoreProductWarehouse(Long storeId, Long productId, Long warehouseId) {
    FulfilmentAssignment a = FulfilmentAssignment.find(
            "storeId = ?1 and productId = ?2 and warehouseId = ?3",
            storeId, productId, warehouseId)
        .firstResult();
    if (a != null) {
      a.delete();
    }
  }

  @Override
  public List<AssignmentRecord> findAll() {
    return FulfilmentAssignment.listAll().stream()
        .map(FulfilmentAssignment.class::cast)
        .map(a -> new AssignmentRecord(a.id, a.storeId, a.productId, a.warehouseId))
        .toList();
  }
}
