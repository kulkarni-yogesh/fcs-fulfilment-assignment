package com.fulfilment.application.monolith.fulfilment;

import com.fulfilment.application.monolith.fulfilment.domain.ports.FulfilmentAssignmentRepository.AssignmentRecord;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

/**
 * REST API for associating Warehouses as fulfilment units for Products at Stores.
 * Constraints: max 2 warehouses per product per store; max 3 warehouses per store;
 * max 5 product types per warehouse.
 */
@Path("fulfilment")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class FulfilmentResource {

  @Inject FulfilmentService fulfilmentService;

  @POST
  @Path("assign")
  public Response assign(
      @QueryParam("storeId") Long storeId,
      @QueryParam("productId") Long productId,
      @QueryParam("warehouseId") Long warehouseId) {
    AssignmentRecord record = fulfilmentService.assign(storeId, productId, warehouseId);
    return Response.status(Response.Status.CREATED).entity(toDto(record)).build();
  }

  @DELETE
  @Path("assign")
  public Response unassign(
      @QueryParam("storeId") Long storeId,
      @QueryParam("productId") Long productId,
      @QueryParam("warehouseId") Long warehouseId) {
    fulfilmentService.unassign(storeId, productId, warehouseId);
    return Response.noContent().build();
  }

  @GET
  public List<FulfilmentAssignmentDto> list() {
    return fulfilmentService.listAll().stream().map(FulfilmentResource::toDto).toList();
  }

  private static FulfilmentAssignmentDto toDto(AssignmentRecord r) {
    FulfilmentAssignmentDto dto = new FulfilmentAssignmentDto();
    dto.id = r.id();
    dto.storeId = r.storeId();
    dto.productId = r.productId();
    dto.warehouseId = r.warehouseId();
    return dto;
  }

  public static class FulfilmentAssignmentDto {
    public Long id;
    public Long storeId;
    public Long productId;
    public Long warehouseId;
  }
}
