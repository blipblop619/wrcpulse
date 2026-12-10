$ErrorActionPreference = 'Stop'
$gradleVersion = '8.9'
$cacheRoot = Join-Path $env:USERPROFILE '.wrcpulse-tools'
$gradleHome = Join-Path $cacheRoot "gradle-$gradleVersion"
$gradleExe = Join-Path $gradleHome "gradle-$gradleVersion\bin\gradle.bat"

if (-not (Test-Path $gradleExe)) {
    New-Item -ItemType Directory -Force -Path $cacheRoot | Out-Null
    $zip = Join-Path $cacheRoot "gradle-$gradleVersion-bin.zip"
    Write-Host "Downloading Gradle $gradleVersion..."
    Invoke-WebRequest "https://services.gradle.org/distributions/gradle-$gradleVersion-bin.zip" -OutFile $zip
    Expand-Archive -Path $zip -DestinationPath $gradleHome -Force
}

& $gradleExe --no-daemon :app:assembleDebug
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
Write-Host "APK: app\build\outputs\apk\debug\app-debug.apk"
