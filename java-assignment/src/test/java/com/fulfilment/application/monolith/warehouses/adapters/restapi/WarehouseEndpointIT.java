package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class WarehouseEndpointIT {

  @Test
  public void testSimpleListWarehouses() {

    final String path = "warehouse";

    // List all, should have all 3 products the database has initially:
    given()
        .when()
        .get(path)
        .then()
        .statusCode(200)
        .body(containsString("MWH.001"), containsString("MWH.012"), containsString("MWH.023"));
  }

  @Test
  public void testGetWarehouseById() {
    given()
        .when()
        .get("warehouse/1")
        .then()
        .statusCode(200)
        .body(containsString("MWH.001"), containsString("ZWOLLE-001"));
  }

  @Test
  public void testGetWarehouseByIdNotFound() {
    given()
        .when()
        .get("warehouse/99999")
        .then()
        .statusCode(404)
        .body(containsString("error"));
  }

  @Test
  public void testCreateWarehouse() {
    String body =
        "{\"businessUnitCode\":\"MWH.NEW\",\"location\":\"HELMOND-001\",\"capacity\":30,\"stock\":10}";
    given()
        .contentType("application/json")
        .body(body)
        .when()
        .post("warehouse")
        .then()
        .statusCode(200)
        .body(containsString("MWH.NEW"), containsString("HELMOND-001"));
  }

  @Test
  public void testCreateWarehouseInvalidLocation() {
    String body =
        "{\"businessUnitCode\":\"MWH.BAD\",\"location\":\"INVALID\",\"capacity\":30,\"stock\":10}";
    given()
        .contentType("application/json")
        .body(body)
        .when()
        .post("warehouse")
        .then()
        .statusCode(400)
        .body(containsString("error"));
  }

  @Test
  public void testArchiveWarehouse() {
    given().when().delete("warehouse/1").then().statusCode(204);
    given().when().get("warehouse/1").then().statusCode(200);
  }
}
