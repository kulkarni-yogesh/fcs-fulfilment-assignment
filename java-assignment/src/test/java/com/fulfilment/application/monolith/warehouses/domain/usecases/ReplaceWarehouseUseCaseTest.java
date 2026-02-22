package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fulfilment.application.monolith.warehouses.domain.WarehouseNotFoundException;
import com.fulfilment.application.monolith.warehouses.domain.WarehouseValidationException;
import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReplaceWarehouseUseCaseTest {

  @Mock private WarehouseStore warehouseStore;
  @Mock private LocationResolver locationResolver;

  private ReplaceWarehouseUseCase useCase;

  private static final Location AMSTERDAM = new Location("AMSTERDAM-001", 5, 100);

  @BeforeEach
  void setUp() {
    useCase = new ReplaceWarehouseUseCase(warehouseStore, locationResolver);
  }

  @Test
  void whenValidReplace_shouldUpdate() {
    Warehouse existing = new Warehouse();
    existing.id = 1L;
    existing.businessUnitCode = "MWH.001";
    existing.location = "ZWOLLE-001";
    existing.capacity = 100;
    existing.stock = 50;

    Warehouse newWarehouse = new Warehouse();
    newWarehouse.businessUnitCode = "MWH.001";
    newWarehouse.location = "AMSTERDAM-001";
    newWarehouse.capacity = 80;
    newWarehouse.stock = 50;

    when(warehouseStore.findActiveByBusinessUnitCode("MWH.001")).thenReturn(existing);
    when(locationResolver.resolveByIdentifier("AMSTERDAM-001")).thenReturn(AMSTERDAM);
    when(warehouseStore.getActiveByLocation("AMSTERDAM-001")).thenReturn(java.util.Collections.emptyList());

    useCase.replace(newWarehouse);

    verify(warehouseStore).remove(any(Warehouse.class));
    verify(warehouseStore).create(any(Warehouse.class));
  }

  @Test
  void whenWarehouseNotFound_shouldThrow() {
    Warehouse newWarehouse = new Warehouse();
    newWarehouse.businessUnitCode = "MWH.MISSING";
    newWarehouse.location = "AMSTERDAM-001";
    newWarehouse.capacity = 80;
    newWarehouse.stock = 50;

    when(warehouseStore.findActiveByBusinessUnitCode("MWH.MISSING")).thenReturn(null);

    WarehouseNotFoundException ex =
        assertThrows(WarehouseNotFoundException.class, () -> useCase.replace(newWarehouse));
    assertEquals("Warehouse not found for business unit code: MWH.MISSING", ex.getMessage());
  }

  @Test
  void whenInvalidLocation_shouldThrow() {
    Warehouse existing = new Warehouse();
    existing.id = 1L;
    existing.businessUnitCode = "MWH.001";
    existing.stock = 50;

    Warehouse newWarehouse = new Warehouse();
    newWarehouse.businessUnitCode = "MWH.001";
    newWarehouse.location = "INVALID";
    newWarehouse.capacity = 80;
    newWarehouse.stock = 50;

    when(warehouseStore.findActiveByBusinessUnitCode("MWH.001")).thenReturn(existing);
    when(locationResolver.resolveByIdentifier("INVALID")).thenReturn(null);

    WarehouseValidationException ex =
        assertThrows(WarehouseValidationException.class, () -> useCase.replace(newWarehouse));
    assertEquals("Invalid or unknown location: INVALID", ex.getMessage());
  }

  @Test
  void whenNewCapacityLessThanExistingStock_shouldThrow() {
    Warehouse existing = new Warehouse();
    existing.id = 1L;
    existing.businessUnitCode = "MWH.001";
    existing.stock = 50;

    Warehouse newWarehouse = new Warehouse();
    newWarehouse.businessUnitCode = "MWH.001";
    newWarehouse.location = "AMSTERDAM-001";
    newWarehouse.capacity = 40;
    newWarehouse.stock = 50;

    when(warehouseStore.findActiveByBusinessUnitCode("MWH.001")).thenReturn(existing);
    when(locationResolver.resolveByIdentifier("AMSTERDAM-001")).thenReturn(AMSTERDAM);
    when(warehouseStore.getActiveByLocation("AMSTERDAM-001")).thenReturn(java.util.Collections.emptyList());

    WarehouseValidationException ex =
        assertThrows(WarehouseValidationException.class, () -> useCase.replace(newWarehouse));
    assertEquals(
        "New warehouse capacity must accommodate existing stock: 50", ex.getMessage());
  }

  @Test
  void whenStockMismatch_shouldThrow() {
    Warehouse existing = new Warehouse();
    existing.id = 1L;
    existing.businessUnitCode = "MWH.001";
    existing.stock = 50;

    Warehouse newWarehouse = new Warehouse();
    newWarehouse.businessUnitCode = "MWH.001";
    newWarehouse.location = "AMSTERDAM-001";
    newWarehouse.capacity = 80;
    newWarehouse.stock = 30;

    when(warehouseStore.findActiveByBusinessUnitCode("MWH.001")).thenReturn(existing);
    when(locationResolver.resolveByIdentifier("AMSTERDAM-001")).thenReturn(AMSTERDAM);
    when(warehouseStore.getActiveByLocation("AMSTERDAM-001")).thenReturn(java.util.Collections.emptyList());

    WarehouseValidationException ex =
        assertThrows(WarehouseValidationException.class, () -> useCase.replace(newWarehouse));
    assertEquals(
        "Stock of the new warehouse must match the previous warehouse stock: 50", ex.getMessage());
  }
}
