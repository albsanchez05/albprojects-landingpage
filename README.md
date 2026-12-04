# Language Tutor Website

A Spring Boot website for personalized English and Spanish lessons.

The website includes bilingual lesson pages, a contact form, and a student testimonials feature. Students can share a rating, optional display name, and choose an avatar from a visual catalogue. Testimonials are reviewed by an administrator before publication, and approved five-star testimonials appear only on the matching English or Spanish lesson page.

## What you need

- Java 17
- PostgreSQL 16
- Git
- Maven Wrapper included in this repository
- Docker Desktop, only if you want to use Docker

## 1. Download the project

Clone the repository and enter its folder:

```powershell
cd 'the_folder_where_you_want_to_store_the_project' 
git clone https://github.com/albsanchez05/albprojects-landingpage.git
```

## Option 1: Run with Docker

## 1. Create your local credentials

Choose the command matching your operating system and run it from your project root directory to generate your `.env` file:

### On macOS / Linux (Terminal / zsh / bash):
```bash
cat << 'EOF' > .env
POSTGRES_USER=tutor_app
POSTGRES_PASSWORD=your-database-password
POSTGRES_DB=languagedb
APP_ADMIN_USERNAME=admin
APP_ADMIN_PASSWORD=your-admin-password
APP_SITE_URL=http://localhost:8080
SERVER_SESSION_COOKIE_SECURE=false
EOF
```

### On Windows (PowerShell):
```powershell
@"
POSTGRES_USER=tutor_app
POSTGRES_PASSWORD=your-database-password
POSTGRES_DB=languagedb
APP_ADMIN_USERNAME=admin
APP_ADMIN_PASSWORD=your-admin-password
APP_SITE_URL=http://localhost:8080
SERVER_SESSION_COOKIE_SECURE=false
"@ | Out-File -FilePath .env -Encoding utf8
```

After creating the file, open `.env` to customize your passwords and credentials.

> **Note:** Keep `.env` private. It contains sensitive credentials and passwords, and must never be committed to Git (ensure `.env` is listed in your `.gitignore`).


### 2. Start the website

```powershell
docker compose up --build -d
```

Open:
- Website: <http://localhost:8080>
- Admin dashboard: <http://localhost:8080/admin/inquiries>
- Health check: <http://localhost:8080/actuator/health>

Use the admin username and password from `.env`.

### 3. Stop the website

Stop the containers but keep the database:

```powershell
docker compose down
```

To delete the containers **and all database data**:

```powershell
docker compose down -v
```

Only use `-v` when you intentionally want to start with an empty database.

## Option 2: Run without Docker

### 1. Prepare PostgreSQL

Install PostgreSQL, create a database named `languagedb`, and make sure
PostgreSQL is running on port `5432`.

### 2. Set credentials in PowerShell

Run these commands from the project folder:

```powershell
$env:SPRING_DATASOURCE_PASSWORD = "your-postgres-password"
$env:APP_ADMIN_USERNAME = "admin"
$env:APP_ADMIN_PASSWORD = "your-admin-password"
$env:APP_SITE_URL = "http://localhost:8080"
```

### 3. Start Spring Boot

```powershell
.\mvnw.cmd spring-boot:run
```

Flyway applies database migrations automatically when the application starts.

## Main pages

| Page | URL |
|---|---|
| Home | <http://localhost:8080/> |
| English lessons | <http://localhost:8080/learn-english> |
| Spanish lessons | <http://localhost:8080/learn-spanish> |
| Contact form | <http://localhost:8080/contact> |
| English student rating | <http://localhost:8080/rate?lang=ENGLISH> |
| Spanish student rating | <http://localhost:8080/rate?lang=SPANISH> |
| Methodology | <http://localhost:8080/methodology> |
| Admin dashboard | <http://localhost:8080/admin/inquiries> |
| Manage testimonials | <http://localhost:8080/admin/ratings> |
| Health check | <http://localhost:8080/actuator/health> |

`/learn-english` displays a Spanish interface for people learning English.
`/learn-spanish` displays an English interface for people learning Spanish.

## Backups

For a local PostgreSQL installation, install the PostgreSQL client tools, set
`POSTGRES_PASSWORD`, and run:

```powershell
.\scripts\backup-postgres.ps1 -BackupDirectory ".\backups"
```

Store backups outside the project and test restoring them regularly.

## Production reminders

- Use strong, unique passwords.
- Store credentials in environment variables or a secret manager.
- Set `APP_SITE_URL` to the public HTTPS URL.
- Set `SERVER_SESSION_COOKIE_SECURE=true` when HTTPS is enabled.
- Put the application behind an HTTPS reverse proxy such as Nginx or Traefik.
- Do not expose PostgreSQL directly to the internet.
