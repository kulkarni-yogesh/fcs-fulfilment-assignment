# Case Study: Challenges and Solutions

## 1. Location Resolution (Task 1)

**Challenge**: Implement `resolveByIdentifier` so the rest of the system can validate warehouse locations.

**Strategy**: Use the existing in-memory list of locations and return a match by identifier. Return `null` for unknown or null input so callers can treat “no location” as invalid.

**Solution**: Stream over the static list, filter by `identification`, and use `findFirst().orElse(null)`. Handle `null` and blank identifiers by returning `null` without throwing.

---

## 2. Store–Legacy Sync After Commit (Task 2)

**Challenge**: Ensure the legacy system is called only **after** the store change is committed to the database, so the legacy system never receives data that was later rolled back.

**Strategy**: Decouple the legacy call from the transactional resource by using CDI events and a transactional observer.

**Solution**:
- Introduced `StoreChangedEvent` (store + operation: CREATE/UPDATE/DELETE).
- `StoreResource` fires the event after persisting/updating/deleting (for DELETE, the event is fired before `entity.delete()` so the observer still has the store data).
- `StoreLegacySyncObserver` observes with `@Observes(during = TransactionPhase.AFTER_SUCCESS)` and then calls `LegacyStoreManagerGateway`. So the legacy system is only notified after a successful commit.

**Challenges**:
- For DELETE, the entity is removed in the same transaction; the observer needs the store payload. We fire the event with the current entity **before** calling `entity.delete()` so the observer receives a copy of the data.

---

## 3. Warehouse Creation, Replacement, and Archive (Task 3)

**Challenges**:
- Enforce business rules (BU code uniqueness, location validity, max warehouses per location, capacity and stock limits).
- Support replace (same BU code, new location/capacity/stock) and archive (soft delete).
- Map domain exceptions to HTTP 400/404 from the REST layer.

**Strategies and solutions**:

| Requirement | Approach |
|-------------|----------|
| **Business unit code uniqueness** | Before create, call `warehouseStore.findByBusinessUnitCode(...)`; if not null, throw `WarehouseValidationException`. |
| **Location validation** | Use `LocationResolver.resolveByIdentifier(location)`; if null, throw validation exception. |
| **Max warehouses per location** | From `getAll()`, filter by location and `archivedAt == null`; if count ≥ location’s `maxNumberOfWarehouses`, throw. |
| **Capacity vs location max** | Sum capacity of active warehouses at location + new capacity; if &gt; `location.maxCapacity`, throw. |
| **Stock vs capacity** | Require `stock <= capacity` for the new warehouse; otherwise throw. |
| **Replace: capacity and stock** | Load existing by BU code; require `newCapacity >= existingStock` and `newStock == existingStock`; then update the same row (same id) with new location/capacity/stock and clear `archivedAt`. |
| **Archive** | Load by id or BU code; set `archivedAt = now()` and call `warehouseStore.update(existing)`. |
| **REST errors** | `WarehouseExceptionMapper.ValidationMapper` → 400, `NotFoundMapper` → 404. |

**Repository**: Implemented `create` (persist `DbWarehouse`, set domain `id`), `update` (find by id or BU code, copy fields, persist), `remove` (find and delete), `findByBusinessUnitCode`, `getById(Long)`.

---

## 4. BONUS: Product–Warehouse–Store Fulfilment

**Challenge**: Model “warehouses as fulfilment units for products at stores” with:
- Max 2 warehouses per product per store.
- Max 3 warehouses per store.
- Max 5 product types per warehouse.

**Strategy**: Single association table and enforce limits in the service when adding an assignment.

**Solution**:
- Entity `FulfilmentAssignment` with `storeId`, `productId`, `warehouseId` and unique constraint on the triple.
- `FulfilmentService.assign(storeId, productId, warehouseId)`:
  - Reject if any id is null.
  - Reject if the triple already exists.
  - For “max 2 warehouses per product per store”: count assignments for (storeId, productId); if ≥ 2, throw.
  - For “max 3 warehouses per store”: count **distinct** warehouseIds for storeId; only throw if we’re adding a **new** warehouse for that store and the count is already ≥ 3 (so we check “warehouse already fulfils this store” first).
  - For “max 5 product types per warehouse”: count **distinct** productIds for warehouseId; only throw if we’re adding a **new** product for that warehouse and the count is already ≥ 5.
- REST: `POST /fulfilment/assign?storeId=&productId=&warehouseId=` (201), `DELETE /fulfilment/assign?...` (204), `GET /fulfilment` (list).

---

## 5. Code Quality and Consistency

- **Exception handling**: Domain exceptions (`WarehouseValidationException`, `WarehouseNotFoundException`, `FulfilmentValidationException`) with clear messages; mappers map them to 400/404.
- **Logging**: Debug logs in exception mappers and observer; error log for unexpected failures.
- **Coding standards**: Consistent naming, small methods, validation in use cases and service layer.
- **Testing**: Unit tests for rules and edge cases; integration tests for HTTP and DB; JaCoCo enforces ≥ 80% line coverage in `verify`.
