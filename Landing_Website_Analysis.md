# Landing Website Repository Analysis

**Audit date:** 2026-11-24  
**Scope:** Java/Spring MVC code, Thymeleaf templates, CSS, persistence, tests, Maven configuration, Docker assets, documentation, repository hygiene, runtime routes, accessibility, SEO, performance, and operational readiness.

## Executive summary

The project has a clear visual identity and a small, understandable Spring MVC structure, but it is **not ready for public production deployment**. The most urgent issue is that the admin dashboard is publicly accessible and exposes stored names, email addresses, phone numbers, and messages. The persistence/catalog implementation is also disconnected from the rendered UI, so database prices and packages do not control what visitors see.

The current test passes on this machine, but it connects to and modifies a real local PostgreSQL database. This makes the suite unsuitable for clean CI environments and risks changing developer data. Deployment configuration, local configuration, and the README disagree about ports, Spring Boot versions, and application behavior.

### Priority overview

| Priority | Finding | Impact |
|---|---|---|
| **P0 - Critical** | Public `/admin/inquiries` endpoint exposes personal data | Privacy breach and unauthorized access |
| **P1 - High** | Database-driven catalog is not rendered; prices are hardcoded and contradictory | Incorrect customer-facing pricing and dead architecture |
| **P1 - High** | Tests depend on and mutate an external PostgreSQL database | Unreliable CI and possible developer-data changes |
| **P1 - High** | Production database/schema configuration is unsafe | Accidental schema changes, credential risk, noisy logs |
| **P1 - High** | Contact endpoint has no abuse controls or privacy workflow | Spam, database growth, and compliance risk |
| **P2 - Medium** | Invalid level routes return a blank `200 OK` page | Broken UX and misleading search-engine indexing |
| **P2 - Medium** | Docker startup/security configuration is incomplete | Fragile startup and avoidable container risk |
| **P2 - Medium** | Documentation and implementation have materially diverged | Onboarding and deployment failures |
| **P2 - Medium** | Localization, claims, pricing, and terminology are inconsistent | Reduced credibility and confusing UX |
| **P3 - Improvement** | SEO, accessibility, performance, and maintainability need work | Lower discoverability, inclusivity, and development speed |

## What is working well

- The project has a conventional controller/model/repository/template organization that is easy to navigate.
- Controllers generally use constructor injection, and the contact controller uses the Post/Redirect/Get pattern after successful submission.
- Contact fields have basic Jakarta Bean Validation, and Thymeleaf's escaped text output is used for submitted data.
- The UI is responsive and has a coherent shared color system in `wse-style.css`.
- Images include alternative text, form labels are explicitly associated with fields, and tables use header cells.
- The Dockerfile is multi-stage, and Docker Compose persists PostgreSQL data in a named volume.
- `.\mvnw.cmd test` currently completes successfully with one test.

## Findings and recommended fixes

### 1. Protect inquiry data before deploying publicly

**Evidence**

- `AdminController` exposes `/admin/inquiries` without authentication or authorization (`src/main/java/com/teacherlandingpage/language_tutor_website/controllers/AdminController.java:9-25`).
- The template renders names, email addresses, phone numbers, dates, and messages (`src/main/resources/templates/admin-inquiries.html:61-76`).
- A runtime request to `/admin/inquiries` returned `200 OK` without credentials.
- `pom.xml` contains no Spring Security dependency.
- The controller loads every inquiry into memory using `findAllByOrderByCreateAtDesc()` (`AdminController.java:23`; `ContactInquiryRepository.java:11`).

**Fix**

1. Add Spring Security and require authentication plus an `ADMIN` role for every `/admin/**` route.
2. Store password hashes or use an external identity provider; never put a plain-text admin password in source or Compose defaults.
3. Keep CSRF enabled for authenticated state-changing operations.
4. Add pagination and a bounded page size to the inquiry query.
5. Add retention/deletion rules for personal data and avoid displaying more data than the administrator needs.
6. Add security headers and deployment-level HTTPS.

### 2. Choose one source of truth for lesson packages and prices

**Evidence**

- `HomeController` queries `LessonPackageRepository` and adds `packages` to the model (`HomeController.java:28,45`).
- `lessons.html` never iterates over or reads `packages`; it hardcodes four cards and five prices (`lessons.html:254,279,304,329,374`).
- Every private lesson card displays `$25`, while seeded records range from `25.00` to `35.00` (`DataInitializer.java:23-30`).
- Several controller attributes such as `pageTitle`, `bannerSubtitle`, `packagesHeader`, `rateSuffix`, and CTA text are never consumed by the template.

**Fix**

- If packages are intended to be dynamic, render them from the database, add stable level codes/order/currency fields, and format money with a locale-aware formatter.
- If the page is intentionally static, remove `LessonPackage`, its repository, `DataInitializer`, database queries, and the README's “Dynamic Course Catalog” claim.
- Keep group/private pricing in the same source of truth and add tests asserting the rendered amount and currency for both languages.

### 3. Isolate tests from developer and production databases

**Evidence**

- The only test is a context-load test (`src/test/java/com/teacherlandingpage/language_tutor_website/LanguageTutorWebsiteApplicationTests.java:7-12`).
- It uses the normal application datasource because there is no test profile.
- During the audit, the test connected to `jdbc:postgresql://localhost:5432/languagedb`, queried lesson packages, and executed an `ALTER TABLE` because `ddl-auto=update`.

**Fix**

- Add a dedicated test profile using Testcontainers PostgreSQL or an explicitly compatible embedded test database.
- Set test schema behavior independently, preferably `create-drop` only for an isolated test database.
- Add controller tests for all routes and both languages, validation tests for contact submission, repository tests, authorization tests, and tests for invalid level codes.
- Avoid running `DataInitializer` in tests unless a test explicitly needs seed data.

### 4. Replace unsafe environment and schema defaults

**Evidence**

- `application.properties` contains the malformed key `spring.datasource.******` instead of a valid password setting (`src/main/resources/application.properties:6`).
- It hardcodes a local database/user and enables `ddl-auto=update` and SQL logging (`application.properties:4-13`).
- Hibernate reports that the explicit PostgreSQL dialect is unnecessary (`application.properties:12`).
- Compose supplies a predictable default password (`docker-compose.yml:11,30`) and enables SQL logging (`docker-compose.yml:32`).
- There is no migration tool such as Flyway or Liquibase.

**Fix**

- Read all credentials from required environment variables; fail startup clearly when they are absent.
- Create separate `dev`, `test`, and `prod` profiles.
- Use Flyway or Liquibase migrations and set production Hibernate schema validation to `validate`.
- Disable SQL logging in production because queries may reveal operational or personal information.
- Remove the explicit Hibernate dialect and malformed property.
- Document secure secret injection rather than shipping a usable production default password.

### 5. Add contact-form abuse protection and a privacy workflow

**Evidence**

- Anyone can repeatedly post to `/contact`; there is no rate limit, bot protection, honeypot, or request-size policy (`ContactController.java:65-96`).
- `inquiryReason` comes from a query parameter and is stored without a length constraint (`ContactController.java:24,35`; `ContactInquiry.java:50-52`).
- The phone pattern accepts strings made only of symbols such as `++++` (`ContactInquiry.java:38-43`).
- The page claims “Tus datos están 100% seguros” but provides no privacy policy, consent text, retention period, or deletion process (`contact.html:165`).

**Fix**

- Add server-side rate limiting and a low-friction anti-bot measure; monitor rejected submissions.
- Normalize/trim all inputs and add explicit maximum lengths to every persisted string.
- Validate phone numbers with a library or require a reasonable count of digits.
- Use an enum/allowlist for target language and known inquiry reasons, with a safe bounded “other” value if required.
- Add a privacy notice and consent language appropriate to the deployment jurisdiction; replace absolute security claims with accurate wording.
- Define retention and deletion behavior for inquiries.

### 6. Return a real 404 for unsupported levels

**Evidence**

- `LevelController` accepts any path string and always renders the template (`LevelController.java:12-28`).
- The template only has content for `basico`, `intermedio`, `avanzado`, and `conversacional`.
- `/levels/unknown` returned `200 OK` with an almost-empty page and a CTA.

**Fix**

- Model levels as an enum or immutable catalog and reject unknown codes with `404 Not Found`.
- Add a localized error page and tests for valid and invalid codes.
- Consider stable language-neutral URL slugs or explicitly support localized aliases.

### 7. Make container startup reproducible and safer

**Evidence**

- Compose uses `depends_on` without a database health check (`docker-compose.yml:33-34`), so the application can start before PostgreSQL is ready.
- Both services use `restart: always`, which can hide persistent startup failures.
- The Dockerfile skips tests (`Dockerfile:16`), runs the application as root, and has no health check (`Dockerfile:20-31`).
- The build uses a separate Maven image/tool version instead of the committed Maven Wrapper (`Dockerfile:2,10,16`).
- There is no `.dockerignore`, so unnecessary repository and build files can enter the Docker build context.
- Docker was unavailable in the audit environment, so image construction and Compose startup could not be executed.

**Fix**

- Add a PostgreSQL health check and make the app depend on `service_healthy`.
- Add an application health endpoint and container health check.
- Run the runtime image as a dedicated non-root user.
- Use the Maven Wrapper in the build stage and run tests in CI before image publication.
- Add `.dockerignore` for `.git`, `.idea`, `target`, `.DS_Store`, logs, and local environment files.
- Pin base images by maintained version and automate image/dependency updates.

### 8. Reconcile documentation with the repository

**Evidence**

- The README says Spring Boot 3/3.3.x, while `pom.xml` declares Spring Boot `4.1.1` (`README.md:3,17`; `pom.xml:8`).
- The README calls the catalog dynamic even though the rendered page is static (`README.md:10`).
- The README says PostgreSQL is exposed on `localhost:5432`, while Compose maps host port `5433` (`README.md:35`; `docker-compose.yml:14`).
- The README uses the legacy `docker-compose` command rather than current `docker compose` syntax (`README.md:25,29,40`).
- Local startup prerequisites, environment variables, test behavior, security limitations, and production configuration are not documented.

**Fix**

- Update the architecture and version statements from the actual build.
- Document both Docker and local Maven workflows, required variables, ports, profiles, migrations, tests, and admin authentication setup.
- Add a concise deployment warning until P0/P1 issues are fixed.

### 9. Correct content, localization, and credibility inconsistencies

**Evidence**

- The home page claims “+10 Años de Experiencia,” while the lessons page displays “(+5 Años)” beside the rating (`index.html:44`; `lessons.html:100`).
- The site makes certification, accreditation, rating, response-time, and “native bilingual mastery” claims without links or supporting context (`lessons.html:84,99-100,412`; `level-detail.html:67,80,266`).
- `HomeController` contains “Metodologia” and “Costumized” spelling errors, although those values are currently dead attributes (`HomeController.java:29,47`).
- English-facing lesson cards still show `/ hora`, and several reassurance bullets remain Spanish on the English interface (`lessons.html:254-329,410-412`).
- The contact reason badge, email placeholder, and reassurance text are not fully localized (`contact.html:67-71,105,165-167`).
- “Communicational Approach” should normally be “Communicative Approach” (`index.html:72`).
- Equating a conversational course with CEFR C2/native bilingual mastery is pedagogically misleading.

**Fix**

- Establish a reviewed content source for prices, experience, credentials, ratings, response times, and course outcomes.
- Remove or qualify claims that cannot be substantiated.
- Move all visible strings to Spring message bundles such as `messages_es.properties` and `messages_en.properties`.
- Use a real locale throughout formatting, validation messages, page metadata, and the `<html lang>` attribute.

### 10. Repair the broken Bootstrap JavaScript reference

**Evidence**

- `contact.html` loads `<script src="[suspicious link removed]"></script>` (`contact.html:182`).
- Therefore, the dismiss button on the success alert cannot work as intended.

**Fix**

- Load the pinned Bootstrap bundle from a valid trusted source with integrity/crossorigin attributes, serve it locally, or remove the dismiss behavior and script entirely.
- Add a rendered-page smoke test or HTML link/resource checker.

### 11. Improve accessibility

**Issues**

- All templates omit the HTML `lang` attribute (`src/main/resources/templates/*.html:2`).
- Interactive controls have hover styles but no shared visible `:focus-visible` treatment (`wse-style.css:94-124`).
- Motion effects do not respect `prefers-reduced-motion` (`wse-style.css:64-67,94-106,192-195,236-240`).
- Non-interactive cards move on hover, which can imply clickability.
- Form controls do not expose `autocomplete` attributes, and `novalidate` removes browser validation without an equivalent client-side experience (`contact.html:54,74-153`).
- Server-side limits are not mirrored with `maxlength`/`minlength`.
- The admin table has no `<caption>`, and pages do not consistently provide a clear main landmark/footer structure.

**Fix**

- Set a dynamic `lang="es"` or `lang="en"` on every page.
- Add high-contrast focus-visible styles and a reduced-motion media query.
- Limit hover elevation to interactive cards or links.
- Add autocomplete tokens, input length attributes, accessible error summaries, and `aria-describedby` relationships.
- Run axe/Lighthouse checks for every route in both languages and test keyboard-only navigation.

### 12. Improve SEO and social sharing

**Issues**

- Templates have titles but no meta descriptions, canonical URLs, Open Graph/Twitter metadata, or structured data.
- There is no `robots.txt` or sitemap.
- Invalid level URLs return indexable `200` responses.
- The admin page is not marked `noindex`.
- The bilingual architecture does not provide `hreflang` relationships.

**Fix**

- Add localized descriptions, canonical tags, `hreflang`, Open Graph data, and appropriate `Person`/`Service` structured data.
- Add `robots.txt` and a sitemap containing only valid public routes.
- Return proper status codes and add `noindex, nofollow` to authenticated/internal pages.

### 13. Reduce front-end weight and external dependency risk

**Evidence**

- `london.jpg` is about 1.52 MB and `madrid.jpg` about 0.86 MB.
- Every page independently loads Bootstrap and Bootstrap Icons from jsDelivr (`templates/*.html:8-9`), with no Subresource Integrity metadata.
- Shared `<head>`, navigation, and footer markup is duplicated.
- Some CSS appears unused, including `.flag-circle` and `.wse-hero-banner`.

**Fix**

- Generate responsive WebP/AVIF variants and size them for their display breakpoints.
- Add cache headers and explicit image dimensions; lazy-load only below-the-fold images.
- Pin and self-host assets or add integrity/crossorigin attributes plus a Content Security Policy.
- Extract Thymeleaf fragments for shared metadata, navigation, and footer.
- Remove unused styles after verifying usage and minify production assets.

### 14. Strengthen domain and persistence modeling

**Issues**

- Languages and inquiry reasons are free-form strings rather than enums/value objects (`ContactInquiry.java:35-36,50-52`; `LessonPackage.java:25-26`).
- Most entity fields lack database-level `nullable`, length, precision, scale, and check constraints.
- `hourlyRate` has no explicit precision/scale or currency.
- `createAt` is grammatically inconsistent; `createdAt` would be clearer, and `LocalDateTime` has no timezone semantics (`ContactInquiry.java:54-61`).
- The initializer checks only `repository.count() == 0`; partially seeded databases remain inconsistent (`DataInitializer.java:20-32`).
- `DataInitializer` uses `System.out.println` and has an unused Logback import (`DataInitializer.java:3,33`).

**Fix**

- Introduce typed enums and database constraints for bounded values.
- Specify column constraints and monetary precision; include an ISO currency code.
- Use `Instant` or `OffsetDateTime` and a consistent `createdAt` name.
- Replace runtime sample seeding with versioned migrations or an explicitly enabled development-data profile.
- Use structured application logging and make injected fields `final` where applicable (`AdminController.java:13`).

### 15. Improve repository hygiene and delivery automation

**Evidence**

- Six `.DS_Store` files are tracked, but `.gitignore` does not ignore them.
- `.idea` is ignored, but an IDE directory exists locally and should remain untracked.
- There is no CI configuration, formatter/linter configuration, dependency update automation, or code coverage reporting.
- Maven metadata fields such as name and description are empty (`pom.xml:14-15`).

**Fix**

- Ignore and remove tracked `.DS_Store` files from version control.
- Add CI that compiles, runs isolated tests, packages the application, scans dependencies, and optionally builds the container.
- Add a formatter/checkstyle policy and dependency update automation.
- Fill in project metadata and add licensing information if the repository is intended for reuse.

## Recommended implementation order

### Phase 1: Deployment blockers

1. Protect `/admin/**` and add authorization tests.
2. Introduce isolated test infrastructure.
3. Replace schema auto-update with migrations and secure profile-based configuration.
4. Add contact abuse controls and a privacy/retention policy.
5. Decide whether the catalog is database-driven or static, then remove the contradictory implementation.

### Phase 2: Correctness and operations

1. Validate level codes and return 404 responses.
2. Fix pricing, currency, localization, factual claims, and the broken Bootstrap script.
3. Add database/application health checks, non-root container execution, and `.dockerignore`.
4. Update the README and add CI.

### Phase 3: Quality and growth

1. Extract Thymeleaf fragments and message bundles.
2. Add route, validation, repository, authorization, and rendered-content tests.
3. Optimize images and external assets.
4. Complete accessibility, SEO, analytics/privacy, and observability work.

## Validation performed

- `.\mvnw.cmd test` — **passed**, 1 test, 0 failures; the run also confirmed the test's dependency on and mutation of a local PostgreSQL database.
- Runtime GET checks — `/`, `/learn-english`, `/learn-spanish`, `/contact`, `/methodology`, `/levels/basico`, `/levels/unknown`, and `/admin/inquiries` all returned `200 OK`.
- Docker validation — **not run** because Docker is not installed in the audit environment.

## Definition of production-ready for this project

At minimum, production readiness requires authenticated admin access, isolated tests, migrations, environment-only secrets, abuse protection, accurate catalog/pricing, valid error responses, privacy documentation, healthy container orchestration, and CI. The current successful Maven test alone does not demonstrate those properties.
