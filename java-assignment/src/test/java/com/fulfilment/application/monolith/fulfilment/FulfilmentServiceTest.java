package com.fulfilment.application.monolith.fulfilment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fulfilment.application.monolith.fulfilment.domain.ports.FulfilmentAssignmentRepository.AssignmentRecord;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

@QuarkusTest
class FulfilmentServiceTest {

  @Inject FulfilmentService fulfilmentService;

  @Test
  void whenAssignValid_shouldPersist() {
    AssignmentRecord a = fulfilmentService.assign(1L, 1L, 1L);
    assertNotNull(a.id());
    assertEquals(1L, a.storeId());
    assertEquals(1L, a.productId());
    assertEquals(1L, a.warehouseId());
  }

  @Test
  void whenAssignSameAgain_shouldThrow() {
    fulfilmentService.assign(2L, 2L, 2L);
    FulfilmentValidationException ex =
        assertThrows(FulfilmentValidationException.class, () -> fulfilmentService.assign(2L, 2L, 2L));
    assertEquals(
        "Assignment already exists for store=2, product=2, warehouse=2",
        ex.getMessage());
  }

  @Test
  void whenMissingParameter_shouldThrow() {
    FulfilmentValidationException ex =
        assertThrows(
            FulfilmentValidationException.class,
            () -> fulfilmentService.assign(null, 1L, 1L));
    assertEquals("storeId, productId and warehouseId are required", ex.getMessage());
  }

  @Test
  void whenUnassign_shouldRemove() {
    fulfilmentService.assign(3L, 3L, 3L);
    fulfilmentService.unassign(3L, 3L, 3L);
    // list should not contain (3,3,3) or we can assign again
    AssignmentRecord again = fulfilmentService.assign(3L, 3L, 3L);
    assertNotNull(again.id());
  }
}
