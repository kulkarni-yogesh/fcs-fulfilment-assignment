package com.fulfilment.application.monolith.fulfilment;

/** Thrown when fulfilment assignment constraints are violated. */
public class FulfilmentValidationException extends RuntimeException {

  public FulfilmentValidationException(String message) {
    super(message);
  }
}
