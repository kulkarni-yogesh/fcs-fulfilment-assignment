package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import com.fulfilment.application.monolith.warehouses.adapters.database.WarehouseRepository;
import com.fulfilment.application.monolith.warehouses.domain.ports.ArchiveWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.CreateWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.ReplaceWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import com.warehouse.api.WarehouseResource;
import com.warehouse.api.beans.Warehouse;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@RequestScoped
public class WarehouseResourceImpl implements WarehouseResource {

  @Inject private WarehouseRepository warehouseRepository;
  @Inject private CreateWarehouseOperation createWarehouseUseCase;
  @Inject private ReplaceWarehouseOperation replaceWarehouseUseCase;
  @Inject private ArchiveWarehouseOperation archiveWarehouseUseCase;
  @Inject private WarehouseStore warehouseStore;

  @Override
  public List<Warehouse> listAllWarehousesUnits() {
    return warehouseRepository.getAll().stream().map(this::toWarehouseResponse).toList();
  }

  @Override
  public Warehouse createANewWarehouseUnit(@NotNull Warehouse data) {
    com.fulfilment.application.monolith.warehouses.domain.models.Warehouse domain =
        toDomainWarehouse(data);
    createWarehouseUseCase.create(domain);
    return toWarehouseResponse(domain);
  }

  @Override
  public Warehouse getAWarehouseUnitByID(String id) {
    Long idLong = parseId(id);
    com.fulfilment.application.monolith.warehouses.domain.models.Warehouse domain =
        warehouseStore.getById(idLong);
    if (domain == null) {
      throw new com.fulfilment.application.monolith.warehouses.domain.WarehouseNotFoundException(
          "Warehouse not found for id: " + id);
    }
    return toWarehouseResponse(domain);
  }

  @Override
  public void archiveAWarehouseUnitByID(String id) {
    Long idLong = parseId(id);
    com.fulfilment.application.monolith.warehouses.domain.models.Warehouse domain =
        warehouseStore.getById(idLong);
    if (domain == null) {
      throw new com.fulfilment.application.monolith.warehouses.domain.WarehouseNotFoundException(
          "Warehouse not found for id: " + id);
    }
    archiveWarehouseUseCase.archive(domain);
  }

  @Override
  public Warehouse replaceTheCurrentActiveWarehouse(
      String businessUnitCode, @NotNull Warehouse data) {
    com.fulfilment.application.monolith.warehouses.domain.models.Warehouse domain =
        toDomainWarehouse(data);
    domain.businessUnitCode = businessUnitCode;
    replaceWarehouseUseCase.replace(domain);
    com.fulfilment.application.monolith.warehouses.domain.models.Warehouse updated =
        warehouseStore.findActiveByBusinessUnitCode(businessUnitCode);
    return toWarehouseResponse(updated);
  }

  private static Long parseId(String id) {
    try {
      return Long.parseLong(id);
    } catch (NumberFormatException e) {
      throw new com.fulfilment.application.monolith.warehouses.domain.WarehouseNotFoundException(
          "Invalid warehouse id: " + id);
    }
  }

  private static com.fulfilment.application.monolith.warehouses.domain.models.Warehouse toDomainWarehouse(
      Warehouse data) {
    var domain = new com.fulfilment.application.monolith.warehouses.domain.models.Warehouse();
    domain.businessUnitCode = data.getBusinessUnitCode();
    domain.location = data.getLocation();
    domain.capacity = data.getCapacity();
    domain.stock = data.getStock();
    return domain;
  }

  private Warehouse toWarehouseResponse(
      com.fulfilment.application.monolith.warehouses.domain.models.Warehouse warehouse) {
    var response = new Warehouse();
    if (warehouse.id != null) {
      response.setId(String.valueOf(warehouse.id));
    }
    response.setBusinessUnitCode(warehouse.businessUnitCode);
    response.setLocation(warehouse.location);
    response.setCapacity(warehouse.capacity);
    response.setStock(warehouse.stock);

    return response;
  }
}
