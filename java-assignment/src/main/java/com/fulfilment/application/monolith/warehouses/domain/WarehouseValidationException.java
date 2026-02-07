package com.fulfilment.application.monolith.warehouses.domain;

/**
 * Thrown when warehouse business validations fail (e.g. duplicate business unit code,
 * invalid location, capacity exceeded). Maps to HTTP 400 Bad Request.
 */
public class WarehouseValidationException extends RuntimeException {

  public WarehouseValidationException(String message) {
    super(message);
  }

  public WarehouseValidationException(String message, Throwable cause) {
    super(message, cause);
  }
}
