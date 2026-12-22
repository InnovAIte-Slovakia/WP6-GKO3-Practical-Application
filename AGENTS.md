<!-- Generated/modified by AI OpenCode, used model google/gemini-4-neon -->
# AGENTS.md

This file provides guidance to agents when working with code in this repository.

## Project Overview

GKOv3 is a Spring Boot 4.1.2 platform (Java 21) using Groovy 5.0.8, Gradle 9.6.0, and PostgreSQL. The project uses a multi-project monorepo structure with `gkov3/bl` (Core, `:bl-gko`) and `slav3/bl` (Portal, `:bl-sla`) as the two Spring Boot applications and `shared/gko-common` for shared models, workflows, and code tables.

## Build & Test Commands

- **Build both applications**: `./gradlew :bl-gko:bootJar :bl-sla:bootJar` (from repository root)
- **Run tests**: `./gradlew :bl-gko:test` / `./gradlew :bl-sla:test` (from repository root)
- **Single test**: `./gradlew :bl-gko:test --tests "com.gratex.bl.ai.TaskToClosedProjectTest"`

## Test Framework & Patterns

- Tests use JUnit 5 with `@CompileStatic` annotation for Groovy static compilation
- **Base test class**: `com.gratex.bl.common.BaseTest` extends `AbstractBaseTest`
- **Snapshot system**: Tests load initial state from SQL/JSON files in `resources/snapshot/` via `getSnapshotRoot(TestClass)` and `TestSnapshot.reloadTables(sqlFile)`
- **Test utilities** in `com.gratex.bl.test`:
  - `TestContext.withUserAndApp(user, app, closure)` - executes code with authentication context
  - `TestHttp.get/post/createEntity/updateWorkflowEntity/getRql()` - REST API helpers
  - `TestSnapshot.exportSql/exportJson()` - creates test data dumps
- **Common test pattern**: Load snapshot → warm caches via `/cache/release` endpoint → execute tests

## Code Style & Conventions

- Use `@CompileStatic` annotation on test classes for performance
- Workflow transitions use `TestHttp.updateWorkflowEntity(url, actionName, body)`
- Entity creation uses `TestHttp.createEntity(url, body)` and `TestHttp.id(response)` to extract IDs
- RQL queries: `TestHttp.getRql(url, "workflow.state==inProgress")`
- Test files in same directory as source (`gkov3/bl/src/test/groovy/com/gratex/bl/`)

## Key Dependencies

- Spring Boot 4.1.2 (JDBC, Actuator), Groovy 5.0.8 (`@CompileStatic`)
- PostgreSQL JDBC driver 42.7.4 with HikariCP and the PostgreSQL-backed RQL query layer (`rql-db`, `mongo-postgresql`, `gratex-rql-parser`)
- REST Assured for HTTP testing
- JUnit 5, ApprovalTests for assertions

## Agent Configuration

This section is the **source of truth** for all agent/skill configuration.

### App Selection Rule (applies to ALL skills)

- If the table below has **one app entry** → use it automatically, no prompt needed.
- If the table below has **more than one app entry** → ask the user which app to use before running the skill (unless the user already specified it in the prompt).

### URL Selection Rule (applies to ALL skills)

1. If the user's prompt explicitly mentions **local** (e.g. "from local", "local server", "localhost") → use `local_url`.
2. If the user's prompt explicitly mentions **server** or **remote** → use `server_url`.
3. If neither is specified:
   - Use `server_url` if it is non-empty.
   - Otherwise fall back to `local_url`.

### Spring Applications

| Field | gko | sla |
|-------|-----|-----|
| `name` | `gko` | `sla` |
| `module_path` | `gkov3/bl` | `slav3/bl` |
| `context_path` | `/gko/svc` | `/sla/svc` |
| `local_url` | `http://localhost:8060/gko/svc` | `http://localhost:8061/sla/svc` |
| `server_url` | | |
| `test_module` | `gkov3/bl/src/test/groovy` | `slav3/bl/src/test/groovy` |
| `meta_dir` | `gkov3/meta/metadataExport` | `slav3/meta/metadataExport` |
| `techdoc_dir` | `gkov3/meta/techDoc` | `slav3/meta/techDoc` |

### Skill Settings

| Setting | Value | Description |
|---------|-------|-------------|
| `kroki_server` | `http://127.0.0.1:8050` | URL of the local Kroki diagram rendering server |
| `construction-test.default_snapshot_sql` | `EmptyDump/emptyDump.sql` | Default snapshot SQL for construction tests |
| `bug-simulation-test.default_snapshot_sql` | `EmptyDump/emptyDump.sql` | Default snapshot SQL for bug simulation tests |

