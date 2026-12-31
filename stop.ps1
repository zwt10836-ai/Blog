#requires -Version 5.1
<#
.SYNOPSIS
    Stops the blog backend and frontend if they are listening.
.DESCRIPTION
    Stops whatever owns the backend and frontend ports. Confirm before running
    against ports that might belong to something else.
#>
[CmdletBinding()]
param(
    [int]$BackendPort = $(if ($env:SERVER_PORT) { [int]$env:SERVER_PORT } else { 8080 }),
    [int]$FrontendPort = 3000
)

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$stateFile = Join-Path $root '.run\processes.json'

function Write-Ok([string]$text) { Write-Host "[ok] $text" -ForegroundColor Green }
function Write-Step([string]$text) { Write-Host "  $text" -ForegroundColor DarkGray }

function Get-PortOwners([int]$port) {
    $connections = Get-NetTCPConnection -State Listen -LocalPort $port -ErrorAction SilentlyContinue
    if (-not $connections) { return @() }
    return $connections |
        Select-Object -ExpandProperty OwningProcess -Unique |
        ForEach-Object { Get-Process -Id $_ -ErrorAction SilentlyContinue } |
        Where-Object { $_ }
}

function Stop-Tree([int]$processId) {
    $children = Get-CimInstance Win32_Process -Filter "ParentProcessId=$processId" -ErrorAction SilentlyContinue
    foreach ($child in $children) { Stop-Tree $child.ProcessId }
    Stop-Process -Id $processId -Force -ErrorAction SilentlyContinue
}

function Stop-Recorded([string]$pidProperty, [string]$label) {
    $state = $null
    if (Test-Path $stateFile) {
        try { $state = Get-Content $stateFile -Raw | ConvertFrom-Json } catch { $state = $null }
    }
    $windowPid = if ($state) { $state.$pidProperty } else { $null }
    if ($windowPid) {
        $alive = Get-Process -Id $windowPid -ErrorAction SilentlyContinue
        if ($alive) {
            Write-Host "  closing $label window (pid $windowPid)" -ForegroundColor DarkGray
            Stop-Tree $windowPid
        }
    }
}

function Stop-Port([int]$port, [string]$label) {
    $owners = @(Get-PortOwners $port)
    if ($owners.Count -eq 0) {
        Write-Step "$label is not running on port $port"
        return
    }
    foreach ($owner in $owners) {
        Write-Host "  stopping $label ($($owner.ProcessName), pid $($owner.Id))" -ForegroundColor DarkGray
        Stop-Tree $owner.Id
    }
    Start-Sleep -Milliseconds 800
    if (Get-PortOwners $port) {
        Write-Host "[x]  port $port is still in use" -ForegroundColor Red
    } else {
        Write-Ok "$label stopped"
    }
}

Stop-Recorded 'frontendWindowPid' 'frontend'
Stop-Recorded 'backendWindowPid' 'backend'
Stop-Port $FrontendPort 'frontend'
Stop-Port $BackendPort 'backend'

if (Test-Path $stateFile) {
    Remove-Item -LiteralPath $stateFile -Force -ErrorAction SilentlyContinue
}
