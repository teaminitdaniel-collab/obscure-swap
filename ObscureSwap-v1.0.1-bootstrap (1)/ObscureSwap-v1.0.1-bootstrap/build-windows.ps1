# build-windows.ps1
# Downloads a local Gradle and builds the plugin without requiring any prior install.
$ErrorActionPreference = "Stop"
$ProgressPreference = "SilentlyContinue"

$GradleVersion = "8.10.2"
$ZipUrl = "https://services.gradle.org/distributions/gradle-$GradleVersion-bin.zip"
$TmpDir = Join-Path $PSScriptRoot ".gradle-tmp"
$GradleDir = Join-Path $TmpDir "gradle-$GradleVersion"
$ZipPath = Join-Path $TmpDir "gradle.zip"

New-Item -ItemType Directory -Force -Path $TmpDir | Out-Null

Write-Host "Downloading Gradle $GradleVersion ..."
Invoke-WebRequest -Uri $ZipUrl -OutFile $ZipPath

Write-Host "Unzipping ..."
Add-Type -AssemblyName System.IO.Compression.FileSystem
[System.IO.Compression.ZipFile]::ExtractToDirectory($ZipPath, $TmpDir, $true)

$GradleBat = Join-Path $GradleDir "bin\gradle.bat"

Write-Host "Running Gradle build ..."
& $GradleBat build

Write-Host "`nBuild complete. Look in build\libs for the JAR."