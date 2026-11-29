param(
    [string]$BackupDirectory = ".\backups"
)

$ErrorActionPreference = "Stop"

if ([string]::IsNullOrWhiteSpace($env:POSTGRES_PASSWORD)) {
    throw "POSTGRES_PASSWORD must be set before creating a backup."
}

$timestamp = Get-Date -Format "yyyyMMdd-HHmmss"
$backupPath = Join-Path $BackupDirectory "languagedb-$timestamp.dump"
$port = if ([string]::IsNullOrWhiteSpace($env:POSTGRES_PORT)) { "5432" } else { $env:POSTGRES_PORT }
$user = if ([string]::IsNullOrWhiteSpace($env:POSTGRES_USER)) { "postgres" } else { $env:POSTGRES_USER }
$database = if ([string]::IsNullOrWhiteSpace($env:POSTGRES_DB)) { "languagedb" } else { $env:POSTGRES_DB }

New-Item -ItemType Directory -Force -Path $BackupDirectory | Out-Null

$env:PGPASSWORD = $env:POSTGRES_PASSWORD
try {
    & pg_dump `
        --format=custom `
        --file=$backupPath `
        --host=localhost `
        --port=$port `
        --username=$user `
        $database

    if ($LASTEXITCODE -ne 0) {
        throw "pg_dump failed with exit code $LASTEXITCODE."
    }
}
finally {
    Remove-Item Env:\PGPASSWORD -ErrorAction SilentlyContinue
}

Write-Host "Database backup created at $backupPath"
