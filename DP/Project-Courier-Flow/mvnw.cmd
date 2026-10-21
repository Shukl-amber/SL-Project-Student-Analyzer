@echo off
setlocal

set "SCRIPT_DIR=%~dp0"
set "MAVEN_VERSION=3.9.6"
set "MAVEN_DIR=%SCRIPT_DIR%.mvn\apache-maven-%MAVEN_VERSION%"
set "MVN_CMD=%MAVEN_DIR%\bin\mvn.cmd"

if exist "%MVN_CMD%" (
    goto :RUN_MAVEN
)

echo [CourierFlow] Maven Wrapper: Portable Apache Maven not found. Downloading Maven %MAVEN_VERSION%...
powershell -NoProfile -ExecutionPolicy Bypass -Command ^
    "$ProgressPreference = 'SilentlyContinue'; " ^
    "$dest = Join-Path '%SCRIPT_DIR%.mvn' 'maven.zip'; " ^
    "if (!(Test-Path '%SCRIPT_DIR%.mvn')) { New-Item -ItemType Directory -Path '%SCRIPT_DIR%.mvn' | Out-Null }; " ^
    "$url = 'https://archive.apache.org/dist/maven/maven-3/%MAVEN_VERSION%/binaries/apache-maven-%MAVEN_VERSION%-bin.zip'; " ^
    "Write-Host 'Downloading Maven from' $url; " ^
    "Invoke-WebRequest -Uri $url -OutFile $dest; " ^
    "Write-Host 'Extracting Maven...'; " ^
    "Expand-Archive -Path $dest -DestinationPath '%SCRIPT_DIR%.mvn' -Force; " ^
    "Remove-Item $dest -Force; " ^
    "Write-Host 'Maven installed successfully in .mvn/'"

if not exist "%MVN_CMD%" (
    echo [CourierFlow] Error: Failed to download and extract Maven.
    exit /b 1
)

:RUN_MAVEN
call "%MVN_CMD%" %*
exit /b %ERRORLEVEL%
