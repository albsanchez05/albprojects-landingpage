# Language Tutor Web Application

A full-stack web application built with Spring Boot 3, Thymeleaf, Spring Data JPA, and PostgreSQL, and fully containerized with Docker.

## Key Features

1. **Dual-Language Audience Routing**:
   - /learn-english (Spanish interface for Spanish speakers learning English)
   - /learn-spanish (English interface for English speakers learning Spanish)
2. **Dynamic Course Catalog**: Powered by Spring Data JPA and PostgreSQL.
3. **Student Inquiry Form**: Input validation with Jakarta Bean Validation, timestamped inquiries.
4. **Admin Inquiry Dashboard**: Internal panel at /admin/inquiries listing received student requests.
5. **Docker Containerization**: Multi-stage Dockerfile and Docker Compose setup.

## Tech Stack

- Backend: Java 17, Spring Boot 3.3.x, Spring Data JPA, Jakarta Bean Validation, Lombok
- Frontend: Thymeleaf, Bootstrap 5, Bootstrap Icons
- Database: PostgreSQL 16
- Containerization: Docker, Docker Compose

## Quick Start with Docker Compose

1. Clone the repository and navigate into the folder.
2. Run: docker-compose up --build

```powershell
cd "PROJECT ROOT PATH"
docker-compose up --build -d
```

3. Access the web application:
   - Homepage: http://localhost:8080
   - Admin Panel: http://localhost:8080/admin/inquiries
   - PostgreSQL: `localhost:5432`

4. To stop it and remove containers, networks, and volumes:

```powershell
docker-compose down -v
```

## Local Development Without Docker

Install Java 17 and PostgreSQL, then create a database named `languagedb`.
From the project root, configure the database and admin credentials for the
current PowerShell session:

```powershell
$env:SPRING_DATASOURCE_PASSWORD = "your-postgres-password"
$env:APP_ADMIN_USERNAME = "admin"
$env:APP_ADMIN_PASSWORD = "use-a-strong-local-password"
$env:APP_SITE_URL = "http://localhost:8080"
.\mvnw.cmd spring-boot:run
```

The public site is available at `http://localhost:8080`. The protected admin
dashboard is available at `http://localhost:8080/admin/inquiries` and requires
the configured admin credentials. Database schema changes are applied
automatically by Flyway when the application starts.

For a fresh local database, Flyway creates the tables and sample lesson
packages. For an existing database, the initial migration is baselined and
the compatibility migration adds the catalog fields without deleting data.

Contact inquiries require explicit privacy consent, are automatically removed
after the configured retention period (365 days by default), and can be
deleted manually from the authenticated admin dashboard. To change the
retention period, set `APP_INQUIRY_RETENTION_DAYS`.

## Endpoint Summary

- GET / : Root portal with language selection
- GET /learn-english : Spanish view for English lessons
- GET /learn-spanish : English view for Spanish lessons
- GET/POST /contact : Student inquiry form
- GET /sitemap.xml : Public-page sitemap for search engines
- GET /robots.txt : Crawler access rules
- GET /actuator/health : Application and PostgreSQL health status
- GET /admin/inquiries : Admin inquiry table view

## Production Deployment Hardening

The Compose configuration requires secrets instead of providing fallback
passwords. Store them in the deployment environment or a secret manager; do
not commit a `.env` file containing real credentials:

```powershell
$env:POSTGRES_USER = "tutor_app"
$env:POSTGRES_PASSWORD = "generate-a-long-random-password"
$env:POSTGRES_DB = "languagedb"
$env:APP_ADMIN_USERNAME = "admin"
$env:APP_ADMIN_PASSWORD = "generate-another-long-random-password"
$env:APP_SITE_URL = "https://your-domain.example"
docker compose up --build -d
```

PostgreSQL readiness is checked before the application starts, and the
application exposes `/actuator/health` with database health included without
revealing sensitive details. The container runs as a non-root `app` user,
stores rotated application logs in the `app_logs` volume, and uses Flyway for
schema changes.

Create regular PostgreSQL backups with the included PowerShell script. Install
the PostgreSQL client tools first, set `POSTGRES_PASSWORD`, and copy backups
to storage outside the host:

```powershell
.\scripts\backup-postgres.ps1 -BackupDirectory "D:\secure-backups\language-tutor"
```

Test restores regularly with `pg_restore` against a separate database. A
backup that has never been restored is not a verified backup.
For a Compose database without a published PostgreSQL port, run the dump
inside the database container instead:

```powershell
docker compose exec -T tutor-db pg_dump -U $env:POSTGRES_USER -d $env:POSTGRES_DB -Fc > "D:\secure-backups\languagedb.dump"
```

Terminate HTTPS at a managed load balancer or reverse proxy such as Nginx or
Traefik. Redirect HTTP to HTTPS, forward `X-Forwarded-Proto`, set
`APP_SITE_URL` to the public HTTPS URL, and keep
`SERVER_SESSION_COOKIE_SECURE=true`. Do not expose PostgreSQL's container port
publicly; the Compose configuration keeps it on the private Docker network.
