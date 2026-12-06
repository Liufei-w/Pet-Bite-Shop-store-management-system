@echo off
REM =====================================================================
REM PetBite Shop Management System - Run Script
REM =====================================================================
REM Classpath includes all required JARs for barcode scanner (webcam-capture,
REM bridj, slf4j-api, slf4j-simple, javase) plus core, ZXing javase, SQL Server driver,
REM and payOS Java SDK (okhttp, okio, jackson).
REM Missing JARs must be placed in libs/ directory.
REM =====================================================================

set PROJECT_DIR=%~dp0
set BIN_DIR=%PROJECT_DIR%bin
set LIBS_DIR=%PROJECT_DIR%libs

REM Build classpath with all required JARs
set CP=%BIN_DIR%
set CP=%CP%;%LIBS_DIR%\core-3.5.3.jar
set CP=%CP%;%LIBS_DIR%\sqljdbc42.jar
set CP=%CP%;%LIBS_DIR%\webcam-capture-0.3.10.jar
set CP=%CP%;%LIBS_DIR%\bridj-0.7.0.jar
set CP=%CP%;%LIBS_DIR%\slf4j-api-1.7.30.jar
set CP=%CP%;%LIBS_DIR%\slf4j-simple-1.7.30.jar
set CP=%CP%;%LIBS_DIR%\javase-0.3.10.jar
set CP=%CP%;%LIBS_DIR%\zxing-javase-3.5.3.jar
REM payOS Java SDK dependencies
set CP=%CP%;%LIBS_DIR%\payos-java-2.0.1.jar
set CP=%CP%;%LIBS_DIR%\okhttp-4.12.0.jar
set CP=%CP%;%LIBS_DIR%\okio-2.10.0.jar
set CP=%CP%;%LIBS_DIR%\logging-interceptor-4.12.0.jar
set CP=%CP%;%LIBS_DIR%\jackson-databind-2.20.0.jar
set CP=%CP%;%LIBS_DIR%\jackson-core-2.20.0.jar
set CP=%CP%;%LIBS_DIR%\jackson-annotations-2.19.0.jar
set CP=%CP%;%LIBS_DIR%\kotlin-stdlib-1.9.25.jar

REM Check for missing JARs
for %%f in ("%LIBS_DIR%\webcam-capture-0.3.10.jar" "%LIBS_DIR%\bridj-0.7.0.jar" "%LIBS_DIR%\slf4j-api-1.7.30.jar" "%LIBS_DIR%\slf4j-simple-1.7.30.jar" "%LIBS_DIR%\javase-0.3.10.jar" "%LIBS_DIR%\zxing-javase-3.5.3.jar" "%LIBS_DIR%\payos-java-2.0.1.jar" "%LIBS_DIR%\okhttp-4.12.0.jar" "%LIBS_DIR%\okio-2.10.0.jar" "%LIBS_DIR%\logging-interceptor-4.12.0.jar" "%LIBS_DIR%\jackson-databind-2.20.0.jar" "%LIBS_DIR%\jackson-core-2.20.0.jar" "%LIBS_DIR%\jackson-annotations-2.19.0.jar" "%LIBS_DIR%\kotlin-stdlib-1.9.25.jar") do (
    if not exist %%f (
        echo WARNING: Missing JAR: %%f
        echo Some features may not work without these dependencies.
    )
)

echo Starting PetBite Shop Management System...
echo Classpath: %CP%
echo.

java -cp "%CP%" app.Main

pause