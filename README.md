## About the assignment

You will find the tasks of this assignment on [CODE_ASSIGNMENT](java-assignment/CODE_ASSIGNMENT.md) file.

## Suggested GitHub repository name

When pushing this project to GitHub, you can use any of these names:

| Name | Use when |
|------|----------|
| **fulfilment-warehouse-api** | You want a clear, domain-focused name. |
| **warehouse-fulfilment-management** | You want to emphasise warehouse and fulfilment. |
| **fcs-fulfilment-assignment** | You want to keep the FCS / assignment context in the repo name. |

## CI pipeline and health checks (good-to-have)

- **CI**: GitHub Actions workflow in [.github/workflows/ci.yml](.github/workflows/ci.yml) runs on push/PR to `main` or `master`. It builds the Java app, runs tests (including coverage), and then starts the app with a PostgreSQL service container to verify the **health** endpoint (`/q/health`).
- **Health**: The Java app exposes `/q/health`, `/q/health/live`, and `/q/health/ready` (see [java-assignment/README.md](java-assignment/README.md)).

## About the code base

Some of this code here is based on https://github.com/quarkusio/quarkus-quickstarts


