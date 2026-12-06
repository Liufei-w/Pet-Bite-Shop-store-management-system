<# 
.SYNOPSIS
    PetBite Shop Management System - Run Script (PowerShell)
.DESCRIPTION
    Classpath includes all required JARs for barcode scanner (webcam-capture,
    bridj, slf4j-api, slf4j-simple, javase) plus core, ZXing javase, SQL Server driver,
    and payOS Java SDK (okhttp, okio, jackson, kotlin-stdlib).
    Missing JARs must be placed in libs/ directory.
#>

$ProjectDir = Split-Path -Parent $MyInvocation.MyCommand.Definition
$BinDir = Join-Path $ProjectDir "bin"
$LibsDir = Join-Path $ProjectDir "libs"

# Build classpath with all required JARs
$Cp = @(
    $BinDir,
    Join-Path $LibsDir "core-3.5.3.jar",
    Join-Path $LibsDir "sqljdbc42.jar",
    Join-Path $LibsDir "webcam-capture-0.3.10.jar",
    Join-Path $LibsDir "bridj-0.7.0.jar",
    Join-Path $LibsDir "slf4j-api-1.7.30.jar",
    Join-Path $LibsDir "slf4j-simple-1.7.30.jar",
    Join-Path $LibsDir "javase-0.3.10.jar",
    Join-Path $LibsDir "zxing-javase-3.5.3.jar",
    # payOS Java SDK dependencies
    Join-Path $LibsDir "payos-java-2.0.1.jar",
    Join-Path $LibsDir "okhttp-4.12.0.jar",
    Join-Path $LibsDir "okio-2.10.0.jar",
    Join-Path $LibsDir "logging-interceptor-4.12.0.jar",
    Join-Path $LibsDir "jackson-databind-2.20.0.jar",
    Join-Path $LibsDir "jackson-core-2.20.0.jar",
    Join-Path $LibsDir "jackson-annotations-2.19.0.jar",
    Join-Path $LibsDir "kotlin-stdlib-1.9.25.jar"
)

# Check for missing JARs
$missingJars = @(
    "webcam-capture-0.3.10.jar",
    "bridj-0.7.0.jar",
    "slf4j-api-1.7.30.jar",
    "slf4j-simple-1.7.30.jar",
    "javase-0.3.10.jar",
    "zxing-javase-3.5.3.jar",
    "payos-java-2.0.1.jar",
    "okhttp-4.12.0.jar",
    "okio-2.10.0.jar",
    "logging-interceptor-4.12.0.jar",
    "jackson-databind-2.20.0.jar",
    "jackson-core-2.20.0.jar",
    "jackson-annotations-2.19.0.jar",
    "kotlin-stdlib-1.9.25.jar"
)

foreach ($jar in $missingJars) {
    $path = Join-Path $LibsDir $jar
    if (-not (Test-Path $path)) {
        Write-Warning "Missing JAR: $jar"
        Write-Warning "Some features may not work without these dependencies."
    }
}

Write-Host "Starting PetBite Shop Management System..."
Write-Host "Classpath: $($Cp -join ';')"
Write-Host ""

java -cp ($Cp -join ';') app.Main

Read-Host "Press Enter to exit"