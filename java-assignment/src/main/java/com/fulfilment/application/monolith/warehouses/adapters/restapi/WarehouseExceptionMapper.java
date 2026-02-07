package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import com.fulfilment.application.monolith.warehouses.domain.WarehouseNotFoundException;
import com.fulfilment.application.monolith.warehouses.domain.WarehouseValidationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;

/** Maps warehouse validation and not-found exceptions to HTTP 400 and 404. */
public final class WarehouseExceptionMapper {

  private WarehouseExceptionMapper() {}

  @Provider
  public static class ValidationMapper implements ExceptionMapper<WarehouseValidationException> {
    private static final Logger LOGGER = Logger.getLogger(ValidationMapper.class);

    @Override
    public Response toResponse(WarehouseValidationException exception) {
      LOGGER.debugf(exception, "Warehouse validation failed: %s", exception.getMessage());
      return Response.status(Response.Status.BAD_REQUEST)
          .entity(new ErrorBody(exception.getMessage()))
          .build();
    }
  }

  @Provider
  public static class NotFoundMapper implements ExceptionMapper<WarehouseNotFoundException> {
    private static final Logger LOGGER = Logger.getLogger(NotFoundMapper.class);

    @Override
    public Response toResponse(WarehouseNotFoundException exception) {
      LOGGER.debugf(exception, "Warehouse not found: %s", exception.getMessage());
      return Response.status(Response.Status.NOT_FOUND)
          .entity(new ErrorBody(exception.getMessage()))
          .build();
    }
  }

  public static class ErrorBody {
    public String error;

    public ErrorBody(String error) {
      this.error = error;
    }
  }
}
