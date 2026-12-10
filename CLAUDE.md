# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this repo is

Course material (not a single application) for a 96-hour "Java enterprise framework" course (Spring stack + React). Content is written in Traditional Chinese. There is no root build file; every example is its own independent project.

- `docs/unit-NN-*/README.md` — lecture notes per unit (plus `appendix/`, `supplementary/`). Each example's README links back to its unit's notes.
- `examples/` — one standalone, runnable project per unit. **Detailed authoring rules live in `examples/README.md`; read it before adding or editing an example.**
- `docs/unit-06c-testing/` and `docs/unit-08b-security-jwt/` are new lecture units (examples not built yet); Spring Batch (`unit-10`) is now supplementary. Course hours stay 96h/32 sessions.
- `exercises/README.md` — the 96h/32-session curriculum mapped onto a 16-week, 6h/week (2 sessions/week) schedule, with one hands-on practice task per week that extends that week's `examples/` project (no separate solutions provided).
- `capstone-project/` — only specs/API docs/ER diagrams (`docs/spec.md` is the individual mini e-commerce capstone spec: JWT, tests required, docker compose acceptance). The capstone code lives in separate repos (`capstone-backend`, `capstone-frontend`).

## Commands

Run from inside a single example directory (never from the repo root). **Every example has automated tests and a `TESTING.md`** (diagrams + steps; index table in `examples/README.md` → 所有範例的測試總覽): `mvn test` for Maven examples (also inside `exp-*` lab sub-projects), `npm test` (Vitest) for React examples; the two legacy projects test with plain JUnit 5 (+ spring-test for `legacy-spring-mvc-crud`).

- Spring Boot examples (`unit-01` … `unit-10`): `mvn spring-boot:run`; tests/compile via `mvn test` / `mvn compile`. Single test: `mvn test -Dtest=ClassName#method`.
- React examples (`unit-11` … `unit-18`): `npm install && npm run dev` (http://localhost:5173); verify build with `npm run build && npm run preview`.
- `supplementary-google-oauth2-login` (Spring Boot + Spring Security OAuth2 client, Thymeleaf, **MySQL**): `mvn spring-boot:run`. Needs MySQL with an empty database `google_login_demo` (tables are created at startup from `sql/mysql/schema.sql`, seeded by `data.sql`, dropped on shutdown by `DatabaseShutdownCleaner`). Secrets come from env vars `GOOGLE_CLIENT_ID`/`GOOGLE_CLIENT_SECRET`/`DB_USERNAME`/`DB_PASSWORD`, or from the git-ignored `config/application.properties` (template: `config/application.properties.example`, auto-read from the working dir) — never commit real keys. Docs: `docs/supplementary/google-oauth2-login/README.md` (flow diagrams, API spec, DB spec, Google OAuth spec).
- `unit-18-container-deploy` (Docker; backend + frontend + MySQL): run from its directory with `docker compose up --build` (no `.env` needed — every variable has a default; ports 3000/8080/3307). Without Docker: `backend/` → `mvn spring-boot:run -Dspring-boot.run.profiles=h2`, `frontend/` → `npm install && npm run dev`. Tests: `mvn test` in `backend/`, `npm test` in `frontend/`.
- `supplementary-totp-2fa` (Spring Boot + Spring Security form login + TOTP second factor, Thymeleaf, **MySQL**): `mvn spring-boot:run`; `mvn test` runs `TotpServiceTest` (no DB needed). Needs MySQL with an empty database `totp_demo` (table created at startup from `sql/mysql/schema.sql`, demo users `alice`/`bob` seeded by `DataInitializer`, table dropped on shutdown). DB password from env var `DB_PASSWORD` or git-ignored `config/application.properties`. Docs: `docs/supplementary/totp-2fa/README.md`.
- `legacy-jsp-servlet-crud` (not Spring Boot, no `spring-boot:run`): `mvn compile exec:java` (embedded Tomcat on 8080, H2 in-memory).
- `legacy-spring-mvc-crud` (classic Spring Framework, XML-configured, not Spring Boot, no `spring-boot:run`): `mvn compile exec:java` (embedded Tomcat on 8080, H2 in-memory; `-Ddb.type=mysql` switches both the raw JDBC init and the active Spring profile).

## CI

`.github/workflows/examples-smoke-test.yml` runs on every push/PR and does a minimal "does it start" smoke test per example (this sandbox has no Maven Central/npm registry access, so this workflow — not local `mvn compile`/`npm run build` here — is the first place any of this repo's examples actually gets build/startup-verified): Maven examples get `mvn compile` then a 60s poll of `http://localhost:8080/` after starting (`spring-boot:run` if `spring-boot-maven-plugin` is present, else `exec:java` — covers the two non-Boot legacy projects too); React examples get `npm run build` then a 40s poll of `http://localhost:4173/` after `npm run preview`. Any HTTP response counts as "started", regardless of status code. **Exception**: a Spring Boot example with no `spring-boot-starter-web` dependency (console/batch-style, e.g. `unit-01-spring-intro`, `unit-10-spring-batch` — no embedded server, exits on its own) is auto-detected via `pom.xml` and checked by exit code (0 within 60s) instead of HTTP polling, since it never opens port 8080. React examples ship no `package-lock.json`, so `actions/setup-node`'s npm cache is intentionally left off (caching it would hard-fail the step with no lockfile to key on). **New example → add it to the matching matrix in that workflow file** (same checklist item exists in `examples/README.md`).

**`container-example` job**: `unit-18-container-deploy` is not in the matrices; a separate job runs its backend/frontend tests, then `docker compose up --build --wait` and checks `http://localhost:3000/` and `/api/products` through nginx.

## Before every commit (mandatory)

Do not run `git commit` until this check is done. Report the result to the user before committing.

1. **Review what changed**: run `git status` and `git diff` (staged and unstaged) and list the changed files and what each change does.
2. **Decide whether the architecture changed**: new/removed/renamed classes, packages, files or folders; changed responsibilities between layers; new dependencies; changed startup/config/DB-switching behavior; changed run commands, ports or URLs.
3. **Update every document the change affects**, in the same commit as the code:
   - the example's `README.md` (what it demonstrates, architecture/structure, how to run, flow diagrams, config tables);
   - the matching `docs/<unit>/README.md` (for `legacy-jsp-servlet-crud`: `docs/legacy-jsp-servlet-crud/README.md`; for `legacy-spring-mvc-crud`: `docs/legacy-spring-mvc-crud/README.md`);
   - the root `README.md` curriculum table and this `CLAUDE.md` when an example is added/renamed or a rule/command changes.
   Search the docs for the old class, file or command names so no stale statement is left behind.
4. **Keep the docs in teaching order**: README and notes are read top to bottom by students, so arrange sections in the order a learner needs them — goal → overall architecture → how to run → flow → core concepts → extensions → next steps — and place new content where it fits that order, not simply appended at the end. Readability for learning comes before brevity.
5. **If nothing needs a docs update, say so explicitly** (e.g. "only a typo fix, no doc impact") rather than skipping the check silently.

## Architecture / conventions that span files

- **Examples must stay independent**: no shared code, parent POM, or `node_modules` between example folders; don't import anything from outside the example folder.
- **Baseline**: JDK 17, Spring Boot 3.5.x (`spring-boot-starter-parent`), Maven 3.6.3+; Node 20 + Vite + React 18 (function components/Hooks only). Java package `com.juitlearn.example.<unitNN>` (capstone uses `com.juitlearn.capstone`); React folder/`package.json` name `unit-NN-<slug>`.
- **JSP examples** (`unit-03` incl. `exp-login-lab`, `unit-04`, `unit-06`, `unit-07`, `unit-08`): `war` packaging with JSP/JSTL. They must be run via `mvn spring-boot:run` or the IDE main class — JSP does **not** work from the packaged executable jar/war. Every JSP-screen example (these plus the two legacy projects) ships its own `src/main/webapp/css/style.css` (outside `WEB-INF` so it's directly URL-loadable) for basic styling (card layout, buttons, tables, forms, success/error alerts) — no bare browser-default screens, and no sharing the CSS file across examples.
- **Databases**: H2 in-memory by default; DDL/DML in `src/main/resources/sql/{h2,mysql,oracle}/`, switched with `mysql`/`oracle` Spring profiles.
- **Progressive rules by unit**: from `unit-03b` on, Entities/DTOs/POJOs use Lombok (JPA entities: `@Getter/@Setter/@NoArgsConstructor/@AllArgsConstructor`, never `@Data`); from `unit-06b` on, any `@RestController` example needs `springdoc-openapi-starter-webmvc-ui` plus `@Tag`/`@Operation` (JSP-only `@Controller`s exempt). Earlier units are exempt.
- **Comment rule (mandatory)**: every class, every method (including private) has Javadoc (`@param`/`@return` as needed), every Entity/DTO field has a one-line comment; React components/hooks/utilities need JSDoc.
- **Exception (`unit-18-container-deploy`)**: a docker-compose bundle (`backend/` Spring Boot + MySQL, `frontend/` Vite/React, `db/mysql/` init SQL), outside the 96 hours. Unlike other React examples its `frontend/` commits `package-lock.json` (Dockerfile uses `npm ci`); it also ships automated tests (JUnit/Mockito/MockMvc/Vitest) and an `h2` profile for running without Docker. Boot rules (Lombok, springdoc, Javadoc, `StartupLinkPrinter`, properties-only) still apply to `backend/`.
- **Exception (supplementary examples)**: `supplementary-google-oauth2-login` and `supplementary-totp-2fa` are outside the 96 hours and default to MySQL instead of H2 (SQL in `sql/mysql/`, create-on-start / drop-on-shutdown); because CI's `maven-examples` matrix has no database they are tested by the separate `maven-mysql-example` job (its own matrix, one database name per example, MySQL service container). All other Spring Boot rules (Lombok, springdoc, Javadoc, `StartupLinkPrinter`, properties-only) still apply.
- **Exception**: `legacy-jsp-servlet-crud` (deliberately Spring-free: Servlet + JSP + hand-written JDBC, embedded Tomcat) and `legacy-spring-mvc-crud` (classic Spring Framework — IoC/DI, `@Controller`, `JdbcTemplate`, XML config — but deliberately not Spring Boot: container wiring, embedded-server bootstrap and DB init are still manual in `Main.java`) both use the same `Product` domain as `unit-04-layering-jpa`, forming a "raw Servlet → classic Spring → Spring Boot" progression; the Spring Boot rules above don't apply to either and neither is counted in the 96 hours.
- **Startup link**: every Spring Boot example with web endpoints has a `config/StartupLinkPrinter` (`ApplicationListener<WebServerInitializedEvent>`) that prints the entry-page URL to the terminal after startup. Not needed for console-only `unit-01`/`unit-10`; the legacy projects print it from `Main.java`; Vite prints its own for React.
- **Config files**: every Spring Boot example ships only `application.properties` (and profile variants, e.g. `application-mysql.properties`) — no `application.yml`. The course previously shipped both formats side by side for teaching comparison, but kept them as two independently-maintained files with no single source of truth, so the `.yml` copies were dropped; the YAML-vs-Properties syntax comparison itself lives on as a pure reference in `docs/appendix/yaml-vs-properties/README.md`. The two legacy (non-Spring-Boot) projects were already exempt — they never had an `application.yml`.
- New/changed example behavior must keep its tests and `TESTING.md` in sync (test count, test table, mutation experiment); CI runs `mvn test` / `npm test` before the smoke start-up check. JSP screens are tested by view name/model (MockMvc doesn't render JSP).
- Each example needs its own `README.md` with three sections: what it demonstrates, how to run, and the matching `docs/unit-NN/README.md`. Adding/renaming an example usually also means updating the root `README.md` curriculum table and the matching docs.
