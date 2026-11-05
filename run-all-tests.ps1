$ErrorActionPreference = "Continue"

$services = @(
    "backend/api-gateway",
    "backend/auth-service",
    "backend/crop-service",
    "backend/farm-service",
    "backend/farmer-agent",
    "backend/infrastructure-service",
    "backend/irrigation-service",
    "backend/sensor-service",
    "backend/weather-service"
)

$failed = @()

foreach ($service in $services) {
    Write-Host "`n===== Testing $service =====" -ForegroundColor Cyan
    Push-Location $service
    if (Test-Path ".\mvnw.cmd") {
        .\mvnw.cmd test
    } elseif (Get-Command mvn.cmd -ErrorAction SilentlyContinue) {
        mvn.cmd test
    } else {
        mvn test
    }
    if ($LASTEXITCODE -ne 0) {
        $failed += $service
    }
    Pop-Location
}

Write-Host "`n===== Testing frontend =====" -ForegroundColor Cyan
Push-Location frontend
npm test
if ($LASTEXITCODE -ne 0) {
    $failed += "frontend"
}
npm run build
if ($LASTEXITCODE -ne 0) {
    $failed += "frontend-build"
}
Pop-Location

if ($failed.Count -gt 0) {
    Write-Host "`nFailed test targets:" -ForegroundColor Red
    $failed | ForEach-Object { Write-Host " - $_" }
    exit 1
}

Write-Host "`nAll application test targets passed." -ForegroundColor Green
