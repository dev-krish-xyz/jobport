# ============================================================
# JobPort — Windows Startup Script
# Double-click start.bat to run this
# ============================================================

$ErrorActionPreference = "Stop"

function Write-Step  { param($msg) Write-Host "`n  >> $msg" -ForegroundColor Cyan }
function Write-OK    { param($msg) Write-Host "  [OK] $msg" -ForegroundColor Green }
function Write-Warn  { param($msg) Write-Host "  [!!] $msg" -ForegroundColor Yellow }
function Write-Fail  { param($msg) Write-Host "  [XX] $msg" -ForegroundColor Red }

Clear-Host
Write-Host ""
Write-Host "  ==========================================" -ForegroundColor White
Write-Host "   JobPort - Startup Script (Windows)       " -ForegroundColor White
Write-Host "  ==========================================" -ForegroundColor White
Write-Host ""

# ── 1. Check Docker is installed ─────────────────────────────
Write-Step "Checking Docker Desktop..."

$dockerInstalled = $false
$dockerPaths = @(
    "$env:ProgramFiles\Docker\Docker\Docker Desktop.exe",
    "$env:LOCALAPPDATA\Docker\Docker Desktop.exe"
)
foreach ($p in $dockerPaths) {
    if (Test-Path $p) { $dockerInstalled = $true; break }
}

if (-not $dockerInstalled) {
    # Also check if docker command exists
    if (Get-Command docker -ErrorAction SilentlyContinue) {
        $dockerInstalled = $true
    }
}

if (-not $dockerInstalled) {
    Write-Warn "Docker Desktop not found. Downloading installer..."

    $installer = "$env:TEMP\DockerDesktopInstaller.exe"
    $url = "https://desktop.docker.com/win/main/amd64/Docker%20Desktop%20Installer.exe"

    Write-Host "  Downloading from docker.com (~600 MB)..." -ForegroundColor Gray

    try {
        # Use BITS for faster/resumable download
        Start-BitsTransfer -Source $url -Destination $installer -DisplayName "Docker Desktop"
    } catch {
        # Fallback to WebClient
        $wc = New-Object System.Net.WebClient
        $wc.DownloadFile($url, $installer)
    }

    Write-OK "Download complete. Launching installer..."
    Write-Host ""
    Write-Warn "IMPORTANT: Complete the Docker Desktop installation, then re-run this script."
    Write-Host ""
    Start-Process $installer -Wait
    Write-Host "  After installation finishes and Docker Desktop starts, run start.bat again."
    exit 0
}

Write-OK "Docker Desktop found."

# ── 2. Start Docker if not running ───────────────────────────
Write-Step "Checking Docker engine is running..."

$dockerRunning = $false
try {
    $null = docker info 2>&1
    if ($LASTEXITCODE -eq 0) { $dockerRunning = $true }
} catch {}

if (-not $dockerRunning) {
    Write-Warn "Docker not running. Starting Docker Desktop..."

    # Find and launch Docker Desktop
    $desktopExe = $dockerPaths | Where-Object { Test-Path $_ } | Select-Object -First 1
    if ($desktopExe) {
        Start-Process $desktopExe
    } else {
        Start-Process "Docker Desktop"
    }

    Write-Host "  Waiting for Docker engine" -NoNewline -ForegroundColor Gray
    $attempts = 0
    while ($attempts -lt 30) {
        Start-Sleep 3
        Write-Host "." -NoNewline -ForegroundColor Gray
        try {
            $null = docker info 2>&1
            if ($LASTEXITCODE -eq 0) { $dockerRunning = $true; break }
        } catch {}
        $attempts++
    }
    Write-Host ""

    if (-not $dockerRunning) {
        Write-Fail "Docker did not start in time. Open Docker Desktop manually and try again."
        exit 1
    }
}

Write-OK "Docker engine is running."

# ── 3. Check docker compose ───────────────────────────────────
Write-Step "Checking Docker Compose..."

$hasCompose = $false
try {
    $null = docker compose version 2>&1
    if ($LASTEXITCODE -eq 0) { $hasCompose = $true }
} catch {}

if (-not $hasCompose) {
    Write-Fail "docker compose not available. Update Docker Desktop to the latest version."
    exit 1
}
Write-OK "Docker Compose available."

# ── 4. Launch the app ────────────────────────────────────────
Write-Step "Building and starting JobPort..."
Write-Host "  (First run takes 3-5 min to download Java and build the app)" -ForegroundColor Gray
Write-Host ""

Set-Location $PSScriptRoot

docker compose up --build

# ── Done ─────────────────────────────────────────────────────
Write-Host ""
Write-OK "JobPort stopped. Run start.bat again to restart."
