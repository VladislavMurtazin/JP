# PayFlow QA — локальная установка JDK 21 + Maven (без winget)
# Запуск: powershell -ExecutionPolicy Bypass -File scripts\setup-windows.ps1

$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent $PSScriptRoot
$Tools = Join-Path $Root ".tools"
New-Item -ItemType Directory -Force -Path $Tools | Out-Null

function Install-ZipTool {
    param(
        [string]$Name,
        [string]$Url,
        [string]$TargetDir,
        [string]$InnerFolderPattern
    )
    if (Test-Path $TargetDir) {
        Write-Host "[OK] $Name already at $TargetDir"
        return
    }
    $zip = Join-Path $env:TEMP "$Name.zip"
    Write-Host "Downloading $Name..."
    Invoke-WebRequest -Uri $Url -OutFile $zip -UseBasicParsing
    $extract = Join-Path $env:TEMP "$Name-extract"
    if (Test-Path $extract) { Remove-Item $extract -Recurse -Force }
    Expand-Archive -Path $zip -DestinationPath $extract -Force
    $inner = Get-ChildItem $extract -Directory | Where-Object { $_.Name -like $InnerFolderPattern } | Select-Object -First 1
    if (-not $inner) { throw "Cannot find extracted folder for $Name" }
    Move-Item $inner.FullName $TargetDir
    Remove-Item $zip -Force -ErrorAction SilentlyContinue
    Remove-Item $extract -Recurse -Force -ErrorAction SilentlyContinue
    Write-Host "[OK] $Name installed to $TargetDir"
}

# Eclipse Temurin JDK 21 (Windows x64)
$jdkDir = Join-Path $Tools "jdk-21"
$jdkUrl = "https://api.adoptium.net/v3/binary/latest/21/ga/windows/x64/jdk/hotspot/normal/eclipse?project=jdk"
Install-ZipTool -Name "temurin-jdk21" -Url $jdkUrl -TargetDir $jdkDir -InnerFolderPattern "jdk*"

# Apache Maven 3.9.9
$mavenDir = Join-Path $Tools "maven"
$mavenUrl = "https://archive.apache.org/dist/maven/maven-3/3.9.9/binaries/apache-maven-3.9.9-bin.zip"
if (-not (Test-Path (Join-Path $mavenDir "bin\mvn.cmd"))) {
    Install-ZipTool -Name "apache-maven" -Url $mavenUrl -TargetDir $mavenDir -InnerFolderPattern "apache-maven*"
}

# Maven Wrapper JAR
& (Join-Path $PSScriptRoot "download-maven-wrapper.ps1")

$env:JAVA_HOME = $jdkDir
$env:PATH = "$jdkDir\bin;$mavenDir\bin;$env:PATH"

Write-Host ""
Write-Host "=== Verification ==="
& "$jdkDir\bin\java.exe" -version
& "$mavenDir\bin\mvn.cmd" -version

Write-Host ""
Write-Host "=== Playwright browsers (via Maven Wrapper) ==="
Push-Location $Root
& (Join-Path $Root "mvnw.cmd") -q exec:java "-Dexec.mainClass=com.microsoft.playwright.CLI" "-Dexec.args=install chromium"
Pop-Location

Write-Host ""
Write-Host "=== Quick test run ==="
Push-Location $Root
& (Join-Path $Root "mvnw.cmd") -q clean test -Dgroups=api
Pop-Location

Write-Host ""
Write-Host "Done. Add to your profile (optional):"
Write-Host "  `$env:JAVA_HOME = '$jdkDir'"
Write-Host "  `$env:PATH = '$jdkDir\bin;$mavenDir\bin;' + `$env:PATH"
