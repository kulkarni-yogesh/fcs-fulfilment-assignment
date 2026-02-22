# Questions

Here we have 3 questions related to the code base for you to answer. It is not about right or wrong, but more about what's the reasoning behind your decisions.

1. In this code base, we have some different implementation strategies when it comes to database access layer and manipulation. If you would maintain this code base, would you refactor any of those? Why?

**Answer:**
```txt
Yes. The codebase mixes approaches: Store and Product use PanacheEntity with static methods (e.g. Store.listAll(), Store.findById()); Warehouse uses a Repository (WarehouseRepository implementing WarehouseStore port); FulfilmentService uses Panache static calls directly (FulfilmentAssignment.find(), .count()). I would refactor toward a consistent repository pattern: introduce repository interfaces (ports) for Store, Product, and Fulfilment, with implementations that wrap the Panache entities. This improves testability (mock repositories in use cases), keeps persistence concerns in one layer, and aligns with DDD/hexagonal architecture.
```
----
2. When it comes to API spec and endpoints handlers, we have an Open API yaml file for the `Warehouse` API from which we generate code, but for the other endpoints - `Product` and `Store` - we just coded directly everything. What would be your thoughts about what are the pros and cons of each approach and what would be your choice?

**Answer:**
```txt
OpenAPI-first: Pros – contract clarity, client SDK generation, documentation, type safety. Cons – extra build step, generated code to maintain, less flexibility for quick iteration. Code-first: Pros – fast to implement, full control. Cons – no single source of truth, manual sync of docs. I would standardise on OpenAPI-first for consistency: define specs for Product and Store, generate interfaces, and implement them. This keeps the API contract explicit and enables better tooling and client generation.
```
----
3. Given the need to balance thorough testing with time and resource constraints, how would you prioritize and implement tests for this project? Which types of tests would you focus on, and how would you ensure test coverage remains effective over time?

**Answer:**
```txt
Priority: (1) Unit tests for use cases and domain logic with mocked ports – fast, high value for business rules; (2) Integration tests for critical REST flows (create, replace, archive) with real DB; (3) Repository tests if logic is non-trivial. I would avoid over-testing generated code and trivial getters. Use JaCoCo with sensible exclusions; set a coverage floor (e.g. 80%) for domain/use-case packages. Add tests for new features by default; run coverage in CI and review gaps in PRs.
```