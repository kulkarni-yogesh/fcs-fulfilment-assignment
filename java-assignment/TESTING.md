# Unit Testing and Code Coverage

## Overview

This document describes the unit and integration testing approach, test cases (positive, negative, error), and code coverage setup using JaCoCo with a target of **80% or above**.

## Test Structure

- **Unit tests**: JUnit 5 + Mockito for domain use cases and gateways without starting the full application.
- **Integration tests**: `@QuarkusTest` for REST endpoints and services that require persistence.

## Running Tests

```bash
./mvnw test
```

## Code Coverage (JaCoCo)

- **Tool**: JaCoCo Maven plugin
- **Target**: 80% line coverage (enforced in `verify` phase)
- **Reports**: Generated in `target/site/jacoco/index.html` after `mvn test`

```bash
./mvnw test
# Open target/site/jacoco/index.html for report

./mvnw verify
# Fails if line coverage is below 80%
```

## Test Cases by Component

### 1. Location (LocationGatewayTest)

| Scenario | Type | Description |
|---------|------|-------------|
| Resolve existing location (e.g. ZWOLLE-001) | Positive | Returns correct Location with identification, maxNumberOfWarehouses, maxCapacity |
| Resolve another valid location (AMSTERDAM-001) | Positive | Returns correct Location |
| Resolve non-existent identifier | Negative | Returns null |
| Resolve null identifier | Error | Returns null (guarded) |
| Resolve empty string | Negative | Returns null |

### 2. Warehouse – Create (CreateWarehouseUseCaseTest)

| Scenario | Type | Description |
|---------|------|-------------|
| Valid warehouse at valid location | Positive | create() is called on store |
| Business unit code already exists | Negative | WarehouseValidationException, message contains "already exists" |
| Invalid or unknown location | Negative | WarehouseValidationException, "Invalid or unknown location" |
| Max warehouses at location reached | Negative | WarehouseValidationException, "Maximum number of warehouses" |
| Total capacity would exceed location max | Negative | WarehouseValidationException, "would exceed maximum" |
| Stock exceeds capacity | Negative | WarehouseValidationException, "Stock cannot exceed" |
| Blank business unit code | Error | WarehouseValidationException, "Business unit code is required" |

### 3. Warehouse – Replace (ReplaceWarehouseUseCaseTest)

| Scenario | Type | Description |
|---------|------|-------------|
| Valid replace (same BU code, valid location, capacity ≥ stock, stock match) | Positive | update() called on store |
| Warehouse not found for business unit code | Negative | WarehouseNotFoundException |
| Invalid location for new warehouse | Negative | WarehouseValidationException |
| New capacity &lt; existing stock | Negative | WarehouseValidationException |
| New stock ≠ existing stock | Negative | WarehouseValidationException |

### 4. Warehouse – Archive (ArchiveWarehouseUseCaseTest)

| Scenario | Type | Description |
|---------|------|-------------|
| Archive by id (found) | Positive | update() called with archivedAt set |
| Archive by business unit code (found) | Positive | update() called |
| Warehouse not found by id | Negative | WarehouseNotFoundException |
| Null warehouse | Error | WarehouseNotFoundException |
| Warehouse with no id and no business unit code | Error | WarehouseNotFoundException |

### 5. Warehouse REST (WarehouseEndpointIT)

| Scenario | Type | Description |
|---------|------|-------------|
| List all warehouses | Positive | 200, body contains seed BU codes |
| Get warehouse by id | Positive | 200, body contains BU code and location |
| Get warehouse by id not found | Negative | 404, body contains "error" |
| Create warehouse (valid) | Positive | 200, body contains new BU code and location |
| Create warehouse invalid location | Negative | 400, body contains "error" |
| Archive warehouse by id | Positive | 204 |

### 6. Fulfilment – BONUS (FulfilmentServiceTest)

| Scenario | Type | Description |
|---------|------|-------------|
| Assign store–product–warehouse (valid) | Positive | Assignment persisted, id set |
| Assign same combination again | Negative | FulfilmentValidationException, "already exists" |
| Assign with null storeId | Error | FulfilmentValidationException, "required" |
| Unassign then assign again | Positive | Unassign removes; assign succeeds again |

## Best Practices Applied

- **Naming**: `whenCondition_shouldExpectedResult` for clarity.
- **Arrange–Act–Assert**: Clear sections in each test.
- **Isolation**: Use mocks for use-case tests; `@QuarkusTest` uses the test datasource and schema.
- **Coverage**: Unit tests for business rules; integration tests for HTTP and persistence.
- **No silent catches**: Validation and not-found cases throw and are asserted.

## Exclusions (if any)

- Generated OpenAPI types and JAX-RS interfaces are excluded from coverage if needed via JaCoCo configuration.
- Exception mapper classes are covered indirectly via integration tests that trigger 400/404.
