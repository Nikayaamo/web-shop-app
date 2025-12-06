# Run server script for Furniture project
# Usage: Right-click -> Run with PowerShell, or execute in PowerShell: .\run-server.ps1

# Check Java
$java = Get-Command java -ErrorAction SilentlyContinue
if (-not $java) {
    Write-Host "Java not found in PATH. Please install Java (JRE/JDK 17+) and add to PATH." -ForegroundColor Red
    exit 1
}

$jar = Join-Path -Path $PSScriptRoot -ChildPath "target\Furniture-0.0.1-SNAPSHOT.jar"
if (-not (Test-Path $jar)) {
    Write-Host "JAR not found: $jar" -ForegroundColor Red
    Write-Host "Build the project first: .\mvnw.cmd package -DskipTests" -ForegroundColor Yellow
    exit 1
}

Write-Host "Starting Furniture app..." -ForegroundColor Green
Write-Host "Jar: $jar"

# Start java process and show output in this console
& java -jar $jar
