# Downloads Gson into lib/ (JavaFX SDK must be installed separately — see README.md)
$ErrorActionPreference = "Stop"
$lib = Join-Path $PSScriptRoot "lib"
New-Item -ItemType Directory -Force -Path $lib | Out-Null

$gsonUrl = "https://repo1.maven.org/maven2/com/google/code/gson/gson/2.11.0/gson-2.11.0.jar"
$gsonPath = Join-Path $lib "gson-2.11.0.jar"

if (-not (Test-Path $gsonPath)) {
    Write-Host "Downloading Gson..."
    Invoke-WebRequest -Uri $gsonUrl -OutFile $gsonPath
    Write-Host "Saved $gsonPath"
} else {
    Write-Host "Gson already present: $gsonPath"
}

$javafxLib = Join-Path $lib "javafx-sdk-11\lib"
if (-not (Test-Path $javafxLib)) {
    $fxUrl = "https://download2.gluonhq.com/openjfx/11.0.2/openjfx-11.0.2_windows-x64_bin-sdk.zip"
    $zipPath = Join-Path $lib "javafx-sdk.zip"
    Write-Host "Downloading OpenJFX 11 SDK (Windows x64)..."
    Invoke-WebRequest -Uri $fxUrl -OutFile $zipPath
    Expand-Archive -Path $zipPath -DestinationPath $lib -Force
    $extracted = Join-Path $lib "javafx-sdk-11.0.2"
    if (Test-Path $extracted) {
        Rename-Item $extracted (Join-Path $lib "javafx-sdk-11") -Force
    }
    Remove-Item $zipPath -Force
    Write-Host "JavaFX SDK ready at $lib\javafx-sdk-11"
} else {
    Write-Host "JavaFX SDK already present."
}
