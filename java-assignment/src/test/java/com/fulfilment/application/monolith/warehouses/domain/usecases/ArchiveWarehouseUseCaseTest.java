package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fulfilment.application.monolith.warehouses.domain.WarehouseNotFoundException;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ArchiveWarehouseUseCaseTest {

  @Mock private WarehouseStore warehouseStore;

  private ArchiveWarehouseUseCase useCase;

  @BeforeEach
  void setUp() {
    useCase = new ArchiveWarehouseUseCase(warehouseStore);
  }

  @Test
  void whenWarehouseFoundById_shouldArchive() {
    Warehouse warehouse = new Warehouse();
    warehouse.id = 1L;
    warehouse.businessUnitCode = "MWH.001";

    when(warehouseStore.getById(1L)).thenReturn(warehouse);

    useCase.archive(warehouse);

    verify(warehouseStore).remove(any(Warehouse.class));
  }

  @Test
  void whenWarehouseFoundByBusinessUnitCode_shouldArchive() {
    Warehouse warehouse = new Warehouse();
    warehouse.businessUnitCode = "MWH.001";

    Warehouse existing = new Warehouse();
    existing.id = 1L;
    existing.businessUnitCode = "MWH.001";
    when(warehouseStore.findActiveByBusinessUnitCode("MWH.001")).thenReturn(existing);

    useCase.archive(warehouse);

    verify(warehouseStore).remove(any(Warehouse.class));
  }

  @Test
  void whenWarehouseNotFound_shouldThrow() {
    Warehouse warehouse = new Warehouse();
    warehouse.id = 999L;

    when(warehouseStore.getById(999L)).thenReturn(null);

    WarehouseNotFoundException ex =
        assertThrows(WarehouseNotFoundException.class, () -> useCase.archive(warehouse));
    assertEquals("Warehouse not found for id: 999", ex.getMessage());
  }

  @Test
  void whenWarehouseNull_shouldThrow() {
    assertThrows(WarehouseNotFoundException.class, () -> useCase.archive(null));
  }

  @Test
  void whenWarehouseHasNoIdentifier_shouldThrow() {
    Warehouse warehouse = new Warehouse();

    WarehouseNotFoundException ex =
        assertThrows(WarehouseNotFoundException.class, () -> useCase.archive(warehouse));
    assertEquals("Warehouse identifier is required", ex.getMessage());
  }
}
