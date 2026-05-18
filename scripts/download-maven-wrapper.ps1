$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
$wrapperDir = Join-Path $root ".mvn\wrapper"
New-Item -ItemType Directory -Force -Path $wrapperDir | Out-Null

$propsFile = Join-Path $wrapperDir "maven-wrapper.properties"
$wrapperUrl = "https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.3.2/maven-wrapper-3.3.2.jar"
if (Test-Path $propsFile) {
    $line = Select-String -Path $propsFile -Pattern '^wrapperUrl=(.+)$' | Select-Object -First 1
    if ($line) { $wrapperUrl = $line.Matches.Groups[1].Value }
}

$dest = Join-Path $wrapperDir "maven-wrapper.jar"
Write-Host "Downloading $wrapperUrl -> $dest"
Invoke-WebRequest -Uri $wrapperUrl -OutFile $dest -UseBasicParsing
Write-Host "Maven Wrapper JAR ready."
