package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fulfilment.application.monolith.warehouses.domain.WarehouseValidationException;
import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CreateWarehouseUseCaseTest {

  @Mock private WarehouseStore warehouseStore;
  @Mock private LocationResolver locationResolver;

  private CreateWarehouseUseCase useCase;

  private static final Location ZWOLLE_001 = new Location("ZWOLLE-001", 1, 40);

  @BeforeEach
  void setUp() {
    useCase = new CreateWarehouseUseCase(warehouseStore, locationResolver);
  }

  @Test
  void whenValidWarehouse_shouldCreate() {
    Warehouse warehouse = new Warehouse();
    warehouse.businessUnitCode = "MWH.NEW";
    warehouse.location = "ZWOLLE-001";
    warehouse.capacity = 30;
    warehouse.stock = 10;

    when(locationResolver.resolveByIdentifier("ZWOLLE-001")).thenReturn(ZWOLLE_001);
    when(warehouseStore.findActiveByBusinessUnitCode("MWH.NEW")).thenReturn(null);
    when(warehouseStore.getActiveByLocation("ZWOLLE-001")).thenReturn(Collections.emptyList());

    useCase.create(warehouse);

    verify(warehouseStore).create(any(Warehouse.class));
    assertEquals("MWH.NEW", warehouse.businessUnitCode);
  }

  @Test
  void whenBusinessUnitCodeAlreadyExists_shouldThrow() {
    Warehouse warehouse = new Warehouse();
    warehouse.businessUnitCode = "MWH.001";
    warehouse.location = "ZWOLLE-001";
    warehouse.capacity = 30;
    warehouse.stock = 10;

    when(warehouseStore.findActiveByBusinessUnitCode("MWH.001")).thenReturn(new Warehouse());

    WarehouseValidationException ex =
        assertThrows(WarehouseValidationException.class, () -> useCase.create(warehouse));
    assertEquals("Business unit code already exists: MWH.001", ex.getMessage());
    verify(warehouseStore, never()).create(any());
  }

  @Test
  void whenInvalidLocation_shouldThrow() {
    Warehouse warehouse = new Warehouse();
    warehouse.businessUnitCode = "MWH.NEW";
    warehouse.location = "INVALID";
    warehouse.capacity = 30;
    warehouse.stock = 10;

    when(warehouseStore.findActiveByBusinessUnitCode("MWH.NEW")).thenReturn(null);
    when(locationResolver.resolveByIdentifier("INVALID")).thenReturn(null);

    WarehouseValidationException ex =
        assertThrows(WarehouseValidationException.class, () -> useCase.create(warehouse));
    assertEquals("Invalid or unknown location: INVALID", ex.getMessage());
    verify(warehouseStore, never()).create(any());
  }

  @Test
  void whenMaxWarehousesAtLocationReached_shouldThrow() {
    Warehouse warehouse = new Warehouse();
    warehouse.businessUnitCode = "MWH.NEW";
    warehouse.location = "ZWOLLE-001";
    warehouse.capacity = 30;
    warehouse.stock = 10;

    when(warehouseStore.findActiveByBusinessUnitCode("MWH.NEW")).thenReturn(null);
    when(locationResolver.resolveByIdentifier("ZWOLLE-001")).thenReturn(ZWOLLE_001);
    Warehouse existing = new Warehouse();
    existing.location = "ZWOLLE-001";
    existing.archivedAt = null;
    when(warehouseStore.getActiveByLocation("ZWOLLE-001")).thenReturn(List.of(existing));

    WarehouseValidationException ex =
        assertThrows(WarehouseValidationException.class, () -> useCase.create(warehouse));
    assertEquals(
        "Maximum number of warehouses at location ZWOLLE-001 already reached", ex.getMessage());
    verify(warehouseStore, never()).create(any());
  }

  @Test
  void whenCapacityExceedsLocationMax_shouldThrow() {
    Warehouse warehouse = new Warehouse();
    warehouse.businessUnitCode = "MWH.NEW";
    warehouse.location = "ZWOLLE-001";
    warehouse.capacity = 50;
    warehouse.stock = 10;

    when(warehouseStore.findActiveByBusinessUnitCode("MWH.NEW")).thenReturn(null);
    when(locationResolver.resolveByIdentifier("ZWOLLE-001")).thenReturn(ZWOLLE_001);
    when(warehouseStore.getActiveByLocation("ZWOLLE-001")).thenReturn(Collections.emptyList());

    WarehouseValidationException ex =
        assertThrows(WarehouseValidationException.class, () -> useCase.create(warehouse));
    assertEquals(
        "Total capacity at location ZWOLLE-001 would exceed maximum 40", ex.getMessage());
    verify(warehouseStore, never()).create(any());
  }

  @Test
  void whenStockExceedsCapacity_shouldThrow() {
    Warehouse warehouse = new Warehouse();
    warehouse.businessUnitCode = "MWH.NEW";
    warehouse.location = "ZWOLLE-001";
    warehouse.capacity = 20;
    warehouse.stock = 25;

    when(warehouseStore.findActiveByBusinessUnitCode("MWH.NEW")).thenReturn(null);
    when(locationResolver.resolveByIdentifier("ZWOLLE-001")).thenReturn(ZWOLLE_001);
    when(warehouseStore.getActiveByLocation("ZWOLLE-001")).thenReturn(Collections.emptyList());

    WarehouseValidationException ex =
        assertThrows(WarehouseValidationException.class, () -> useCase.create(warehouse));
    assertEquals("Stock cannot exceed warehouse capacity", ex.getMessage());
    verify(warehouseStore, never()).create(any());
  }

  @Test
  void whenBusinessUnitCodeBlank_shouldThrow() {
    Warehouse warehouse = new Warehouse();
    warehouse.businessUnitCode = "  ";
    warehouse.location = "ZWOLLE-001";
    warehouse.capacity = 30;
    warehouse.stock = 10;

    when(warehouseStore.findActiveByBusinessUnitCode("  ")).thenReturn(null);
    when(locationResolver.resolveByIdentifier("ZWOLLE-001")).thenReturn(ZWOLLE_001);
    when(warehouseStore.getActiveByLocation("ZWOLLE-001")).thenReturn(Collections.emptyList());

    WarehouseValidationException ex =
        assertThrows(WarehouseValidationException.class, () -> useCase.create(warehouse));
    assertEquals("Business unit code is required", ex.getMessage());
    verify(warehouseStore, never()).create(any());
  }
}
