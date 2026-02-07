package com.fulfilment.application.monolith.warehouses.domain;

/**
 * Thrown when a warehouse is not found by id or business unit code. Maps to HTTP 404.
 */
public class WarehouseNotFoundException extends RuntimeException {

  public WarehouseNotFoundException(String message) {
    super(message);
  }
}
