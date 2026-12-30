# P0-2 local CI runner: runs the GitHub workflow via act + Podman.
# GitHub Actions minutes are paid — this is the primary local verification path.
#
# Prereqs (one-time):
#   - act installed (https://github.com/nektos/act releases, or `scoop install act`)
#   - podman machine running (`podman machine start`)
#   - Docker-compatible API reachable. Podman exposes it on the named pipe
#     npipe:////./pipe/docker_engine (Windows) or unix:///run/user/1000/podman/podman.sock (WSL/Linux).
#
# Usage:
#   ./scripts/ci-local.ps1            # run the default workflow
#   ./scripts/ci-local.ps1 -Job jvm  # run a single job

param(
    [string]$Workflow = ".github/workflows/ci.yml",
    [string]$Job = ""
)

$ErrorActionPreference = "Stop"

# Point act at the Podman Docker-compatible API.
$env:DOCKER_HOST = "npipe:////./pipe/docker_engine"

if (-not (Get-Command act -ErrorAction SilentlyContinue)) {
    Write-Error "act not found. Install it (https://github.com/nektos/act) or use the fallback mirror below."
    exit 1
}

$actArgs = @("-P", "ubuntu-latest=catthehacker/ubuntu:act-latest")
if ($Job) { $actArgs += @("-j", $Job) }
$actArgs += $Workflow

Write-Host "Running: act $($actArgs -join ' ')"
act @actArgs
exit $LASTEXITCODE
