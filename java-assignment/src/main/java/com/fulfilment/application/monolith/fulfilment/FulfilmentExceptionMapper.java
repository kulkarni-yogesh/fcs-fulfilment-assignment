package com.fulfilment.application.monolith.fulfilment;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class FulfilmentExceptionMapper implements ExceptionMapper<FulfilmentValidationException> {

  @Override
  public Response toResponse(FulfilmentValidationException exception) {
    return Response.status(Response.Status.BAD_REQUEST)
        .entity(new ErrorBody(exception.getMessage()))
        .build();
  }

  public static class ErrorBody {
    public String error;

    public ErrorBody(String error) {
      this.error = error;
    }
  }
}
