# GKO3 — GRATEX KNOWLEDGE OFFICE 3

Enterprise resource, project and ISO 27001 compliance management platform, part of the InnovAIte ecosystem (work package WP6).

The platform ships as two independently deployable Spring Boot applications that share one PostgreSQL database and one model library:

- **Core** (`gkov3/bl`, service `gko3-svc`) — the internal back office used by Gratex staff. It serves project management, the ISO 27001 ISMS domain, business requests, SLA request processing and security administration under `/gko/svc`.
- **Portal** (`slav3/bl`, service `sla3-svc`) — the customer-facing application through which external clients submit and track service requests (Change Requests, Bugs, Support items) under `/sla/svc`.

Because both applications write to the same database, a record submitted through the Portal is immediately visible and actionable in the Core with no synchronization step. Workflow transitions are synchronous, ACID-safe PostgreSQL transactions.

| | |
|---|---|
| **Project** | [InnovAIte](https://www.innovaite.sk/), InnovAIte Slovakia |
| **License** | Apache 2.0 |
| **Funding** | Developed as part of the InnovAIte project funded by the European Union NextGenerationEU |

> **Repository scope.** The repository is a result of the InnovAIte project and is used for development and automated testing. Seed data and test fixtures are synthetic; do not commit real personal data, credentials or internal addresses.

## How the platform is organised

GKO3 replaces the legacy GKO2 (MongoDB, Hazelcast, WAR) and SLA applications with a single PostgreSQL-backed design built on a DSL:

1. **Model** — each entity is a Groovy `*Model` class that declares its JSON schema through a composable DSL (`object([...])`, `string()`, `date()`, `ref()`, inheritance and interfaces such as `TaskItemInterface`, `SlaItemInterface`, `ProjectItemInterface`).
2. **Workflow** — each stateful entity has a `*Workflow` class that declares states, actions, per-action role guards, required fields and inline business rules as Groovy DSL. The engine (`core-workflow`) applies transitions and rules inside one transaction.
3. **Repository and REST** — the shared `http-json` / `rql-db` / `mongo-postgresql` modules map the document-style repository API to PostgreSQL and expose REST endpoints with RQL filtering, sorting and paging.
4. **Notifications** — a single `core-workflow` hook collects transitions and writes them to a `NotificationOutbox` asynchronously, so no request waits on SMTP. See [docs/notifications.md](docs/notifications.md).

## Applications

| Field | Core (gko3) | Portal (sla3) |
|---|---|---|
| Module | `gkov3/bl` | `slav3/bl` |
| Service | `gko3-svc` | `sla3-svc` |
| Context path | `/gko/svc` | `/sla/svc` |
| Local port | 8060 | 8061 |
| Kubernetes port | 8080 | 8080 |
| Management port | 9090 | 9091 |
| Keycloak realm | `gko3` | `sla3` |
| Database | shared PostgreSQL | shared PostgreSQL |

## Business modules

The Core registers models across the `gko.global`, `gko.iso`, `gko.request`, `gko` (milestone) and `security` packages in `gkov3/bl`, and the shared project items (`Project`, `Task`, `Milestone`, `Issue`, `SlaBug`, `SlaChr`, `SlaSupport`) plus code tables from `shared/gko-common`. The Portal wires a scoped subset of the same definitions.

| Area | Entities and workflows |
|---|---|
| Security | `AppUserInfo` (`AppUserInfoWorkflow`: active, disabled), `AppUserRole`, `AppActivity`, `UserRights` (`UserRightsWorkflow`) |
| Project management | `Project` (`ProjectWorkflow`), `Task` (`TaskWorkflow`), `Milestone` (`MilestoneWorkflow`), `Issue` (`IssueWorkflow`), `ProjectItem`, project catalogues (`projectRole`, `projectTag`, `projectMember`, `projectPriority`, `projectEnvironment`, `projectLob`, `serviceType`, …) |
| SLA layer | `SlaChr` (`SlaChrWorkflow`), `SlaBug` (`SlaBugWorkflow`), `SlaSupport` (`SlaSupportWorkflow`), `SlaItem`, `SlaUserInfo`, `CancelProcessWorkflow`, SLA limits and next-step-date configuration |
| ISO 27001 (ISMS) | `Risk` and the full risk family (`RiskAnalysis`, `RiskAsset`, `RiskThreat`, `RiskVulnerability`, `RiskMeasure`, `RiskScore`, scores, strategies), `Audit`, `Finding`, `Incident` (`IncidentWorkflow`), `SuspectedIncident` (`SuspectedIncidentWorkflow`), `IsmDocument` (`IsmDocumentWorkflow`), `AuditedStandards`, `Opportunity` family (`OpportunityAnalysisWorkflow`), `ResultingAction` (`ResultingActionWorkflow`), `Education` (`EducationWorkflow`), `EducationProgram` (`EducationProgramWorkflow`), `Process`, `EfficiencyInspection` |
| Business requests (BRQ) | `Employment` (`EmploymentWorkflow`), `EmploymentChange` (`EmploymentChangeWorkflow`), `EmploymentTermination` (`EmploymentTerminationWorkflow`), `Leave` / `LeaveSD` (`LeaveWorkflow`, `LeaveSDWorkflow`), `Absence` (`AbsenceWorkflow`), `BusinessTrip` / `BusinessTripCar` (`BusinessTripWorkflow`, `BusinessTripCarWorkflow`), `Purchase` (`PurchaseWorkflow`), `DataAccess` (`DataAccessWorkflow`), `UserRights`, trial period, employment contract and position |
| Common and code tables | `Department`, `Division`, `Company`, `CurrencyEnum`, `NoteType`, `WorkingHours`, `ProjectDocType`, `HolidayCalendar`, `DocumentType`, `Source`, `Importance`, `Severity`, and other `GkoEnumEntity` tables |
| Notifications | `NotificationProfile` (per family: `notificationProfileTask`, `notificationProfileProject`, `notificationProfileIssue`, `notificationProfileSlaBug/Chr/Support`), `NotificationOutbox`, `NotificationSettings`, `NotificationTransitions`, `NotificationOverride`, `NotificationDebug`, `NotificationFields` |
| UI settings | `ApplicationFeature`, `ApplicationInterfaceSettings`, `UserInterfaceSettings` |

Counts at a glance: 76 `*Model` classes in the Core, 22 `*Workflow` classes in the Core, 65 model and 8 workflow classes in `gko-common`, and 177 entities in the metadata export.

## Technology

- **Language and framework:** Groovy 5.0.8 (statically compiled with `@CompileStatic`), Spring Boot 4.1.2 on Java 21
- **Build:** Gradle 9.6.0, multi-project — `:bl-gko` and `:bl-sla` plus the `shared/spring-boot-libs` modules and `gko-common`
- **Database:** PostgreSQL (JDBC driver 42.7.4) with HikariCP connection pooling
- **Query layer:** a custom RQL engine (`gratex-rql-parser`, `rql-db`, `mongo-postgresql`) translating RQL into parameterized SQL
- **Workflow engine:** `core-workflow` — Groovy DSL for states, actions, guards and rules
- **Security:** OpenID Connect / OAuth2 via Keycloak realms `gko3` and `sla3`
- **Observability:** OpenTelemetry Java agent 2.29.0, structured JSON logs (`logstash-logback-encoder`) with `trace_id` / `span_id`
- **Document management:** `dms-fs` / `http-json-dms` filesystem DMS
- **Mail:** `mail` module, driven by the notification outbox

## Repository layout

| Directory | Content |
|---|---|
| `gkov3/bl/` | Core application sources, configuration, seed data and tests |
| `slav3/bl/` | Portal application sources, configuration and tests |
| `gkov3/meta/` | Metadata export (`metadataExport/`, 177 entities) and technical documentation (`techDoc/`, MkDocs with PlantUML and Mermaid diagrams) |
| `shared/spring-boot-libs/` | Shared framework libraries (a separate repository, see [Build and run](#build-and-run); not part of this repository) |
| `shared/gko-common/` | Shared model, workflow and code-table library used by both applications |
| `gkov3/docker/docker-compose-db/` | Local PostgreSQL for development |
| `helm/` | Helm charts `gko-svc` and `sla-svc` for Kubernetes |
| `docs/` | Design and reference documents (notifications, next-step-date) |
| `endpoint-catalogue.*` | The generated API endpoint catalogue |

## Requirements

- JDK 21 and Docker
- PostgreSQL (the local Docker Compose file starts one)
- The shared framework libraries in `shared/spring-boot-libs` (see below)
- A Keycloak realm (`gko3` and/or `sla3`) for OAuth2/OIDC authentication

## Build and run

The applications are built on the shared framework libraries of [WP6-Spring-Boot-Libs](https://github.com/InnovAIte-Slovakia/WP6-Spring-Boot-Libs), which this repository expects in `shared/spring-boot-libs`. Without them the applications cannot be built.

```bash
git clone https://github.com/InnovAIte-Slovakia/WP6-Spring-Boot-Libs.git shared/spring-boot-libs
```

Build both boot JARs from the repository root:

```bash
./gradlew :bl-gko:bootJar :bl-sla:bootJar
```

Build or test a single application from the repository root:

```bash
./gradlew :bl-gko:test
./gradlew :bl-gko:test --tests "com.gratex.bl.ai.TaskToClosedProjectTest"
```

Local database:

```bash
cd gkov3/docker/docker-compose-db
./docker-compose.sh
```

Run the Core locally (see `run.sh` for the DMS, truststore and profile settings):

```bash
./run.sh
```

Run the Portal locally:

```bash
java -jar slav3/bl/build/libs/sla-0.0.1-SNAPSHOT.jar --spring.profiles.active=local
```

Spring profiles:

| Profile | Use |
|---|---|
| `local` | Development on a workstation (Core 8060, Portal 8061) |
| `dev` | Shared development environment |
| `docker` | Docker Compose |
| `kubernetes` | Cluster deployment (port 8080) |

The runtime image is a JRE-only image that copies a prebuilt `bootJar`; Gradle does not run inside the image. Build the JAR first, then the image:

```bash
./gradlew :bl-gko:bootJar
docker build -t gko-svc .
./gradlew :bl-sla:bootJar
docker build --build-arg JAR_FILE=slav3/bl/build/libs/sla-0.0.1-SNAPSHOT.jar -t sla-svc .
```

### Quick start (Core)

1. Start the local database with `gkov3/docker/docker-compose-db/docker-compose.sh`.
2. Set the database URL, Keycloak client settings and, optionally, the Google Calendar API key for the `local` profile.
3. Build with `./gradlew :bl-gko:bootJar` and start with `./run.sh` (or `java -jar gkov3/bl/build/libs/gko-0.0.1-SNAPSHOT.jar --spring.profiles.active=local`).
4. Warm the reference-data cache through the `/cache/release` endpoint before running integration tests.

## Configuration

Settings come from Spring properties per profile (`application-<profile>.properties`) and, in Kubernetes, from environment variables supplied by a ConfigMap and a Secret. Never commit real values, keys or passwords; `.gitignore` excludes local overrides.

| Variable | Purpose |
|---|---|
| `SPRING_PROFILES_ACTIVE` | Active Spring profile |
| `GKOV3_LOCAL_DB_URL`, `GKOV3_DEV_DB_URL`, `GKOV3_DB_URL` | JDBC URL of the shared PostgreSQL database |
| `GKOV3_USER`, `GKOV3_PASSWORD` | Database credentials |
| `GKOV3_CLIENT_SECRET` | OAuth2 client secret of the Core (`gko-app`) |
| `SLAV3_CLIENT_SECRET` | OAuth2 client secret of the Portal (`sla-app`) |
| `GOOGLE_CALENDAR_API_KEY` | Holiday calendar module of the shared libraries |
| `DMS_ROOT`, `CERT_DIR`, `LOG_DEV` | DMS root, TLS truststore/key store directory and log mode used by `run.sh` |
| `OTEL_*` | OpenTelemetry exporter, sampler and resource attributes |

## Reference data

Seed files in `gkov3/bl/src/main/resources/data/` are loaded in the order of the numeric prefix. They cover the code tables and catalogues of every module — class types, priorities, ISO risk and opportunity catalogues, request catalogues, business priorities and notification settings. The in-process cache is refreshed through `/cache/release`.

## Tests

- **Framework:** JUnit 5 with `@CompileStatic`, REST Assured over HTTP, ApprovalTests for snapshot assertions
- **Snapshots:** tests load SQL/JSON snapshots from `src/test/resources/snapshot/` (`TestSnapshot.reloadTables`, `getSnapshotRoot`)
- **Helpers** in `com.gratex.bl.test`: `TestContext.withUserAndApp`, `TestHttp.get/post/createEntity/updateWorkflowEntity/getRql`, `TestSnapshot.exportSql/exportJson`
- **Typical pattern:** load snapshot → warm caches via `/cache/release` → drive the API

Tests currently run from the repository root as Gradle `:bl-gko:test` and `:bl-sla:test`. See [AGENTS.md](AGENTS.md) for the base test class and conventions.

## Documentation

| Document | Content |
|---|---|
| `gkov3/meta/techDoc/` | Generated technical documentation per module (MkDocs, PlantUML and Mermaid diagrams) |
| `gkov3/meta/metadataExport/` | Entity metadata export (fields, workflows, states, permissions) |
| [docs/notifications.md](docs/notifications.md) | Universal notification subsystem across all workflow entities |
| [docs/nextstepdate.md](docs/nextstepdate.md) | `nextStepDate` computation for SLA requests |
| [endpoint-catalogue.json](endpoint-catalogue.json) / [endpoint-catalogue.csv](endpoint-catalogue.csv) | Generated catalogue of REST endpoints |
| [AGENTS.md](AGENTS.md) | Guidance for AI coding agents working in this repository |

## Contributing

- Send changes as pull requests.
- Follow the conventions in [AGENTS.md](AGENTS.md).
- Never commit keys, tokens, passwords or internal addresses. Use environment variables and profile-specific overrides.

## Security

Please do not report security issues in public issues. Use GitHub's private vulnerability reporting, see [SECURITY.md](SECURITY.md).

## Contact

Gratex International, through the `InnovAIte-Slovakia` organization on GitHub

## License

Licensed under the Apache License, Version 2.0, see [LICENSE](LICENSE) and [NOTICE](NOTICE).

Developed as part of the InnovAIte project funded by the European Union NextGenerationEU.

## Use and responsibility

The materials are provided "AS IS", without warranties or conditions of any kind, to the extent permitted by applicable law. They do not constitute legal advice, certification or assurance of compliance.

Users are responsible for their own due diligence, assessing suitability, validating any adaptations and ensuring that their use complies with applicable laws and third-party rights.

The warranty disclaimer and limitation of liability in Sections 7 and 8 of the Apache License 2.0 apply. This guidance does not modify the licence or impose additional restrictions.

## Funding

Funded by the EU NextGenerationEU through the Recovery and Resilience Plan for Slovakia under the project No. 09I02-03-V01-00029.
