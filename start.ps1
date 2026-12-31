#requires -Version 5.1
<#
.SYNOPSIS
    Starts the blog project (Spring Boot backend + Nuxt frontend) on Windows.
.DESCRIPTION
    Checks the toolchain and the database, launches both services in their own
    windows, then waits until the frontend answers.
.EXAMPLE
    .\start.ps1
.EXAMPLE
    .\start.ps1 -NoBrowser
#>
[CmdletBinding()]
param(
    [switch]$NoBrowser,
    [int]$BackendPort = $(if ($env:SERVER_PORT) { [int]$env:SERVER_PORT } else { 8080 }),
    [int]$FrontendPort = 3000,
    [int]$DatabasePort = $(if ($env:DB_PORT) { [int]$env:DB_PORT } else { 3306 }),
    [string]$DatabaseName = $(if ($env:DB_NAME) { $env:DB_NAME } else { 'blog_db' }),
    [string]$DatabaseUser = $(if ($env:DB_USER) { $env:DB_USER } else { 'root' }),
    [string]$DatabasePassword = $(if ($env:DB_PASSWORD) { $env:DB_PASSWORD } else { '' }),
    [string]$SpringProfile = 'local'
)

# Native commands (mvn, mysql) write progress and warnings to stderr. Keep those
# from aborting the script; only the checks below decide whether to stop.
$ErrorActionPreference = 'Continue'
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$backendDir = Join-Path $root 'backend'
$frontendDir = Join-Path $root 'frontend'
$stateDir = Join-Path $root '.run'
$stateFile = Join-Path $stateDir 'processes.json'

function Write-Step([string]$text) { Write-Host "  $text" -ForegroundColor DarkGray }
function Write-Ok([string]$text) { Write-Host "[ok] $text" -ForegroundColor Green }
function Write-Fail([string]$text) { Write-Host "[x]  $text" -ForegroundColor Red }

function Test-PortOpen([int]$port) {
    $client = New-Object System.Net.Sockets.TcpClient
    try {
        $async = $client.BeginConnect('127.0.0.1', $port, $null, $null)
        if (-not $async.AsyncWaitHandle.WaitOne(400)) { return $false }
        $client.EndConnect($async)
        return $true
    } catch {
        return $false
    } finally {
        $client.Close()
    }
}

function Get-PortOwner([int]$port) {
    $conn = Get-NetTCPConnection -State Listen -LocalPort $port -ErrorAction SilentlyContinue |
        Where-Object { $_.LocalAddress -in @('0.0.0.0', '127.0.0.1', '::', '::1') } |
        Select-Object -First 1
    if (-not $conn) { return $null }
    return (Get-Process -Id $conn.OwningProcess -ErrorAction SilentlyContinue).ProcessName
}

function Test-HttpOk([string]$url) {
    try {
        $response = Invoke-WebRequest -Uri $url -UseBasicParsing -TimeoutSec 5
        return $response.StatusCode -ge 200 -and $response.StatusCode -lt 500
    } catch {
        return $false
    }
}

function Wait-Http([string]$url, [string]$label, [int]$timeoutSeconds) {
    $deadline = (Get-Date).AddSeconds($timeoutSeconds)
    $spinner = @('|', '/', '-', '\')
    $i = 0
    while ((Get-Date) -lt $deadline) {
        if (Test-HttpOk $url) {
            Write-Host "`r[ok] $label is ready            " -ForegroundColor Green
            return $true
        }
        Write-Host "`r     waiting for $label $($spinner[$i % 4])" -NoNewline -ForegroundColor DarkGray
        $i++
        Start-Sleep -Milliseconds 500
    }
    Write-Host ''
    Write-Fail "$label did not answer at $url within $timeoutSeconds seconds"
    return $false
}

function Start-ServiceWindow([string]$title, [string]$workingDirectory, [string]$command, [string]$arguments) {
    $fullCommand = "title $title && `"$command`" $arguments"
    $process = Start-Process -FilePath 'cmd.exe' `
        -ArgumentList '/k', $fullCommand `
        -WorkingDirectory $workingDirectory `
        -WindowStyle Normal -PassThru
    return $process.Id
}

function Get-ConfigValue([string]$file, [string]$key) {
    if (-not (Test-Path $file)) { return $null }
    foreach ($line in Get-Content $file) {
        if ($line -match '^\s*#') { continue }
        if ($line -match "^\s*$key\s*:\s*(.+?)\s*$") {
            $value = $Matches[1].Trim()
            if ($value -match '^["''](.*)["'']$') { $value = $Matches[1] }
            return $value
        }
    }
    return $null
}

Write-Host ''
Write-Host '  Blog Launcher' -ForegroundColor Cyan
Write-Host '  -------------' -ForegroundColor Cyan

# --- profile -------------------------------------------------------------
$localConfig = Join-Path $backendDir "config\application-$SpringProfile.yml"
if (Test-Path $localConfig) {
    Write-Ok "local config  $localConfig"
    if (-not $PSBoundParameters.ContainsKey('DatabaseUser')) {
        $DatabaseUser = Get-ConfigValue $localConfig 'username'
        if (-not $DatabaseUser) { $DatabaseUser = 'root' }
    }
    if (-not $PSBoundParameters.ContainsKey('DatabasePassword')) {
        $DatabasePassword = Get-ConfigValue $localConfig 'password'
    }
} else {
    Write-Step "no config\application-$SpringProfile.yml, falling back to application.yml defaults"
}

# --- toolchain -----------------------------------------------------------
$mvn = Get-Command mvn.cmd -ErrorAction SilentlyContinue
$pnpm = Get-Command pnpm.cmd -ErrorAction SilentlyContinue
if (-not $mvn) { Write-Fail 'mvn.cmd not found on PATH'; exit 1 }
if (-not $pnpm) { Write-Fail 'pnpm.cmd not found on PATH'; exit 1 }
Write-Ok "mvn   $($mvn.Source)"
Write-Ok "node  $((& node.exe --version) -replace '^v', '')"
Write-Ok "pnpm  $((& pnpm.cmd --version))"

# --- paths ---------------------------------------------------------------
if (-not (Test-Path $backendDir)) { Write-Fail "backend directory not found: $backendDir"; exit 1 }
if (-not (Test-Path $frontendDir)) { Write-Fail "frontend directory not found: $frontendDir"; exit 1 }
if (-not (Test-Path (Join-Path $frontendDir 'node_modules'))) {
    Write-Fail 'frontend\node_modules is missing. Run "pnpm install" in frontend first.'
    exit 1
}

# --- database ------------------------------------------------------------
if (-not (Test-PortOpen $DatabasePort)) {
    Write-Fail "MySQL is not listening on 127.0.0.1:$DatabasePort. Start the MySQL80 service first."
    exit 1
}
Write-Ok "MySQL listening on port $DatabasePort"

$mysqlExe = Get-Command mysql.exe -ErrorAction SilentlyContinue
if (-not $DatabasePassword) {
    Write-Step 'no database password available, skipping database check'
} elseif ($mysqlExe) {
    $previousMysqlPwd = $env:MYSQL_PWD
    try {
        $env:MYSQL_PWD = $DatabasePassword
        $query = "SELECT COUNT(*) FROM information_schema.SCHEMATA WHERE SCHEMA_NAME='$DatabaseName';"
        $check = & $mysqlExe.Source -h 127.0.0.1 -P $DatabasePort -u $DatabaseUser -N -B -e $query 2>$null
        $exitCode = $LASTEXITCODE
    } finally {
        $env:MYSQL_PWD = $previousMysqlPwd
    }
    $schemaCount = ($check | Where-Object { $_ -match '^\d+$' } | Select-Object -Last 1)
    if ($exitCode -ne 0) {
        Write-Fail "cannot connect to MySQL as '$DatabaseUser'. Set DB_PASSWORD (or -DatabasePassword) and rerun."
        exit 1
    }
    if ($schemaCount -ne '1') {
        Write-Fail "database '$DatabaseName' does not exist. Create it, then rerun."
        exit 1
    }
    Write-Ok "database '$DatabaseName' exists"
} else {
    Write-Step 'mysql.exe not on PATH, skipping database check'
}

# --- ports ---------------------------------------------------------------
$alreadyRunning = @()
foreach ($port in @($BackendPort, $FrontendPort)) {
    if (Test-PortOpen $port) { $alreadyRunning += $port }
}
if ($alreadyRunning.Count -gt 0) {
    $state = $null
    if (Test-Path $stateFile) {
        try { $state = Get-Content $stateFile -Raw | ConvertFrom-Json } catch { $state = $null }
    }
    $ours = $state -and (($alreadyRunning -contains $BackendPort -and $state.backendWindowPid) -or
                         ($alreadyRunning -contains $FrontendPort -and $state.frontendWindowPid))
    if ($ours) {
        Write-Ok "already running (frontend http://localhost:$FrontendPort, backend http://localhost:$BackendPort)"
        if (-not $NoBrowser) { Start-Process "http://localhost:$FrontendPort" }
        exit 0
    }
    foreach ($port in $alreadyRunning) {
        $owner = Get-PortOwner $port
        if (-not $owner) { $owner = 'unknown process' }
        Write-Fail "port $port is already in use by '$owner'. Stop it first."
    }
    exit 1
}
Write-Ok "ports $BackendPort and $FrontendPort are free"

# --- launch --------------------------------------------------------------
New-Item -ItemType Directory -Force -Path $stateDir | Out-Null

Write-Step 'starting backend (Spring Boot)...'
$backendWindowPid = Start-ServiceWindow 'blog-backend' $backendDir "$($mvn.Source)" "spring-boot:run -Dspring-boot.run.profiles=$SpringProfile"

Write-Step 'starting frontend (Nuxt)...'
$frontendWindowPid = Start-ServiceWindow 'blog-frontend' $frontendDir "$($pnpm.Source)" "dev --host 0.0.0.0 --port $FrontendPort"

@{
    backendWindowPid  = $backendWindowPid
    frontendWindowPid = $frontendWindowPid
    backendPort       = $BackendPort
    frontendPort      = $FrontendPort
    startedAt         = (Get-Date).ToString('o')
} | ConvertTo-Json | Set-Content -Path $stateFile -Encoding UTF8

if (-not (Wait-Http "http://localhost:$FrontendPort" 'frontend' 120)) { exit 1 }
if (-not (Wait-Http "http://localhost:$BackendPort/actuator/health" 'backend' 120)) { exit 1 }

if (-not $NoBrowser) {
    Start-Process "http://localhost:$FrontendPort"
}

Write-Host ''
Write-Ok "frontend  http://localhost:$FrontendPort"
Write-Ok "backend   http://localhost:$BackendPort"
Write-Ok "admin     http://localhost:$FrontendPort/admin  (admin / admin123456)"
Write-Host '  Ctrl+C in each window stops that service.' -ForegroundColor DarkGray
