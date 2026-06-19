# Java Service

A minimal Quarkus REST service used to exercise the shared composite GitHub Action in this
organization, **across Java 17, 21, and 25** via a single project and a CI matrix.

## Why one project instead of three

The application code is identical across Java versions — only the compiler `--release` target
changes. Maintaining three near-duplicate repos invites code drift (a fix applied to one copy and
forgotten in the others) for no real benefit. A CI matrix exercises the same source against
multiple JDKs in parallel jobs, which is also a more faithful test of whether your **composite
action** behaves correctly across JDK versions — arguably the more important thing being tested
here.

If you ever want to showcase a version-*specific* language feature (e.g., a service built around
Java 21 virtual threads), that's a legitimate reason for a separate project — at that point the
source code itself differs, not just the target version.

## Endpoints

| Method | Path      | Response                 |
|--------|-----------|---------------------------|
| GET    | `/`       | `Hello, World!`          |
| GET    | `/health` | `{ "status": "ok" }`    |

## Project structure

```
hello_world_java/
├── src/
│   ├── main/java/org/example/helloworld/
│   │   ├── HelloResource.java     # JAX-RS resource, the actual routes
│   │   └── HealthResponse.java    # record for the /health JSON body
│   ├── main/resources/
│   │   └── application.properties # quarkus.http.port=${PORT:8080}
│   ├── test/java/.../HelloResourceTest.java       # @QuarkusTest, runs in-process
│   └── native-test/java/.../HelloResourceIT.java  # @QuarkusIntegrationTest, native binary
├── pom.xml
└── .github/workflows/
    └── ci.yml                     # Matrix: Java 17 / 21 / 25
```

Unlike the other language services in this set, there's no hand-written "app vs. server entry
point" split — Quarkus generates its own `main()` at build time, and `@QuarkusTest` boots the real
application in-process for testing. That's a framework convention, not an inconsistency.

## Running locally

```bash
./mvnw quarkus:dev          # dev mode, hot reload, serves on :8080
PORT=3000 ./mvnw quarkus:dev
```

(No Maven wrapper is checked in here — run `mvn -N io.takari:maven:wrapper` once, or just use a
local `mvn` install.)

## Tests & linting

```bash
mvn test                    # 3 tests via @QuarkusTest
mvn verify -Dnative         # optional: native image build + integration tests (slow)
```

## Targeting a specific Java version locally

```bash
mvn -Dmaven.compiler.release=17 test
mvn -Dmaven.compiler.release=21 test
mvn -Dmaven.compiler.release=25 test
```

## GitHub Actions: the version matrix

`.github/workflows/ci.yml` runs the **same job three times**, once per Java version, via
`strategy.matrix`:

```yaml
strategy:
  fail-fast: false
  matrix:
    java-version: ["17", "21", "25"]
```

Each matrix leg passes `java-version` through to your shared composite action so it can set up the
matching JDK:

```yaml
- uses: my-org/actions/.github/actions/<your-action-name>@main
  with:
    java-version: ${{ matrix.java-version }}
```

`fail-fast: false` is intentional — if the Java 25 leg breaks for ecosystem reasons (see below),
you still get full results for 17 and 21 instead of the whole matrix being cancelled.

## ⚠️ A note on Java 25

Quarkus's full, official Java 25 support landed in **Quarkus 3.31**. This project's `pom.xml` pins
to `3.31.0` specifically because of that. If your organization's shared composite action — or a
platform BOM it enforces — pins to an older Quarkus version, **the Java 25 matrix leg may fail for
reasons that have nothing to do with this application's code.** That's worth knowing before you
treat a red Java 25 build as a real signal: check the Quarkus version actually in use on that leg
first.
