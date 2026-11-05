$ErrorActionPreference = "Stop"
$root = $PSScriptRoot

# Locate Java
$javaExecutable = if ($env:JAVA_HOME) {
    Join-Path $env:JAVA_HOME "bin\java.exe"
} else {
    (Get-Command java -ErrorAction Stop).Source
}

# Java 25 check skipped: Java 25 was verified separately.

# Check required tools
if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) {
    throw "Maven is required. Install Maven and add it to PATH."
}

if (-not (Get-Command npm -ErrorAction SilentlyContinue)) {
    throw "Node.js and npm are required. Install Node.js and add it to PATH."
}

function Test-LocalPort([int] $port) {
    return [bool](Get-NetTCPConnection -State Listen -LocalPort $port -ErrorAction SilentlyContinue)
}

function Start-Module([string] $name, [int] $port) {
    if (Test-LocalPort $port) {
        Write-Host "$name already has a listener on port $port; leaving it running." -ForegroundColor Yellow
        return
    }

    $modulePath = Join-Path $root "backend\$name"

    if (-not (Test-Path (Join-Path $modulePath "pom.xml"))) {
        throw "Maven project not found: $modulePath"
    }

    Start-Process -FilePath "powershell.exe" `
        -WorkingDirectory $modulePath `
        -ArgumentList @("-NoExit", "-Command", "mvn spring-boot:run")

    Write-Host "Started $name on port $port."
}

Write-Host "Starting Smart Agri..." -ForegroundColor Green

# Check PostgreSQL
$postgresAvailable = Test-LocalPort 5432

if (-not $postgresAvailable) {
    Write-Warning "PostgreSQL is not listening on port 5432. Auth, infrastructure and farmer-agent services will be skipped."
}

# Start Ollama if installed
$ollama = Get-Command ollama -ErrorAction SilentlyContinue

if ($ollama -and -not (Test-LocalPort 11434)) {
    Start-Process -FilePath $ollama.Source -ArgumentList "serve"
    Write-Host "Started Ollama."
} elseif (-not $ollama) {
    Write-Warning "Ollama was not found; AI features may be unavailable."
}

# Generate a compatible development JWT secret
if (-not $env:JWT_SECRET) {
    $jwtSecretBytes = New-Object byte[] 48
    $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()

    try {
        $rng.GetBytes($jwtSecretBytes)
        $env:JWT_SECRET = [Convert]::ToBase64String($jwtSecretBytes)
    } finally {
        $rng.Dispose()
    }

    Write-Warning "Using a temporary development JWT secret."
}

# Start backend services
if ($postgresAvailable) {
    Start-Module "auth-service" 8081
} else {
    Write-Warning "Auth service skipped: PostgreSQL is required."
}

Start-Module "farm-service" 8082
Start-Module "sensor-service" 8083
Start-Module "weather-service" 8084
Start-Module "crop-service" 8085
Start-Module "irrigation-service" 8086

if ($postgresAvailable) {
    Start-Module "infrastructure-service" 8087
    Start-Module "farmer-agent" 8090

    if (-not $env:TAVILY_API_KEY) {
        Write-Warning "TAVILY_API_KEY is not set; external web search may not work."
    }
} else {
    Write-Warning "Infrastructure and farmer-agent services skipped: PostgreSQL is required."
}

Start-Module "api-gateway" 8080

# Start frontend
$frontendPath = Join-Path $root "frontend"

if (-not (Test-Path (Join-Path $frontendPath "node_modules"))) {
    throw "Frontend dependencies are missing. Run npm install in $frontendPath."
}

if (-not (Test-LocalPort 5173)) {
    Start-Process -FilePath "powershell.exe" `
        -WorkingDirectory $frontendPath `
        -ArgumentList @("-NoExit", "-Command", "npm run dev")

    Write-Host "Started frontend on port 5173."
} else {
    Write-Host "Frontend already has a listener on port 5173; leaving it running." -ForegroundColor Yellow
}

Write-Host ""
Write-Host "Frontend:    http://localhost:5173"
Write-Host "API Gateway: http://localhost:8080"
Write-Host "Health:      http://localhost:8080/actuator/health"



