# CFP Manager

CFP Manager is a REST API built with [Quarkus](https://quarkus.io/) for managing the Call for Papers (CFP) lifecycle of tech events.

## Tech stack

- **Java 25** on **Quarkus 3.40**
- **quarkus-rest** for HTTP endpoints (JAX-RS)
- **Hibernate ORM with Panache** (`quarkus-hibernate-orm-panache`) for persistence
- **PostgreSQL** (`quarkus-jdbc-postgresql`)
- **Flyway** (`quarkus-flyway`) for schema migrations
- **JUnit 5 + REST Assured** for tests

## Prerequisites

- JDK 25
- Docker or Podman (only for local development — Quarkus Dev Services auto-starts a PostgreSQL container)

## Running the application in dev mode

```shell script
./mvnw quarkus:dev
```

> **_NOTE:_** Quarkus ships with a Dev UI, available in dev mode only at <http://localhost:8080/q/dev/>.

## Packaging and running the application

```shell script
./mvnw package
```

It produces the `quarkus-run.jar` file in the `target/quarkus-app/` directory.
Be aware that it's not an _über-jar_ as the dependencies are copied into the `target/quarkus-app/lib/` directory.

The application is now runnable using `java -jar target/quarkus-app/quarkus-run.jar`.

If you want to build an _über-jar_, execute the following command:

```shell script
./mvnw package -Dquarkus.package.jar.type=uber-jar
```

The application, packaged as an _über-jar_, is now runnable using `java -jar target/*-runner.jar`.

## Creating a native executable

```shell script
./mvnw package -Dnative
```

Or, if you don't have GraalVM installed, you can run the native executable build in a container using:

```shell script
./mvnw package -Dnative -Dquarkus.native.container-build=true
```

You can then execute your native executable with: `./target/c4p-manager-1.0.0-SNAPSHOT-runner`

If you want to learn more about building native executables, please consult <https://quarkus.io/guides/maven-tooling>.

## Data access

The application uses **Hibernate ORM with Panache** (`quarkus-hibernate-orm-panache`) on top of a **PostgreSQL** datasource (`quarkus-jdbc-postgresql`).

- In dev and test mode, [Dev Services](https://quarkus.io/guides/datasource#dev-services) automatically starts a PostgreSQL container — no configuration needed (requires Docker/Podman).
- In production, set `DATABASE_URL`, `DATABASE_USER` and `DATABASE_PASSWORD` (see `src/main/resources/application.properties`).
- Schema migrations are managed by [Flyway](https://quarkus.io/guides/flyway) (`quarkus-flyway`): SQL files in `src/main/resources/db/migration` (`V<n>__<description>.sql`) run automatically on startup in every profile. Hibernate schema generation is disabled; `schema-management.strategy=validate` makes Hibernate verify entity mappings against the migrated schema at startup.

Entities are plain JPA classes with public fields; data access goes through `PanacheRepository` beans (repository pattern — no active record). See the [Hibernate ORM with Panache guide](https://quarkus.io/guides/hibernate-orm-panache).

## Testing

```shell script
./mvnw test                              # unit tests
./mvnw verify -DskipITs=false            # unit + integration tests
```

The `quarkus-jacoco` extension instruments application classes during tests and generates a coverage report (HTML/XML/CSV) in `target/jacoco-report/` — open `target/jacoco-report/index.html`. Execution data is stored in `target/jacoco-quarkus.exec`. Tune it via `quarkus.jacoco.*` properties (e.g. `quarkus.jacoco.report=false` to disable report generation).
